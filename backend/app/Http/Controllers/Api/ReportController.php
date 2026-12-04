<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\BuktiPendukung;
use App\Models\JenisLaporan;
use App\Models\Laporan;
use App\Models\Notifikasi;
use App\Models\User;
use App\Support\ApiResponse;
use Illuminate\Database\Eloquent\Builder;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Facades\Storage;
use Illuminate\Support\Str;
use Illuminate\Validation\Rule;
use RuntimeException;
use Symfony\Component\HttpFoundation\StreamedResponse;
use Throwable;

class ReportController extends Controller
{
    public function index(Request $request): JsonResponse
    {
        $reports = $this->visibleReportsQuery($request)
            ->with([
                'jenis:id_jenis,nama_jenis',
                'pelapor:id_users,name,username',
                'petugas:id_users,name,username',
                'buktiPendukung:id_bukti,id_laporan',
            ])
            ->withCount('buktiPendukung')
            ->latest('tanggal_laporan')
            ->get();

        return ApiResponse::success(
            ['reports' => $reports->map(fn (Laporan $report): array => $this->reportPayload($report))],
            'Data laporan berhasil diambil.',
        );
    }

    public function show(Request $request, int $report): JsonResponse
    {
        $report = $this->visibleReportsQuery($request)
            ->with([
                'jenis:id_jenis,nama_jenis',
                'pelapor:id_users,name,username,no_hp',
                'petugas:id_users,name,username',
                'buktiPendukung:id_bukti,id_laporan',
            ])
            ->withCount('buktiPendukung')
            ->findOrFail($report);

        return ApiResponse::success(
            ['report' => $this->reportPayload($report)],
            'Detail laporan berhasil diambil.',
        );
    }

    public function assignees(Request $request): JsonResponse
    {
        abort_unless($request->user()->role === 'superadmin', 403);

        return ApiResponse::success([
            'users' => User::query()
                ->where('role', 'petugas')
                ->orderBy('name')
                ->get(['id_users', 'name', 'username'])
                ->map(fn (User $user): array => [
                    'id_users' => $user->getKey(),
                    'name' => $user->name ?: $user->username,
                ]),
        ], 'Data petugas berhasil diambil.');
    }

    public function update(Request $request, int $report): JsonResponse
    {
        $user = $request->user();
        $report = $this->visibleReportsQuery($request)->findOrFail($report);

        $rules = [
            'status' => ['sometimes', 'required', Rule::in(['menunggu', 'diverifikasi', 'investigasi', 'selesai', 'ditolak'])],
            'catatan_penanganan' => ['sometimes', 'nullable', 'string', 'max:5000'],
            'hasil_akhir' => ['sometimes', 'nullable', 'string', 'max:5000'],
        ];

        $rules['id_petugas'] = $user->role === 'superadmin'
            ? ['sometimes', 'nullable', 'integer', Rule::exists('users', 'id_users')->where('role', 'petugas')]
            : ['prohibited'];

        $validated = $request->validate($rules);
        if ($validated === []) {
            return ApiResponse::error('Tidak ada perubahan yang dikirim.', null, 422);
        }

        $wasAssignedTo = $report->id_petugas;
        $previousStatus = $report->status;
        $report->fill($validated)->save();

        $ticketNumber = 'SPN-'.str_pad((string) $report->id_laporan, 6, '0', STR_PAD_LEFT);

        if (array_key_exists('id_petugas', $validated)
            && $validated['id_petugas']
            && (int) $validated['id_petugas'] !== (int) $wasAssignedTo) {
            Notifikasi::query()->create([
                'id_users' => $validated['id_petugas'],
                'id_laporan' => $report->id_laporan,
                'judul' => 'Laporan ditugaskan kepada Anda',
                'pesan' => "Laporan {$ticketNumber} ditugaskan kepada Anda untuk ditindaklanjuti.",
                'status_baca' => false,
                'tanggal' => now(),
            ]);
        }

        if (array_key_exists('status', $validated) && $validated['status'] !== $previousStatus) {
            $statusLabels = [
                'menunggu' => 'Menunggu',
                'diverifikasi' => 'Diverifikasi',
                'investigasi' => 'Investigasi',
                'selesai' => 'Selesai',
                'ditolak' => 'Ditolak',
            ];
            $statusLabel = $statusLabels[$validated['status']] ?? $validated['status'];

            try {
                Notifikasi::query()->create([
                    'id_users' => $report->id_user,
                    'id_laporan' => $report->id_laporan,
                    'judul' => 'Status laporan diperbarui',
                    'pesan' => "Status laporan {$ticketNumber} telah diperbarui menjadi {$statusLabel}.",
                    'status_baca' => false,
                    'tanggal' => now(),
                ]);
            } catch (Throwable $exception) {
                report($exception);
            }
        }

        $report->load([
            'jenis:id_jenis,nama_jenis',
            'pelapor:id_users,name,username',
            'petugas:id_users,name,username',
            'buktiPendukung:id_bukti,id_laporan',
        ])->loadCount('buktiPendukung');

        return ApiResponse::success(
            ['report' => $this->reportPayload($report)],
            'Laporan berhasil diperbarui.',
        );
    }

