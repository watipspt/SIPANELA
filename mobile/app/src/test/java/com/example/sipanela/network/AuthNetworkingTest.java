package com.example.sipanela.network;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.example.sipanela.network.model.ApiResponse;
import com.example.sipanela.network.model.LoginData;
import com.example.sipanela.network.model.LoginRequest;
import com.example.sipanela.network.model.RegisterRequest;
import com.example.sipanela.network.model.UserData;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.util.concurrent.atomic.AtomicReference;

import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import retrofit2.Response;

public class AuthNetworkingTest {

    private MockWebServer server;
    private AtomicReference<String> tokenStore;
    private ApiService apiService;

    @Before
    public void setUp() throws IOException {
        server = new MockWebServer();
        server.start();
        tokenStore = new AtomicReference<>(null);
        apiService = ApiClient.createApiService(server.url("/api/").toString(), tokenStore::get);
    }

    @After
    public void tearDown() throws IOException {
        if (server != null) {
            server.shutdown();
        }
    }

    @Test
    public void test_login_with_valid_credentials_receives_and_stores_bearer_token() throws Exception {
        server.enqueue(new MockResponse()
                .setResponseCode(200)
                .addHeader("Content-Type", "application/json")
                .setBody("{\"status\":\"success\",\"message\":\"Anda telah berhasil login.\",\"data\":{\"token\":\"1|sanctum_test_token\",\"token_type\":\"Bearer\",\"user\":{\"id_users\":5,\"name\":\"Pelapor Uji\",\"jabatan\":\"mahasiswa\",\"username\":\"21753042\",\"email\":\"pelapor@example.com\",\"no_hp\":\"8123456789\",\"role\":\"pelapor\"}}}"));

        Response<ApiResponse<LoginData>> response = apiService
                .mobileLogin(new LoginRequest("21753042", "password123", "android-test"))
                .execute();

        assertTrue(response.isSuccessful());
        assertNotNull(response.body());
        assertTrue(response.body().isSuccess());
        assertNotNull(response.body().getData());
        assertEquals("1|sanctum_test_token", response.body().getData().getToken());
        assertEquals("Bearer", response.body().getData().getTokenType());
        assertEquals("pelapor", response.body().getData().getUser().getRole());

        tokenStore.set(response.body().getData().getToken());

        RecordedRequest recorded = server.takeRequest();
        assertEquals("POST", recorded.getMethod());
        assertEquals("/api/mobile/login", recorded.getPath());
        assertEquals("application/json", recorded.getHeader("Accept"));
        assertNull(recorded.getHeader("Authorization"));
    }

    @Test
    public void test_login_with_invalid_credentials_returns_error_and_does_not_store_token() throws Exception {
        server.enqueue(new MockResponse()
                .setResponseCode(401)
                .addHeader("Content-Type", "application/json")
                .setBody("{\"status\":\"error\",\"message\":\"Username dan password tidak sesuai.\",\"data\":null}"));

        Response<ApiResponse<LoginData>> response = apiService
                .mobileLogin(new LoginRequest("21753042", "wrong", "android-test"))
                .execute();

        assertFalse(response.isSuccessful());
        assertEquals(401, response.code());
        assertEquals("Username dan password tidak sesuai.", ApiErrorParser.parseHttpError(response));
        assertNull(tokenStore.get());
    }

    @Test
    public void test_protected_endpoint_sends_authorization_bearer_header() throws Exception {
        tokenStore.set("1|sanctum_test_token");
        server.enqueue(new MockResponse()
                .setResponseCode(200)
                .addHeader("Content-Type", "application/json")
                .setBody("{\"status\":\"success\",\"message\":\"Data pengguna berhasil diambil.\",\"data\":{\"user\":{\"id_users\":5,\"name\":\"Pelapor Uji\",\"username\":\"21753042\",\"role\":\"pelapor\"}}}"));

        Response<ApiResponse<UserData>> response = apiService.getUser().execute();

        assertTrue(response.isSuccessful());
        assertNotNull(response.body());
        assertEquals(5, response.body().getData().getUser().getIdUsers());

        RecordedRequest recorded = server.takeRequest();
        assertEquals("GET", recorded.getMethod());
        assertEquals("/api/user", recorded.getPath());
        assertEquals("Bearer 1|sanctum_test_token", recorded.getHeader("Authorization"));
    }

    @Test
    public void test_protected_endpoint_rejects_invalid_token() throws Exception {
        tokenStore.set("invalid-token");
        server.enqueue(new MockResponse()
                .setResponseCode(401)
                .addHeader("Content-Type", "application/json")
                .setBody("{\"status\":\"error\",\"message\":\"Sesi tidak valid atau telah berakhir.\",\"data\":null}"));

        Response<ApiResponse<UserData>> response = apiService.getUser().execute();

        assertFalse(response.isSuccessful());
        assertEquals(401, response.code());
        assertEquals("Sesi tidak valid atau telah berakhir.", ApiErrorParser.parseHttpError(response));
    }

