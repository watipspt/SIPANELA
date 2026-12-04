<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;

class Survey extends Model
{
    protected $table = 'survey';

    protected $primaryKey = 'id_survey';

    public $timestamps = false;

    protected $fillable = ['id_users', 'id_laporan', 'jawaban_detail', 'tanggal_pengisian'];

    protected function casts(): array
    {
        return [
            'jawaban_detail' => 'array',
            'tanggal_pengisian' => 'datetime',
        ];
    }

    public function laporan(): BelongsTo
    {
        return $this->belongsTo(Laporan::class, 'id_laporan', 'id_laporan');
    }

    public function user(): BelongsTo
    {
        return $this->belongsTo(User::class, 'id_users', 'id_users');
    }
}
