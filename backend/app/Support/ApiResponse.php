<?php

namespace App\Support;

use Illuminate\Http\JsonResponse;

final class ApiResponse
{
    public static function success(mixed $data, string $message, int $httpStatus = 200): JsonResponse
    {
        return response()->json([
            'status' => 'success',
            'message' => $message,
            'data' => $data,
        ], $httpStatus);
    }

    public static function error(
        string $message,
        mixed $data = null,
        int $httpStatus = 400,
        array $headers = [],
    ): JsonResponse
    {
        return response()->json([
            'status' => 'error',
            'message' => $message,
            'data' => $data,
        ], $httpStatus, $headers);
    }
}
