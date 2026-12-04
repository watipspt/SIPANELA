<?php

namespace Tests\Feature;

use App\Models\JenisLaporan;
use App\Models\Laporan;
use App\Models\Notifikasi;
use App\Models\User;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Tests\TestCase;

class MobileAuthAndReportApiTest extends TestCase
{
    use RefreshDatabase;

    public function test_mobile_login_returns_bearer_token_and_can_access_protected_endpoints(): void
    {
        $pelapor = User::factory()->create([
            'username' => '21753042',
            'email' => 'pelapor.mobile@example.com',
            'role' => 'pelapor',
        ]);

        $login = $this->postJson('/api/mobile/login', [
            'username' => '21753042',
            'password' => 'password',
            'device_name' => 'android-pixel',
        ]);

        $login->assertOk()
            ->assertJsonPath('status', 'success')
            ->assertJsonPath('message', 'Anda telah berhasil login.')
            ->assertJsonPath('data.token_type', 'Bearer')
            ->assertJsonPath('data.user.id_users', $pelapor->id_users)
            ->assertJsonPath('data.user.role', 'pelapor');

        $token = $login->json('data.token');
        $this->assertIsString($token);
        $this->assertNotEmpty($token);

        $this->withToken($token)
            ->getJson('/api/user')
            ->assertOk()
            ->assertJsonPath('status', 'success')
            ->assertJsonPath('data.user.id_users', $pelapor->id_users);
    }

    public function test_mobile_login_rejects_invalid_credentials(): void
    {
        $pelapor = User::factory()->create([
            'email' => 'pelapor.mobile@example.com',
            'role' => 'pelapor',
        ]);

        $this->postJson('/api/mobile/login', [
            'username' => $pelapor->email,
            'password' => 'salah-password',
        ])->assertUnauthorized()
            ->assertJsonPath('status', 'error')
            ->assertJsonPath('message', 'Username dan password tidak sesuai.')
            ->assertJsonPath('data', null);
    }

    public function test_mobile_logout_revokes_token_and_revoked_token_cannot_be_reused(): void
    {
        $pelapor = User::factory()->create(['role' => 'pelapor']);
        $token = $pelapor->createToken('android-test')->plainTextToken;

        $this->withToken($token)
            ->postJson('/api/mobile/logout')
            ->assertOk()
            ->assertJsonPath('status', 'success')
            ->assertJsonPath('message', 'Logout berhasil.')
            ->assertJsonPath('data', null);

        $this->assertDatabaseCount('personal_access_tokens', 0);

        $this->app['auth']->forgetGuards();

        $this->withToken($token)
            ->getJson('/api/user')
            ->assertUnauthorized()
            ->assertJsonPath('status', 'error')
            ->assertJsonPath('data', null);
    }

    public function test_invalid_bearer_token_is_rejected(): void
    {
        $this->withToken('invalid-token-value')
            ->getJson('/api/user')
            ->assertUnauthorized()
            ->assertJsonPath('status', 'error')
            ->assertJsonPath('data', null);
    }

    public function test_role_authorization_remains_enforced_for_bearer_token_users(): void
    {
        $pelapor = User::factory()->create(['role' => 'pelapor']);
        $token = $pelapor->createToken('android-test')->plainTextToken;

        $this->withToken($token)
            ->getJson('/api/reports')
            ->assertForbidden()
            ->assertJsonPath('status', 'error');
    }

    public function test_status_change_notifies_reporter_once_and_does_not_duplicate_when_unchanged(): void
    {
        $superadmin = User::factory()->create(['role' => 'superadmin']);
        $pelapor = User::factory()->create(['role' => 'pelapor']);
        $jenis = JenisLaporan::query()->create([
            'nama_jenis' => 'Penyalahgunaan Narkotika',
            'deskripsi' => 'Laporan dugaan penyalahgunaan narkotika.',
        ]);

        $report = Laporan::query()->create([
            'id_user' => $pelapor->getKey(),
            'id_jenis' => $jenis->id_jenis,
            'deskripsi_kejadian' => 'Aktivitas mencurigakan di area kampus.',
            'nama_tempat' => 'Gedung GSG POLINELA',
            'detail_tempat' => 'Sisi tangga dekat gerbang utama',
            'waktu_kejadian' => now(),
            'status' => 'menunggu',
            'tanggal_laporan' => now(),
        ]);

        $this->actingAs($superadmin, 'web')
            ->patchJson('/api/reports/'.$report->id_laporan, [
                'status' => 'diverifikasi',
            ])
            ->assertOk()
            ->assertJsonPath('data.report.status', 'diverifikasi');

        $ticketNumber = 'SPN-'.str_pad((string) $report->id_laporan, 6, '0', STR_PAD_LEFT);
        $this->assertDatabaseHas('notifikasi', [
            'id_users' => $pelapor->getKey(),
            'id_laporan' => $report->id_laporan,
            'judul' => 'Status laporan diperbarui',
            'pesan' => "Status laporan {$ticketNumber} telah diperbarui menjadi Diverifikasi.",
            'status_baca' => false,
        ]);
        $this->assertSame(
            1,
            Notifikasi::query()
                ->where('id_users', $pelapor->getKey())
                ->where('id_laporan', $report->id_laporan)
                ->count(),
        );

        // Mengirim status yang sama + catatan tidak boleh membuat notifikasi ganda
        $this->actingAs($superadmin, 'web')
            ->patchJson('/api/reports/'.$report->id_laporan, [
                'status' => 'diverifikasi',
                'catatan_penanganan' => 'Sedang ditindaklanjuti.',
            ])
            ->assertOk();

        $this->assertSame(
            1,
            Notifikasi::query()
                ->where('id_users', $pelapor->getKey())
                ->where('id_laporan', $report->id_laporan)
                ->count(),
        );
    }

