<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;
use Illuminate\Database\Eloquent\Relations\HasMany;
use Illuminate\Database\Eloquent\Relations\HasOne;

class Laporan extends Model
{
    protected $table = 'laporan';

    protected $primaryKey = 'id_laporan';

    public $timestamps = false;

    protected $fillable = [
        'id_user',
        'id_petugas',
        'id_jenis',
        'deskripsi_kejadian',
        'nama_tempat',
        'detail_tempat',
        'waktu_kejadian',
        'status',
        'tanggal_laporan',
        'catatan_penanganan',
        'hasil_akhir',
    ];

    protected function casts(): array
    {
        return [
            'waktu_kejadian' => 'datetime',
            'tanggal_laporan' => 'datetime',
        ];
    }

    public function jenis(): BelongsTo
    {
        return $this->belongsTo(JenisLaporan::class, 'id_jenis', 'id_jenis');
    }

    public function pelapor(): BelongsTo
    {
        return $this->belongsTo(User::class, 'id_user', 'id_users');
    }

    public function petugas(): BelongsTo
    {
        return $this->belongsTo(User::class, 'id_petugas', 'id_users');
    }

    public function buktiPendukung(): HasMany
    {
        return $this->hasMany(BuktiPendukung::class, 'id_laporan', 'id_laporan');
    }

    public function survey(): HasOne
    {
        return $this->hasOne(Survey::class, 'id_laporan', 'id_laporan')
            ->latestOfMany('tanggal_pengisian');
    }
}
