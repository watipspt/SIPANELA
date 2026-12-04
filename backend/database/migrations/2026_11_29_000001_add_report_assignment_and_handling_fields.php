<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::table('laporan', function (Blueprint $table) {
            $table->unsignedInteger('id_petugas')->nullable();
            $table->text('catatan_penanganan')->nullable();
            $table->text('hasil_akhir')->nullable();
            $table->foreign('id_petugas')->references('id_users')->on('users')->nullOnDelete();
        });
    }

    public function down(): void
    {
        Schema::table('laporan', function (Blueprint $table) {
            $table->dropForeign(['id_petugas']);
            $table->dropColumn(['id_petugas', 'catatan_penanganan', 'hasil_akhir']);
        });
    }
};
