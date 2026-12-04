<?php

namespace Tests\Feature;

use App\Models\JenisLaporan;
use App\Models\Laporan;
use App\Models\User;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Tests\TestCase;

class ReportManagementApiTest extends TestCase
{
    use RefreshDatabase;

    public function test_guest_cannot_access_incoming_reports(): void
    {
        $this->getJson('/api/reports')
            ->assertUnauthorized()
            ->assertJsonPath('status', 'error')
            ->assertJsonPath('data', null);
    }

    public function test_superadmin_can_list_all_reports(): void
    {
        $superadmin = User::factory()->create(['role' => 'superadmin']);
        $reporter = User::factory()->create(['role' => 'pelapor']);
        $petugas = User::factory()->create(['role' => 'petugas']);
        $jenis = $this->createJenis();
        $this->createReport($reporter, $jenis, null);
        $this->createReport($reporter, $jenis, $petugas);

        $this->actingAs($superadmin, 'web')
            ->getJson('/api/reports')
            ->assertOk()
            ->assertJsonPath('status', 'success')
            ->assertJsonCount(2, 'data.reports');
    }

    public function test_petugas_only_sees_and_opens_assigned_reports(): void
    {
        $petugas = User::factory()->create(['role' => 'petugas']);
        $anotherPetugas = User::factory()->create(['role' => 'petugas']);
        $reporter = User::factory()->create(['role' => 'pelapor']);
        $jenis = $this->createJenis();
        $assignedReport = $this->createReport($reporter, $jenis, $petugas);
        $otherReport = $this->createReport($reporter, $jenis, $anotherPetugas);

        $this->actingAs($petugas, 'web')
            ->getJson('/api/reports')
            ->assertOk()
            ->assertJsonCount(1, 'data.reports')
            ->assertJsonPath('data.reports.0.id_laporan', $assignedReport->id_laporan);

        $this->actingAs($petugas, 'web')
            ->getJson('/api/reports/'.$otherReport->id_laporan)
            ->assertNotFound();
    }

    public function test_superadmin_can_assign_a_report_to_a_petugas(): void
    {
        $superadmin = User::factory()->create(['role' => 'superadmin']);
        $petugas = User::factory()->create(['role' => 'petugas']);
        $reporter = User::factory()->create(['role' => 'pelapor']);
        $report = $this->createReport($reporter, $this->createJenis(), null);

        $this->actingAs($superadmin, 'web')
            ->patchJson('/api/reports/'.$report->id_laporan, [
                'id_petugas' => $petugas->getKey(),
            ])
            ->assertOk()
            ->assertJsonPath('data.report.id_petugas', $petugas->getKey());

        $this->assertDatabaseHas('laporan', [
            'id_laporan' => $report->id_laporan,
            'id_petugas' => $petugas->getKey(),
        ]);
        $this->assertDatabaseHas('notifikasi', [
            'id_users' => $petugas->getKey(),
            'id_laporan' => $report->id_laporan,
            'judul' => 'Laporan ditugaskan kepada Anda',
            'status_baca' => false,
        ]);
    }

    public function test_superadmin_does_not_notify_a_petugas_when_report_is_not_assigned(): void
    {
        $superadmin = User::factory()->create(['role' => 'superadmin']);
        $petugas = User::factory()->create(['role' => 'petugas']);
        $reporter = User::factory()->create(['role' => 'pelapor']);
        $report = $this->createReport($reporter, $this->createJenis(), null);

        $this->actingAs($superadmin, 'web')
            ->patchJson('/api/reports/'.$report->id_laporan, [
                'status' => 'diverifikasi',
            ])
            ->assertOk();

        $this->assertDatabaseMissing('notifikasi', [
            'id_users' => $petugas->getKey(),
            'id_laporan' => $report->id_laporan,
        ]);
    }

    public function test_petugas_can_update_handling_fields_but_cannot_reassign(): void
    {
        $petugas = User::factory()->create(['role' => 'petugas']);
        $anotherPetugas = User::factory()->create(['role' => 'petugas']);
        $reporter = User::factory()->create(['role' => 'pelapor']);
        $report = $this->createReport($reporter, $this->createJenis(), $petugas);

        $this->actingAs($petugas, 'web')
            ->patchJson('/api/reports/'.$report->id_laporan, [
                'status' => 'investigasi',
                'catatan_penanganan' => 'Sedang dilakukan verifikasi.',
                'hasil_akhir' => 'Pemeriksaan masih berlangsung.',
            ])
            ->assertOk()
            ->assertJsonPath('data.report.status', 'investigasi')
            ->assertJsonPath('data.report.detail', 'Sedang dilakukan verifikasi.');

        $this->assertDatabaseHas('laporan', [
            'id_laporan' => $report->id_laporan,
            'status' => 'investigasi',
            'id_petugas' => $petugas->getKey(),
        ]);

        $this->actingAs($petugas, 'web')
            ->patchJson('/api/reports/'.$report->id_laporan, [
                'id_petugas' => $anotherPetugas->getKey(),
            ])
            ->assertUnprocessable()
            ->assertJsonPath('status', 'error')
            ->assertJsonStructure(['data' => ['errors' => ['id_petugas']]]);
    }

    public function test_superadmin_cannot_assign_a_report_to_a_non_petugas(): void
    {
        $superadmin = User::factory()->create(['role' => 'superadmin']);
        $reporter = User::factory()->create(['role' => 'pelapor']);
        $report = $this->createReport($reporter, $this->createJenis(), null);

        $this->actingAs($superadmin, 'web')
            ->patchJson('/api/reports/'.$report->id_laporan, [
                'id_petugas' => $reporter->getKey(),
            ])
            ->assertUnprocessable()
            ->assertJsonPath('status', 'error');
    }

    private function createJenis(): JenisLaporan
    {
        return JenisLaporan::query()->create([
            'nama_jenis' => 'Penyalahgunaan Narkotika',
            'deskripsi' => 'Laporan dugaan penyalahgunaan narkotika.',
        ]);
    }

    private function createReport(User $reporter, JenisLaporan $jenis, ?User $petugas): Laporan
    {
        return Laporan::query()->create([
            'id_user' => $reporter->getKey(),
            'id_petugas' => $petugas?->getKey(),
            'id_jenis' => $jenis->id_jenis,
            'deskripsi_kejadian' => 'Aktivitas mencurigakan di area kampus.',
            'nama_tempat' => 'Gedung GSG POLINELA',
            'detail_tempat' => 'Sisi tangga dekat gerbang utama',
            'waktu_kejadian' => now(),
            'status' => 'menunggu',
            'tanggal_laporan' => now(),
        ]);
    }
}
