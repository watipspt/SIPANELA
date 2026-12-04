<?php

namespace Database\Seeders;

use App\Models\JenisLaporan;
use Illuminate\Database\Seeder;

class JenisLaporanSeeder extends Seeder
{
    public function run(): void
    {
        $categories = [
            'Pengedaran Narkotika' => 'Laporan dugaan pengedaran narkotika.',
            'Penyalahgunaan Narkotika' => 'Laporan dugaan penyalahgunaan narkotika.',
            'Minuman Keras' => 'Laporan terkait minuman keras.',
            'Lainnya' => 'Laporan kejadian lain yang perlu ditindaklanjuti.',
        ];

        foreach ($categories as $name => $description) {
            JenisLaporan::query()->updateOrCreate(
                ['nama_jenis' => $name],
                ['deskripsi' => $description],
            );
        }
    }
}
