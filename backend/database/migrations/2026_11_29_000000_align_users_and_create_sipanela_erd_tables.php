<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::table('users', function (Blueprint $table) {
            $table->renameColumn('id', 'id_users');
        });

        Schema::table('users', function (Blueprint $table) {
            $table->increments('id_users')->change();
            $table->string('name', 75)->change();
            $table->string('email', 75)->change();
            $table->string('jabatan', 25)->nullable();
            $table->string('username', 30)->nullable();
            $table->bigInteger('no_hp')->nullable();
            $table->string('role', 30)->nullable();
        });

        Schema::table('users', function (Blueprint $table) {
            $table->dropColumn(['email_verified_at', 'remember_token', 'updated_at']);
        });

        Schema::create('jenis_laporan', function (Blueprint $table) {
            $table->increments('id_jenis');
            $table->string('nama_jenis', 30);
            $table->text('deskripsi');
        });

        Schema::create('kategori_artikel', function (Blueprint $table) {
            $table->increments('id_category');
            $table->string('nama_kategori', 50);
        });

        Schema::create('laporan', function (Blueprint $table) {
            $table->increments('id_laporan');
            $table->unsignedInteger('id_user');
            $table->unsignedInteger('id_jenis');
            $table->text('deskripsi_kejadian'); 
            $table->string('nama_tempat', 100);
            $table->string('detail_tempat', 150);
            $table->timestamp('waktu_kejadian');
            $table->enum('status', ['menunggu', 'diverifikasi','investigasi','selesai', 'ditolak']);
            $table->timestamp('tanggal_laporan');

            $table->foreign('id_user')->references('id_users')->on('users');
            $table->foreign('id_jenis')->references('id_jenis')->on('jenis_laporan');
        });

        Schema::create('bukti_pendukung', function (Blueprint $table) {
            $table->increments('id_bukti');
            $table->unsignedInteger('id_laporan');
            $table->string('file_path', 65);
            $table->timestamp('tanggal_upload');

            $table->foreign('id_laporan')->references('id_laporan')->on('laporan');
        });

        Schema::create('artikel', function (Blueprint $table) {
            $table->increments('id_artikel');
            $table->unsignedInteger('id_user');
            $table->unsignedInteger('id_category');
            $table->string('judul', 150);
            $table->text('deskripsi');
            $table->string('file_foto', 75);
            $table->timestamp('tanggal_upload');
            $table->boolean('is_public');

            $table->foreign('id_user')->references('id_users')->on('users');
            $table->foreign('id_category')->references('id_category')->on('kategori_artikel');
        });

        Schema::create('survey', function (Blueprint $table) {
            $table->increments('id_survey');
            $table->unsignedInteger('id_users');
            $table->unsignedInteger('id_laporan');
            $table->json('jawaban_detail');
            $table->timestamp('tanggal_pengisian');

            $table->foreign('id_users')->references('id_users')->on('users');
            $table->foreign('id_laporan')->references('id_laporan')->on('laporan');
        });

        Schema::create('verifikasi_laporan', function (Blueprint $table) {
            $table->increments('id_verifikasi');
            $table->unsignedInteger('id_laporan');
            $table->unsignedInteger('id_user');
            $table->string('status_verifikasi', 20);
            $table->text('catatan');
            $table->timestamp('tanggal_verifikasi');

            $table->foreign('id_laporan')->references('id_laporan')->on('laporan');
            $table->foreign('id_user')->references('id_users')->on('users');
        });

        Schema::create('notifikasi', function (Blueprint $table) {
            $table->increments('id_notifikasi');
            $table->unsignedInteger('id_users');
            $table->unsignedInteger('id_laporan');
            $table->string('judul', 75);
            $table->text('pesan');
            $table->boolean('status_baca');
            $table->timestamp('tanggal');

            $table->foreign('id_users')->references('id_users')->on('users');
            $table->foreign('id_laporan')->references('id_laporan')->on('laporan');
        });
    }

    public function down(): void
    {
        Schema::dropIfExists('notifikasi');
        Schema::dropIfExists('verifikasi_laporan');
        Schema::dropIfExists('survey');
        Schema::dropIfExists('artikel');
        Schema::dropIfExists('bukti_pendukung');
        Schema::dropIfExists('laporan');
        Schema::dropIfExists('kategori_artikel');
        Schema::dropIfExists('jenis_laporan');

        Schema::table('users', function (Blueprint $table) {
            $table->timestamp('email_verified_at')->nullable();
            $table->rememberToken();
            $table->timestamp('updated_at')->nullable();
            $table->dropColumn(['jabatan', 'username', 'no_hp', 'role']);
        });

        Schema::table('users', function (Blueprint $table) {
            $table->renameColumn('id_users', 'id');
        });

        Schema::table('users', function (Blueprint $table) {
            $table->bigIncrements('id')->change();
            $table->string('name')->change();
            $table->string('email')->change();
        });
    }
};
