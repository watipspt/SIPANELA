<?php

namespace Tests\Feature;

use App\Models\User;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Illuminate\Support\Facades\Hash;
use Tests\TestCase;

class AuthApiTest extends TestCase
{
    use RefreshDatabase;

    public function test_registration_creates_a_pelapor_without_returning_a_token(): void
    {
        $response = $this->postJson('/api/register', [
            'name' => 'Test Pelapor',
            'username' => 'test_pelapor',
            'email' => 'pelapor@example.com',
            'no_hp' => '08123456789',
            'password' => 'password123',
            'password_confirmation' => 'password123',
            'role' => 'superadmin',
        ]);

        $response->assertCreated()
            ->assertJsonPath('status', 'success')
            ->assertJsonPath('message', 'Anda telah berhasil daftar.')
            ->assertJsonPath('data.user.role', User::DEFAULT_ROLE)
            ->assertJsonMissingPath('data.access_token');

        $user = User::query()->where('email', 'pelapor@example.com')->firstOrFail();

        $this->assertSame(User::DEFAULT_ROLE, $user->role);
        $this->assertTrue(Hash::check('password123', $user->password));
    }

    public function test_superadmin_login_uses_a_session_cookie_and_logout_ends_the_session(): void
    {
        $user = User::factory()->create([
            'username' => 'test_superadmin',
            'email' => 'superadmin@example.com',
            'role' => 'superadmin',
        ]);

        $login = $this->withHeader('Origin', 'http://localhost:5173')->postJson('/api/login', [
            'username' => $user->username,
            'password' => 'password',
        ]);

        $login->assertOk()
            ->assertCookie(config('session.cookie'))
            ->assertJsonPath('status', 'success')
            ->assertJsonPath('data.user.id_users', $user->id_users)
            ->assertJsonPath('data.user.role', 'superadmin')
            ->assertJsonMissingPath('data.access_token');

        $this->assertTrue($login->getCookie(config('session.cookie'))->isHttpOnly());
        $this->assertAuthenticatedAs($user, 'web');

        $this->actingAs($user, 'web')
            ->withHeader('Origin', 'http://localhost:5173')
            ->postJson('/api/logout')
            ->assertOk()
            ->assertJsonPath('status', 'success')
            ->assertJsonPath('data', null);
        $this->assertGuest('web');
    }

    public function test_invalid_credentials_are_rejected(): void
    {
        $user = User::factory()->create();

        $this->withHeader('Origin', 'http://localhost:5173')->postJson('/api/login', [
            'username' => $user->email,
            'password' => 'wrong-password',
        ])->assertUnauthorized()
            ->assertJsonPath('status', 'error')
            ->assertJsonPath('message', 'Username dan password tidak sesuai.')
            ->assertJsonPath('data', null);
    }

    public function test_user_endpoint_requires_authentication(): void
    {
        $this->withHeader('Origin', 'http://localhost:5173')
            ->getJson('/api/user')
            ->assertUnauthorized()
            ->assertJsonPath('status', 'error')
            ->assertJsonPath('data', null);
    }

    public function test_validation_errors_use_the_standard_api_error_envelope(): void
    {
        $this->postJson('/api/register', [])
            ->assertUnprocessable()
            ->assertJsonPath('status', 'error')
            ->assertJsonStructure([
                'message',
                'data' => ['errors' => ['name']],
            ]);
    }

    public function test_authenticated_user_can_change_their_password(): void
    {
        $user = User::factory()->create([
            'password' => 'password',
        ]);

        $this->actingAs($user, 'web')
            ->postJson('/api/change-password', [
                'current_password' => 'password',
                'password' => 'password-baru-123',
                'password_confirmation' => 'password-baru-123',
            ])
            ->assertOk()
            ->assertJsonPath('status', 'success')
            ->assertJsonPath('message', 'Password akun Anda telah diperbarui.');

        $user->refresh();
        $this->assertTrue(Hash::check('password-baru-123', $user->password));
        $this->assertFalse(Hash::check('password', $user->password));
    }

    public function test_change_password_rejects_an_incorrect_current_password(): void
    {
        $user = User::factory()->create([
            'password' => 'password',
        ]);

        $this->actingAs($user, 'web')
            ->postJson('/api/change-password', [
                'current_password' => 'password-salah',
                'password' => 'password-baru-123',
                'password_confirmation' => 'password-baru-123',
            ])
            ->assertUnprocessable()
            ->assertJsonPath('status', 'error')
            ->assertJsonPath('message', 'Password lama tidak sesuai.');
    }
}
