<?php

namespace Database\Seeders;

use App\Models\User;
use Illuminate\Database\Console\Seeds\WithoutModelEvents;
use Illuminate\Database\Seeder;

class DatabaseSeeder extends Seeder
{
    use WithoutModelEvents;

    /**
     * Seed the application's database.
     */
    public function run(): void
    {
        // User::factory(10)->create();

        // User::factory()->create([
        //     'name' => "superadmin",
        //     'username' => "superadmin",
        //     'email' => "test@gmail.com",
        //     'jabatan' => "dosen",
        //     'no_hp' => '0895601710055',
        //     'role' => "superadmin",
        //     'password' => "superadmin123",
        // ]);

        User::factory()->create([
            'name' => "Rizky Pandu",
            'username' => "petugas2",
            'email' => "test3@gmail.com",
            'jabatan' => "dosen",
            'no_hp' => '0895601710055',
            'role' => "petugas",
            'password' => "petugas123",
        ]);
    }
}
