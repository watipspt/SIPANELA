package com.example.sipanela.network;

import android.content.Context;

import androidx.annotation.NonNull;

import com.example.sipanela.BuildConfig;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public final class ApiClient {

    private static final long CONNECT_TIMEOUT_SECONDS = 30L;
    private static final long READ_TIMEOUT_SECONDS = 30L;
    private static final long WRITE_TIMEOUT_SECONDS = 60L;

    private static volatile ApiService instance;

    private ApiClient() {
    }

    @NonNull
    public static ApiService getApiService(@NonNull Context context) {
        if (instance == null) {
            synchronized (ApiClient.class) {
                if (instance == null) {
                    SessionManager sessionManager = new SessionManager(context.getApplicationContext());
                    instance = createApiService(BuildConfig.API_BASE_URL, sessionManager);
                }
            }
        }
        return instance;
    }

    @NonNull
    public static ApiService createApiService(@NonNull String baseUrl, @NonNull TokenProvider tokenProvider) {
        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(CONNECT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .readTimeout(READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .writeTimeout(WRITE_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .addInterceptor(new AuthInterceptor(tokenProvider))
                .build();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(ensureTrailingSlash(baseUrl))
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        return retrofit.create(ApiService.class);
    }

    @NonNull
    private static String ensureTrailingSlash(@NonNull String url) {
        String trimmed = url.trim();
        return trimmed.endsWith("/") ? trimmed : trimmed + "/";
    }
}
