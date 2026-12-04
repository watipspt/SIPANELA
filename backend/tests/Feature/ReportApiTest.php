<?php

namespace Tests\Feature;

use App\Models\JenisLaporan;
use App\Models\Laporan;
use App\Models\User;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Illuminate\Http\UploadedFile;
use Illuminate\Support\Facades\Storage;
use Tests\TestCase;

class ReportApiTest extends TestCase
{
    use RefreshDatabase;

    public function test_guest_cannot_submit_a_report(): void
    {
        $this->postJson('/api/reports', [])
            ->assertUnauthorized();
    }

    public function test_authenticated_user_can_submit_a_report_with_private_evidence(): void
    {
        Storage::fake('local');

        $user = User::factory()->create(['role' => 'pelapor']);
        $jenis = JenisLaporan::query()->create([
            'nama_jenis' => 'Penyalahgunaan Narkotika',
            'deskripsi' => 'Laporan dugaan penyalahgunaan narkotika.',
        ]);

        $response = $this->actingAs($user, 'web')->post('/api/reports', [
            'category' => $jenis->nama_jenis,
            'description' => 'Terlihat aktivitas mencurigakan di area kampus.',
            'dateTime' => '2026-11-29T19:00',
            'zone' => 'Gedung GSG POLINELA',
            'specificLocation' => 'Sisi tangga dekat gerbang utama',
            'attachment' => UploadedFile::fake()->image('bukti.jpg'),
        ], ['Accept' => 'application/json']);

        $response->assertCreated()
            ->assertJsonPath('status', 'success')
            ->assertJsonPath('data.report.status', 'menunggu');

        $report = Laporan::query()->firstOrFail();
        $this->assertSame($user->getKey(), $report->id_user);
        $this->assertSame('Gedung GSG POLINELA', $report->nama_tempat);
        $this->assertSame('Sisi tangga dekat gerbang utama', $report->detail_tempat);
        $this->assertDatabaseHas('bukti_pendukung', [
            'id_laporan' => $report->id_laporan,
        ]);
        $this->assertDatabaseHas('notifikasi', [
            'id_users' => $user->getKey(),
            'id_laporan' => $report->id_laporan,
            'judul' => 'Laporan berhasil dikirim',
            'status_baca' => false,
        ]);

        $evidencePath = $report->buktiPendukung()->value('file_path');
    }

    public function test_submitting_a_report_notifies_only_the_reporter_and_superadmin(): void
    {
        $reporter = User::factory()->create(['role' => 'pelapor']);
        $superadmin = User::factory()->create(['role' => 'superadmin']);
        $petugas = User::factory()->create(['role' => 'petugas']);
        $otherReporter = User::factory()->create(['role' => 'pelapor']);
        $jenis = JenisLaporan::query()->create([
            'nama_jenis' => 'Pengedaran Narkotika',
            'deskripsi' => 'Laporan dugaan pengedaran narkotika.',
        ]);

        $this->actingAs($reporter, 'web')->postJson('/api/reports', [
            'category' => $jenis->nama_jenis,
            'description' => 'Terlihat transaksi mencurigakan di kantin.',
            'dateTime' => '2026-11-29T19:00',
            'zone' => 'Kantin GKB',
            'specificLocation' => 'Meja pojok dekat pintu keluar',
        ])->assertCreated();

        $report = Laporan::query()->firstOrFail();

        $this->assertDatabaseHas('notifikasi', [
            'id_users' => $reporter->getKey(),
            'id_laporan' => $report->id_laporan,
            'judul' => 'Laporan berhasil dikirim',
        ]);
        $this->assertDatabaseHas('notifikasi', [
            'id_users' => $superadmin->getKey(),
            'id_laporan' => $report->id_laporan,
            'judul' => 'Laporan baru memerlukan tindakan',
        ]);
        $this->assertDatabaseMissing('notifikasi', [
            'id_users' => $petugas->getKey(),
            'id_laporan' => $report->id_laporan,
        ]);
        $this->assertDatabaseMissing('notifikasi', [
            'id_users' => $otherReporter->getKey(),
        ]);
    }
}
