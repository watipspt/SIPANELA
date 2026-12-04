<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\Artikel;
use App\Models\Laporan;
use App\Models\Survey;
use App\Models\User;
use App\Support\ApiResponse;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;
use Illuminate\Support\Arr;
use Illuminate\Support\Facades\DB;
use Illuminate\Validation\Rule;

class UserManagementController extends Controller
{
    public function index(Request $request): JsonResponse
    {
        $this->authorizeSuperadmin($request);

        return ApiResponse::success([
            'users' => User::query()
                ->orderBy('name')
                ->get(['id_users', 'name', 'username', 'jabatan', 'email', 'no_hp', 'role']),
        ], 'Data pengguna berhasil diambil.');
    }

    public function show(Request $request, int $user): JsonResponse
    {
        $this->authorizeSuperadmin($request);
        $user = User::query()->findOrFail($user);

        return ApiResponse::success([
            'user' => $user->only(['id_users', 'name', 'username', 'jabatan', 'email', 'no_hp', 'role']),
        ], 'Detail pengguna berhasil diambil.');
    }

    public function store(Request $request): JsonResponse
    {
        $this->authorizeSuperadmin($request);
        $validated = $request->validate([
            'name' => ['required', 'string', 'max:75'],
            'jabatan' => ['nullable', 'string', 'max:25'],
            'username' => ['required', 'string', 'max:30', 'alpha_dash', 'unique:users,username'],
            'email' => ['required', 'string', 'email', 'max:75', 'unique:users,email'],
            'no_hp' => ['nullable', 'string', 'regex:/^[0-9]+$/', 'min:9', 'max:13'],
            'role' => ['required', Rule::in(['superadmin', 'petugas', 'pelapor'])],
            'password' => ['required', 'string', 'min:8', 'max:255'],
        ]);

        $user = User::query()->create(Arr::except($validated, ['role']));
        $user->role = $validated['role'];
        $user->save();

        return ApiResponse::success([
            'user' => $user->only(['id_users', 'name', 'username', 'jabatan', 'email', 'no_hp', 'role']),
        ], 'Pengguna berhasil ditambahkan.', 201);
    }

    public function update(Request $request, int $user): JsonResponse
    {
        $this->authorizeSuperadmin($request);
        $user = User::query()->findOrFail($user);
        $validated = $request->validate([
            'name' => ['sometimes', 'required', 'string', 'max:75'],
            'jabatan' => ['sometimes', 'nullable', 'string', 'max:25'],
            'username' => [
                'sometimes',
                'required',
                'string',
                'max:30',
                'alpha_dash',
                Rule::unique('users', 'username')->ignore($user->id_users, 'id_users'),
            ],
            'email' => [
                'sometimes',
                'required',
                'string',
                'email',
                'max:75',
                Rule::unique('users', 'email')->ignore($user->id_users, 'id_users'),
            ],
            'no_hp' => ['sometimes', 'nullable', 'string', 'regex:/^[0-9]+$/', 'min:9', 'max:13'],
            'role' => ['sometimes', 'required', Rule::in(['superadmin', 'petugas', 'pelapor'])],
            'password' => ['sometimes', 'required', 'string', 'min:8', 'max:255'],
        ]);

        $user->fill(Arr::except($validated, ['role']));
        if (array_key_exists('role', $validated)) {
            $user->role = $validated['role'];
        }
        $user->save();

        return ApiResponse::success([
            'user' => $user->only(['id_users', 'name', 'username', 'jabatan', 'email', 'no_hp', 'role']),
        ], 'Pengguna berhasil diperbarui.');
    }

    public function destroy(Request $request, int $user): JsonResponse
    {
        $this->authorizeSuperadmin($request);
        $user = User::query()->findOrFail($user);

        abort_if(
            $request->user()->is($user),
            409,
            'Akun yang sedang digunakan tidak dapat dihapus.',
        );

        $hasReports = Laporan::query()
            ->where('id_user', $user->id_users)
            ->orWhere('id_petugas', $user->id_users)
            ->exists();
        $hasArticles = Artikel::query()->where('id_user', $user->id_users)->exists();
        $hasSurveys = Survey::query()->where('id_users', $user->id_users)->exists();
        $hasAuditRecords = DB::table('verifikasi_laporan')
            ->where('id_user', $user->id_users)
            ->exists()
            || DB::table('notifikasi')
                ->where('id_users', $user->id_users)
                ->exists();

        if ($hasReports || $hasArticles || $hasSurveys || $hasAuditRecords) {
            return ApiResponse::error(
                'Pengguna tidak dapat dihapus karena masih terkait dengan data sistem.',
                null,
                409,
            );
        }

        $user->delete();

        return ApiResponse::success(null, 'Pengguna berhasil dihapus.');
    }

    private function authorizeSuperadmin(Request $request): void
    {
        abort_unless($request->user()?->role === 'superadmin', 403, 'Akses hanya untuk superadmin.');
    }
}