    public function categories(): JsonResponse
    {
        $categories = JenisLaporan::query()
            ->orderBy('id_jenis')
            ->pluck('nama_jenis')
            ->values();

        return ApiResponse::success(
            ['categories' => $categories],
            'Data kategori laporan berhasil diambil.',
        );
    }

    public function myLatestReport(Request $request): JsonResponse
    {
        $reports = Laporan::query()
            ->where('id_user', $request->user()->getKey())
            ->with([
                'jenis:id_jenis,nama_jenis',
                'petugas:id_users,name,username',
                'buktiPendukung:id_bukti,id_laporan',
            ])
            ->withCount('buktiPendukung')
            ->latest('tanggal_laporan')
            ->get();

        $report = $reports->first();
        $summary = [
            'total' => $reports->count(),
            'in_process' => $reports->whereIn('status', ['menunggu', 'diverifikasi', 'investigasi'])->count(),
            'completed' => $reports->where('status', 'selesai')->count(),
        ];

        return ApiResponse::success([
            'summary' => $summary,
            'reports' => $reports->map(fn (Laporan $item): array => [
                'id_laporan' => $item->id_laporan,
                'idTiket' => 'SPN-'.str_pad((string) $item->id_laporan, 6, '0', STR_PAD_LEFT),
                'kategori' => $item->jenis->nama_jenis,
                'status' => $item->status,
                'tanggal_laporan' => $item->tanggal_laporan,
            ])->values(),
            'report' => $report ? [
                'id_laporan' => $report->id_laporan,
                'idTiket' => 'SPN-'.str_pad((string) $report->id_laporan, 6, '0', STR_PAD_LEFT),
                'kategori' => $report->jenis->nama_jenis,
                'deskripsi_kejadian' => $report->deskripsi_kejadian,
                'nama_tempat' => $report->nama_tempat,
                'detail_tempat' => $report->detail_tempat,
                'waktu_kejadian' => $report->waktu_kejadian,
                'status' => $report->status,
                'tanggal_laporan' => $report->tanggal_laporan,
                'catatan_penanganan' => $report->catatan_penanganan,
                'hasil_akhir' => $report->hasil_akhir,
                'petugas' => $report->petugas?->name ?: $report->petugas?->username,
                'bukti_pendukung_count' => $report->bukti_pendukung_count,
                'bukti_pendukung' => $report->buktiPendukung
                    ->map(fn (BuktiPendukung $evidence): array => [
                        'id_bukti' => $evidence->id_bukti,
                    ])
                    ->values(),
            ] : null,
        ], 'Status laporan berhasil diambil.');
    }

    public function showEvidence(Request $request, int $evidence): StreamedResponse
    {
        $user = $request->user();
        $file = BuktiPendukung::query()
            ->whereKey($evidence)
            ->whereHas('laporan', function (Builder $query) use ($user): void {
                if ($user->role === 'superadmin') {
                    return;
                }

                $query->where(
                    $user->role === 'petugas' ? 'id_petugas' : 'id_user',
                    $user->getKey(),
                );
            })
            ->firstOrFail();

        $disk = Storage::disk('local');
        abort_unless($disk->exists($file->file_path), 404);

        return $disk->response($file->file_path, null, [
            'X-Content-Type-Options' => 'nosniff',
        ]);
    }

