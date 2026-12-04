<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\Laporan;
use App\Models\Survey;
use App\Support\ApiResponse;
use Illuminate\Database\Eloquent\Builder;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;

class SurveyController extends Controller
{
    public function index(Request $request): JsonResponse
    {
        $user = $request->user();

        if ($user->role === 'pelapor') {
            $reports = Laporan::query()
                ->where('id_user', $user->getKey())
                ->where('status', 'selesai')
                ->with([
                    'jenis:id_jenis,nama_jenis',
                    'pelapor:id_users,name,username',
                    'survey:id_survey,id_laporan,jawaban_detail,tanggal_pengisian',
                ])
                ->latest('tanggal_laporan')
                ->get();

            return ApiResponse::success([
                'surveys' => $reports->map(
                    fn (Laporan $report): array => $this->reportRow($report, $report->survey),
                ),
            ], 'Data survei berhasil diambil.');
        }

        abort_unless(in_array($user->role, ['petugas', 'superadmin'], true), 403);

        $surveys = Survey::query()
            ->whereHas('laporan', function (Builder $query) use ($user): void {
                if ($user->role === 'petugas') {
                    $query->where('id_petugas', $user->getKey());
                }
            })
            ->with([
                'laporan.jenis:id_jenis,nama_jenis',
                'laporan.pelapor:id_users,name,username',
                'laporan',
            ])
            ->latest('tanggal_pengisian')
            ->get();

        return ApiResponse::success([
            'surveys' => $surveys->map(
                fn (Survey $survey): array => $this->reportRow($survey->laporan, $survey),
            ),
        ], 'Data survei berhasil diambil.');
    }

    public function show(Request $request, int $reportId): JsonResponse
    {
        $user = $request->user();

        if ($user->role === 'pelapor') {
            $report = Laporan::query()
                ->where('id_user', $user->getKey())
                ->where('status', 'selesai')
                ->with([
                    'jenis:id_jenis,nama_jenis',
                    'pelapor:id_users,name,username',
                    'survey:id_survey,id_laporan,jawaban_detail,tanggal_pengisian',
                ])
                ->findOrFail($reportId);
            $survey = $report->survey;
            $canSubmit = $survey === null;
        } else {
            abort_unless(in_array($user->role, ['petugas', 'superadmin'], true), 403);

            $surveyQuery = Survey::query()
                ->where('id_laporan', $reportId)
                ->whereHas('laporan', function (Builder $query) use ($user): void {
                    if ($user->role === 'petugas') {
                        $query->where('id_petugas', $user->getKey());
                    }
                })
                ->with([
                    'laporan.jenis:id_jenis,nama_jenis',
                    'laporan.pelapor:id_users,name,username',
                    'laporan',
                ]);
            $survey = $surveyQuery->latest('tanggal_pengisian')->firstOrFail();
            $report = $survey->laporan;
            $canSubmit = false;
        }

        return ApiResponse::success([
            'report' => $this->reportRow($report, $survey),
            'survey' => $survey ? [
                'ratings' => $survey->jawaban_detail['ratings'] ?? [],
                'tanggal_pengisian' => $survey->tanggal_pengisian,
            ] : null,
            'can_submit' => $canSubmit,
        ], 'Detail survei berhasil diambil.');
    }

    public function store(Request $request, int $reportId): JsonResponse
    {
        abort_unless($request->user()->role === 'pelapor', 403);

        $validated = $request->validate([
            'ratings' => ['required', 'array', 'size:3'],
            'ratings.*' => ['required', 'integer', 'between:1,5'],
        ]);

        $survey = DB::transaction(function () use ($request, $reportId, $validated): Survey {
            $report = Laporan::query()
                ->whereKey($reportId)
                ->where('id_user', $request->user()->getKey())
                ->where('status', 'selesai')
                ->lockForUpdate()
                ->firstOrFail();

            abort_if(
                Survey::query()->where('id_laporan', $report->id_laporan)->exists(),
                409,
                'Survei untuk laporan ini sudah pernah diisi.',
            );

            return Survey::query()->create([
                'id_users' => $request->user()->getKey(),
                'id_laporan' => $report->id_laporan,
                'jawaban_detail' => ['ratings' => array_values($validated['ratings'])],
                'tanggal_pengisian' => now(),
            ]);
        });

        return ApiResponse::success([
            'survey' => [
                'ratings' => $survey->jawaban_detail['ratings'],
                'tanggal_pengisian' => $survey->tanggal_pengisian,
            ],
        ], 'Survei berhasil dikirim.', 201);
    }

    private function reportRow(Laporan $report, ?Survey $survey): array
    {
        return [
            'id_laporan' => $report->id_laporan,
            'idTiket' => 'SPN-'.str_pad((string) $report->id_laporan, 6, '0', STR_PAD_LEFT),
            'pelapor' => $report->pelapor->name ?: ($report->pelapor->username ?: 'Tidak diketahui'),
            'kategori' => $report->jenis->nama_jenis,
            'tanggal' => $report->tanggal_laporan->toIso8601String(),
            'sudahDiisi' => $survey !== null,
            'canSubmit' => $report->status === 'selesai' && $survey === null,
        ];
    }
}
