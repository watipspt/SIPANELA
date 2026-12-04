<?php

require dirname(__DIR__).'/vendor/autoload.php';
$app = require dirname(__DIR__).'/bootstrap/app.php';
$app->make(Illuminate\Contracts\Console\Kernel::class)->bootstrap();

try {
    Illuminate\Support\Facades\Mail::raw(
        'Tes koneksi SMTP SIPANELA',
        function ($message): void {
            $message->to(config('mail.from.address'))
                ->subject('Tes SMTP SIPANELA');
        }
    );
    fwrite(STDOUT, "SMTP_OK\n");
} catch (Throwable $exception) {
    fwrite(STDOUT, 'SMTP_ERROR: '.get_class($exception).' :: '.$exception->getMessage()."\n");
}