    public function store(Request $request): JsonResponse
    {
        $validated = $request->validate([
            'category' => ['required', 'string', 'exists:jenis_laporan,nama_jenis'],
            'description' => ['required', 'string', 'max:2000'],
            'dateTime' => ['required', 'date'],
            'zone' => ['required', 'string', 'max:100'],
            'specificLocation' => ['required', 'string', 'min:10', 'max:150'],
            'attachment' => ['nullable', 'image', 'mimes:jpg,jpeg,png', 'max:10240'],
        ]);

        $jenis = JenisLaporan::query()
            ->where('nama_jenis', $validated['category'])
            ->firstOrFail();
        $userId = $request->user()->getKey();
        $storedPath = null;

        try {
            $report = DB::transaction(function () use ($request, $validated, $jenis, $userId, &$storedPath): Laporan {
                $report = Laporan::query()->create([
                    'id_user' => $userId,
                    'id_jenis' => $jenis->id_jenis,
                    'deskripsi_kejadian' => $validated['description'],
                    'nama_tempat' => $validated['zone'],
                    'detail_tempat' => $validated['specificLocation'],
                    'waktu_kejadian' => $validated['dateTime'],
                    'status' => 'menunggu',
                    'tanggal_laporan' => now(),
                ]);

                if ($request->hasFile('attachment')) {
                    $file = $request->file('attachment');
                    $storedPath = $file->storeAs(
                        'reports/evidence',
                        Str::uuid().'.'.$file->extension(),
                        'local',
                    );

                    if (!$storedPath) {
                        throw new RuntimeException('Lampiran laporan gagal disimpan.');
                    }

                    BuktiPendukung::query()->create([
                        'id_laporan' => $report->id_laporan,
                        'file_path' => $storedPath,
                        'tanggal_upload' => now(),
                    ]);
                }

                $ticketNumber = 'SPN-'.str_pad((string) $report->id_laporan, 6, '0', STR_PAD_LEFT);
                $notifications = [[
                    'id_users' => $userId,
                    'id_laporan' => $report->id_laporan,
                    'judul' => 'Laporan berhasil dikirim',
                    'pesan' => "Laporan {$ticketNumber} telah diterima dan menunggu peninjauan.",
                    'status_baca' => false,
                    'tanggal' => now(),
                ]];

                foreach (User::query()->where('role', 'superadmin')->pluck('id_users') as $recipientId) {
                    $notifications[] = [
                        'id_users' => $recipientId,
                        'id_laporan' => $report->id_laporan,
                        'judul' => 'Laporan baru memerlukan tindakan',
                        'pesan' => "Laporan {$ticketNumber} di {$report->nama_tempat} menunggu peninjauan.",
                        'status_baca' => false,
                        'tanggal' => now(),
                    ];
                }

                Notifikasi::query()->insert($notifications);

                return $report;
            });
        } catch (Throwable $exception) {
            if ($storedPath) {
                Storage::disk('local')->delete($storedPath);
            }

            throw $exception;
        }

        return ApiResponse::success([
            'report' => [
                'id_laporan' => $report->id_laporan,
                'status' => $report->status,
                'tanggal_laporan' => $report->tanggal_laporan,
            ],
        ], 'Laporan berhasil dikirim.', 201);
    }

    public function notifications(Request $request): JsonResponse
    {
        $notifications = Notifikasi::query()
            ->where('id_users', $request->user()->getKey())
            ->latest('tanggal')
            ->limit(30)
            ->get();

        return ApiResponse::success([
            'notifications' => $notifications->map(fn (Notifikasi $notification): array => [
                'id_notifikasi' => $notification->id_notifikasi,
                'id_laporan' => $notification->id_laporan,
                'judul' => $notification->judul,
                'pesan' => $notification->pesan,
                'status_baca' => $notification->status_baca,
                'tanggal' => $notification->tanggal->toIso8601String(),
            ])->values(),
            'unread_count' => $notifications->where('status_baca', false)->count(),
        ], 'Notifikasi berhasil diambil.');
    }

    public function markNotificationsAsRead(Request $request): JsonResponse
    {
        Notifikasi::query()
            ->where('id_users', $request->user()->getKey())
            ->where('status_baca', false)
            ->update(['status_baca' => true]);

        return ApiResponse::success(null, 'Notifikasi telah ditandai dibaca.');
    }

    private function visibleReportsQuery(Request $request): Builder
    {
        $user = $request->user();
        abort_unless(in_array($user->role, ['superadmin', 'petugas'], true), 403);

        $query = Laporan::query();
        if ($user->role === 'petugas') {
            $query->where('id_petugas', $user->getKey());
        }

        return $query;
    }

    private function reportPayload(Laporan $report): array
    {
        return [
            'id_laporan' => $report->id_laporan,
            'idTiket' => 'SPN-'.str_pad((string) $report->id_laporan, 6, '0', STR_PAD_LEFT),
            'pelapor' => $report->pelapor->name ?: $report->pelapor->username,
            'no_hp' => $report->pelapor->no_hp ?: $report->pelapor->no_hp,
            'kategori' => $report->jenis->nama_jenis,
            'lokasi' => $report->nama_tempat.' — '.$report->detail_tempat,
            'waktu' => $report->tanggal_laporan->toIso8601String(),
            'waktu_kejadian' => $report->waktu_kejadian->toIso8601String(),
            'deskripsi_kejadian' => $report->deskripsi_kejadian,
            'status' => $report->status,
            'id_petugas' => $report->id_petugas,
            'petugas' => $report->petugas?->name ?: $report->petugas?->username,
            'detail' => $report->catatan_penanganan,
            'hasilAkhir' => $report->hasil_akhir,
            'bukti_pendukung_count' => $report->bukti_pendukung_count,
            'bukti_pendukung' => $report->buktiPendukung
                ->map(fn (BuktiPendukung $evidence): array => [
                    'id_bukti' => $evidence->id_bukti,
                ])
                ->values(),
        ];
    }
}