    @Test
    public void test_logout_sends_bearer_token_and_clears_local_token() throws Exception {
        tokenStore.set("1|sanctum_test_token");
        server.enqueue(new MockResponse()
                .setResponseCode(200)
                .addHeader("Content-Type", "application/json")
                .setBody("{\"status\":\"success\",\"message\":\"Logout berhasil.\",\"data\":null}"));

        Response<ApiResponse<Object>> response = apiService.mobileLogout().execute();

        assertTrue(response.isSuccessful());
        tokenStore.set(null);
        assertNull(tokenStore.get());

        RecordedRequest recorded = server.takeRequest();
        assertEquals("POST", recorded.getMethod());
        assertEquals("/api/mobile/logout", recorded.getPath());
        assertEquals("Bearer 1|sanctum_test_token", recorded.getHeader("Authorization"));
    }

    @Test
    public void test_unreachable_backend_returns_friendly_error_message() throws Exception {
        String closedUrl = server.url("/api/").toString();
        server.shutdown();

        ApiService offlineService = ApiClient.createApiService(closedUrl, tokenStore::get);
        IOException caught = null;
        try {
            offlineService.mobileLogin(new LoginRequest("21753042", "password", "android-test")).execute();
        } catch (IOException e) {
            caught = e;
        }

        assertNotNull(caught);
        String friendlyMessage = ApiErrorParser.parseNetworkFailure(caught);
        assertTrue(friendlyMessage.contains("Tidak dapat terhubung") || friendlyMessage.contains("Gangguan jaringan"));
    }

    @Test
    public void test_validation_error_422_extracts_first_field_message() throws Exception {
        server.enqueue(new MockResponse()
                .setResponseCode(422)
                .addHeader("Content-Type", "application/json")
                .setBody("{\"status\":\"error\",\"message\":\"Data yang dikirim tidak valid.\",\"data\":{\"errors\":{\"username\":[\"Username wajib diisi.\"]}}}"));

        Response<ApiResponse<LoginData>> response = apiService
                .mobileLogin(new LoginRequest("", "password", "android-test"))
                .execute();

        assertEquals(422, response.code());
        assertEquals("Username wajib diisi.", ApiErrorParser.parseHttpError(response));
    }

    @Test
    public void test_register_sends_expected_payload_and_parses_201_response() throws Exception {
        server.enqueue(new MockResponse()
                .setResponseCode(201)
                .addHeader("Content-Type", "application/json")
                .setBody("{\"status\":\"success\",\"message\":\"Anda telah berhasil daftar.\",\"data\":{\"user\":{\"id_users\":10,\"name\":\"Budi Santoso\",\"jabatan\":\"mahasiswa\",\"username\":\"21753099\",\"email\":\"budi@example.com\",\"no_hp\":81234567890,\"role\":\"pelapor\"}}}"));

        Response<ApiResponse<UserData>> response = apiService
                .register(new RegisterRequest("Budi Santoso", "21753099", "budi@example.com", "081234567890", "password123"))
                .execute();

        assertTrue(response.isSuccessful());
        assertEquals(201, response.code());
        assertNotNull(response.body());
        assertTrue(response.body().isSuccess());
        assertEquals("Anda telah berhasil daftar.", response.body().getMessage());
        assertEquals("pelapor", response.body().getData().getUser().getRole());

        RecordedRequest recorded = server.takeRequest();
        assertEquals("POST", recorded.getMethod());
        assertEquals("/api/register", recorded.getPath());
        String bodyText = recorded.getBody().readUtf8();
        assertTrue(bodyText.contains("\"name\":\"Budi Santoso\""));
        assertTrue(bodyText.contains("\"username\":\"21753099\""));
        assertTrue(bodyText.contains("\"email\":\"budi@example.com\""));
        assertTrue(bodyText.contains("\"no_hp\":\"081234567890\""));
        assertTrue(bodyText.contains("\"password\":\"password123\""));
    }

    @Test
    public void test_register_422_duplicate_email_extracts_error_message() throws Exception {
        server.enqueue(new MockResponse()
                .setResponseCode(422)
                .addHeader("Content-Type", "application/json")
                .setBody("{\"status\":\"error\",\"message\":\"Data yang dikirim tidak valid.\",\"data\":{\"errors\":{\"email\":[\"Email sudah terdaftar, silakan gunakan yang lain.\"]}}}"));

        Response<ApiResponse<UserData>> response = apiService
                .register(new RegisterRequest("Budi", "21753099", "budi@example.com", "081234567890", "password123"))
                .execute();

        assertEquals(422, response.code());
        assertEquals("Email sudah terdaftar, silakan gunakan yang lain.", ApiErrorParser.parseHttpError(response));
    }
}
