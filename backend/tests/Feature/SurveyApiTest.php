<?php

namespace Tests\Feature;

use App\Models\JenisLaporan;
use App\Models\Laporan;
use App\Models\Survey;
use App\Models\User;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Tests\TestCase;

class SurveyApiTest extends TestCase
{
    use RefreshDatabase;

    public function test_guest_cannot_access_surveys(): void
    {
        $this->getJson('/api/surveys')->assertUnauthorized();
    }

    public function test_reporter_only_sees_their_completed_reports_in_survey_list(): void
    {
        $reporter = User::factory()->create(['role' => 'pelapor']);
        $anotherReporter = User::factory()->create(['role' => 'pelapor']);
        $jenis = $this->createJenis();
        $eligibleReport = $this->createReport($reporter, $jenis);
        $unfinishedReport = $this->createReport($reporter, $jenis, 'menunggu');
        $otherReport = $this->createReport($anotherReporter, $jenis);

        $this->actingAs($reporter, 'web')
            ->getJson('/api/surveys')
            ->assertOk()
            ->assertJsonCount(1, 'data.surveys')
            ->assertJsonPath('data.surveys.0.id_laporan', $eligibleReport->id_laporan)
            ->assertJsonPath('data.surveys.0.pelapor', $reporter->name)
            ->assertJsonPath('data.surveys.0.canSubmit', true)
            ->assertJsonMissing(['id_laporan' => $unfinishedReport->id_laporan])
            ->assertJsonMissing(['id_laporan' => $otherReport->id_laporan]);
    }

    public function test_petugas_only_sees_submitted_surveys_for_assigned_reports(): void
    {
        $petugas = User::factory()->create(['role' => 'petugas']);
        $anotherPetugas = User::factory()->create(['role' => 'petugas']);
        $reporter = User::factory()->create(['role' => 'pelapor']);
        $jenis = $this->createJenis();
        $assignedReport = $this->createReport($reporter, $jenis, 'selesai', $petugas);
        $otherReport = $this->createReport($reporter, $jenis, 'selesai', $anotherPetugas);
        $this->createSurvey($reporter, $assignedReport);
        $this->createSurvey($reporter, $otherReport);

        $this->actingAs($petugas, 'web')
            ->getJson('/api/surveys')
            ->assertOk()
            ->assertJsonCount(1, 'data.surveys')
            ->assertJsonPath('data.surveys.0.id_laporan', $assignedReport->id_laporan)
            ->assertJsonPath('data.surveys.0.sudahDiisi', true);

        $this->actingAs($petugas, 'web')
            ->getJson('/api/surveys/'.$otherReport->id_laporan)
            ->assertNotFound();
    }

    public function test_superadmin_can_see_all_submitted_surveys(): void
    {
        $superadmin = User::factory()->create(['role' => 'superadmin']);
        $reporter = User::factory()->create(['role' => 'pelapor']);
        $jenis = $this->createJenis();
        $firstReport = $this->createReport($reporter, $jenis);
        $secondReport = $this->createReport($reporter, $jenis);
        $this->createSurvey($reporter, $firstReport);
        $this->createSurvey($reporter, $secondReport);

        $this->actingAs($superadmin, 'web')
            ->getJson('/api/surveys')
            ->assertOk()
            ->assertJsonCount(2, 'data.surveys');
    }

    public function test_reporter_can_submit_once_for_their_completed_report(): void
    {
        $reporter = User::factory()->create(['role' => 'pelapor']);
        $report = $this->createReport($reporter, $this->createJenis());

        $this->actingAs($reporter, 'web')
            ->postJson('/api/surveys/'.$report->id_laporan, [
                'ratings' => [5, 4, 3],
            ])
            ->assertCreated()
            ->assertJsonPath('status', 'success')
            ->assertJsonPath('data.survey.ratings.0', 5)
            ->assertJsonPath('data.survey.ratings.1', 4)
            ->assertJsonPath('data.survey.ratings.2', 3);

        $this->assertDatabaseHas('survey', [
            'id_users' => $reporter->getKey(),
            'id_laporan' => $report->id_laporan,
        ]);

        $this->actingAs($reporter, 'web')
            ->postJson('/api/surveys/'.$report->id_laporan, [
                'ratings' => [1, 1, 1],
            ])
            ->assertStatus(409)
            ->assertJsonPath('status', 'error')
            ->assertJsonPath('message', 'Survei untuk laporan ini sudah pernah diisi.')
            ->assertJsonPath('data', null);
    }

    public function test_reporter_cannot_submit_for_an_incomplete_or_another_users_report(): void
    {
        $reporter = User::factory()->create(['role' => 'pelapor']);
        $anotherReporter = User::factory()->create(['role' => 'pelapor']);
        $jenis = $this->createJenis();
        $unfinishedReport = $this->createReport($reporter, $jenis, 'menunggu');
        $otherReport = $this->createReport($anotherReporter, $jenis);

        $this->actingAs($reporter, 'web')
            ->postJson('/api/surveys/'.$unfinishedReport->id_laporan, ['ratings' => [5, 5, 5]])
            ->assertNotFound();

        $this->actingAs($reporter, 'web')
            ->postJson('/api/surveys/'.$otherReport->id_laporan, ['ratings' => [5, 5, 5]])
            ->assertNotFound();
    }

    public function test_non_reporter_cannot_submit_a_survey(): void
    {
        $petugas = User::factory()->create(['role' => 'petugas']);
        $reporter = User::factory()->create(['role' => 'pelapor']);
        $report = $this->createReport($reporter, $this->createJenis());

        $this->actingAs($petugas, 'web')
            ->postJson('/api/surveys/'.$report->id_laporan, ['ratings' => [5, 5, 5]])
            ->assertForbidden()
            ->assertJsonPath('status', 'error');
    }

    private function createJenis(): JenisLaporan
    {
        return JenisLaporan::query()->create([
            'nama_jenis' => 'Penyalahgunaan Narkotika',
            'deskripsi' => 'Laporan dugaan penyalahgunaan narkotika.',
        ]);
    }

    private function createReport(
        User $reporter,
        JenisLaporan $jenis,
        string $status = 'selesai',
        ?User $petugas = null,
    ): Laporan {
        return Laporan::query()->create([
            'id_user' => $reporter->getKey(),
            'id_petugas' => $petugas?->getKey(),
            'id_jenis' => $jenis->id_jenis,
            'deskripsi_kejadian' => 'Aktivitas mencurigakan di area kampus.',
            'nama_tempat' => 'Gedung GSG POLINELA',
            'detail_tempat' => 'Sisi tangga dekat gerbang utama',
            'waktu_kejadian' => now(),
            'status' => $status,
            'tanggal_laporan' => now(),
        ]);
    }

    private function createSurvey(User $reporter, Laporan $report): Survey
    {
        return Survey::query()->create([
            'id_users' => $reporter->getKey(),
            'id_laporan' => $report->id_laporan,
            'jawaban_detail' => ['ratings' => [5, 4, 3]],
            'tanggal_pengisian' => now(),
        ]);
    }
}
