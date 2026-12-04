<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\HasMany;

class JenisLaporan extends Model
{
    protected $table = 'jenis_laporan';

    protected $primaryKey = 'id_jenis';

    public $timestamps = false;

    protected $fillable = ['nama_jenis', 'deskripsi'];

    public function laporan(): HasMany
    {
        return $this->hasMany(Laporan::class, 'id_jenis', 'id_jenis');
    }
}
