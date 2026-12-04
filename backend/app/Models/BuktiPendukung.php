<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;

class BuktiPendukung extends Model
{
    protected $table = 'bukti_pendukung';

    protected $primaryKey = 'id_bukti';

    public $timestamps = false;

    protected $fillable = ['id_laporan', 'file_path', 'tanggal_upload'];

    protected function casts(): array
    {
        return ['tanggal_upload' => 'datetime'];
    }

    public function laporan(): BelongsTo
    {
        return $this->belongsTo(Laporan::class, 'id_laporan', 'id_laporan');
    }
}
