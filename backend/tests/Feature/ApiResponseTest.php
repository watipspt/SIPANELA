<?php

namespace Tests\Feature;

use App\Support\ApiResponse;
use Tests\TestCase;

class ApiResponseTest extends TestCase
{
    public function test_success_response_uses_the_standard_envelope(): void
    {
        $response = ApiResponse::success([
            'id' => 101,
            'name' => 'Budi Santoso',
            'email' => 'budi@example.com',
        ], 'Data pengguna berhasil diambil');

        $this->assertSame([
            'status' => 'success',
            'message' => 'Data pengguna berhasil diambil',
            'data' => [
                'id' => 101,
                'name' => 'Budi Santoso',
                'email' => 'budi@example.com',
            ],
        ], $response->getData(true));
    }

    public function test_unmatched_api_route_uses_the_standard_error_envelope(): void
    {
        $this->getJson('/api/not-found')
            ->assertNotFound()
            ->assertJsonStructure(['status', 'message', 'data'])
            ->assertJsonPath('status', 'error')
            ->assertJsonPath('data', null);
    }
}
