<?php

use App\Support\ApiResponse;
use Illuminate\Auth\Access\AuthorizationException;
use Illuminate\Auth\AuthenticationException;
use Illuminate\Database\Eloquent\ModelNotFoundException;
use Illuminate\Foundation\Application;
use Illuminate\Foundation\Configuration\Exceptions;
use Illuminate\Foundation\Configuration\Middleware;
use Illuminate\Http\Request;
use Illuminate\Validation\ValidationException;
use Symfony\Component\HttpKernel\Exception\HttpExceptionInterface;

return Application::configure(basePath: dirname(__DIR__))
    ->withRouting(
        web: __DIR__.'/../routes/web.php',
        api: __DIR__.'/../routes/api.php',
        commands: __DIR__.'/../routes/console.php',
        health: '/up',
    )
    ->withMiddleware(function (Middleware $middleware): void {
        $middleware->statefulApi();
        $middleware->validateCsrfTokens(except: [
            'api/register',
            'api/mobile/login',
            'api/mobile/logout',
        ]);
    })
    ->withExceptions(function (Exceptions $exceptions): void {
        $exceptions->render(function (Throwable $exception, Request $request) {
            if (!$request->is('api', 'api/*')) {
                return null;
            }

            if ($exception instanceof ValidationException) {
                return ApiResponse::error(
                    'Data yang dikirim tidak valid.',
                    ['errors' => $exception->errors()],
                    422,
                );
            }

            if ($exception instanceof AuthenticationException) {
                return ApiResponse::error('Sesi tidak valid atau telah berakhir.', null, 401);
            }

            if ($exception instanceof AuthorizationException) {
                return ApiResponse::error(
                    $exception->getMessage() ?: 'Anda tidak memiliki izin untuk melakukan tindakan ini.',
                    null,
                    403,
                );
            }

            if ($exception instanceof ModelNotFoundException) {
                return ApiResponse::error('Data tidak ditemukan.', null, 404);
            }

            if ($exception instanceof HttpExceptionInterface) {
                $statusCode = $exception->getStatusCode();
                $message = $exception->getMessage() ?: match ($statusCode) {
                    403 => 'Anda tidak memiliki izin untuk melakukan tindakan ini.',
                    404 => 'Data tidak ditemukan.',
                    419 => 'Sesi telah kedaluwarsa. Muat ulang halaman dan coba lagi.',
                    429 => 'Terlalu banyak permintaan. Silakan coba beberapa saat lagi.',
                    default => $statusCode >= 500
                        ? 'Terjadi kesalahan pada server.'
                        : 'Permintaan tidak dapat diproses.',
                };

                return ApiResponse::error(
                    $message,
                    null,
                    $statusCode,
                    $exception->getHeaders(),
                );
            }

            return ApiResponse::error('Terjadi kesalahan pada server.', null, 500);
        });
    })->create();