    public function test_my_reports_includes_extended_fields_while_preserving_legacy_structure(): void
    {
        $pelapor = User::factory()->create(['role' => 'pelapor']);
        $petugas = User::factory()->create(['name' => 'Petugas Satgas', 'role' => 'petugas']);
        $jenis = JenisLaporan::query()->create([
            'nama_jenis' => 'Pengedaran Narkotika',
            'deskripsi' => 'Laporan dugaan pengedaran narkotika.',
        ]);

        $report = Laporan::query()->create([
            'id_user' => $pelapor->getKey(),
            'id_petugas' => $petugas->getKey(),
            'id_jenis' => $jenis->id_jenis,
            'deskripsi_kejadian' => 'Dugaan transaksi mencurigakan di area parkir.',
            'nama_tempat' => 'Area Parkir',
            'detail_tempat' => 'Dekat pintu masuk utara kampus',
            'waktu_kejadian' => now(),
            'status' => 'investigasi',
            'tanggal_laporan' => now(),
            'catatan_penanganan' => 'Tim sedang melakukan pengecekan lokasi.',
            'hasil_akhir' => null,
        ]);

        $token = $pelapor->createToken('android-test')->plainTextToken;
        $expectedTicket = 'SPN-'.str_pad((string) $report->id_laporan, 6, '0', STR_PAD_LEFT);

        $this->withToken($token)
            ->getJson('/api/my-reports')
            ->assertOk()
            ->assertJsonPath('status', 'success')
            ->assertJsonPath('data.summary.total', 1)
            ->assertJsonPath('data.reports.0.id_laporan', $report->id_laporan)
            ->assertJsonPath('data.reports.0.idTiket', $expectedTicket)
            ->assertJsonPath('data.report.id_laporan', $report->id_laporan)
            ->assertJsonPath('data.report.idTiket', $expectedTicket)
            ->assertJsonPath('data.report.kategori', $jenis->nama_jenis)
            ->assertJsonPath('data.report.catatan_penanganan', 'Tim sedang melakukan pengecekan lokasi.')
            ->assertJsonPath('data.report.hasil_akhir', null)
            ->assertJsonPath('data.report.petugas', 'Petugas Satgas')
            ->assertJsonPath('data.report.bukti_pendukung_count', 0);
    }

    public function test_report_categories_endpoint_returns_categories_from_jenis_laporan(): void
    {
        JenisLaporan::query()->create([
            'nama_jenis' => 'Pengedaran Narkotika',
            'deskripsi' => 'Laporan dugaan pengedaran.',
        ]);
        JenisLaporan::query()->create([
            'nama_jenis' => 'Minuman Keras',
            'deskripsi' => 'Laporan peredaran minuman keras.',
        ]);

        $this->getJson('/api/report-categories')
            ->assertOk()
            ->assertJsonPath('status', 'success')
            ->assertJsonCount(2, 'data.categories')
            ->assertJsonPath('data.categories.0', 'Pengedaran Narkotika')
            ->assertJsonPath('data.categories.1', 'Minuman Keras');
    }

    public function test_stateless_register_and_mobile_auth_do_not_fail_with_csrf_419(): void
    {
        $register = $this->withHeader('Origin', 'http://localhost:5173')
            ->postJson('/api/register', [
                'name' => 'Pelapor Stateless',
                'username' => '21753999',
                'email' => 'stateless@example.com',
                'no_hp' => '081234567890',
                'password' => 'password123',
            ]);

        $register->assertCreated()
            ->assertJsonPath('status', 'success')
            ->assertJsonPath('data.user.role', 'pelapor');

        $login = $this->withHeader('Origin', 'http://localhost:5173')
            ->postJson('/api/mobile/login', [
                'username' => '21753999',
                'password' => 'password123',
                'device_name' => 'android-stateless',
            ]);

        $login->assertOk()
            ->assertJsonPath('status', 'success')
            ->assertJsonPath('data.token_type', 'Bearer');

        $token = $login->json('data.token');
        $this->assertIsString($token);

        $this->withHeader('Origin', 'http://localhost:5173')
            ->withToken($token)
            ->postJson('/api/mobile/logout')
            ->assertOk()
            ->assertJsonPath('status', 'success');
    }
}
