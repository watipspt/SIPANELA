package com.example.sipanela.network;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.util.Map;

import okhttp3.ResponseBody;
import retrofit2.Response;

public final class ApiErrorParser {

    private ApiErrorParser() {
    }

    @NonNull
    public static String parseHttpError(@Nullable Response<?> response) {
        if (response == null) {
            return "Terjadi kesalahan saat menghubungi server.";
        }

        int code = response.code();
        String rawBody = readErrorBody(response.errorBody());
        if (rawBody != null && !rawBody.trim().isEmpty()) {
            String extracted = extractMessageFromJson(rawBody);
            if (extracted != null && !extracted.trim().isEmpty()) {
                return extracted;
            }
        }

        if (code == 401) {
            return "Sesi tidak valid atau kredensial salah.";
        }
        if (code == 403) {
            return "Anda tidak memiliki izin untuk mengakses fitur ini.";
        }
        if (code == 422) {
            return "Data yang dikirim tidak valid.";
        }
        if (code == 429) {
            return "Terlalu banyak percobaan. Silakan coba beberapa saat lagi.";
        }
        if (code >= 500) {
            return "Terjadi kesalahan pada server. Silakan coba lagi nanti.";
        }

        return "Permintaan gagal (kode " + code + ").";
    }

    @NonNull
    public static String parseNetworkFailure(@Nullable Throwable throwable) {
        if (throwable instanceof SocketTimeoutException) {
            return "Koneksi ke server melebihi batas waktu. Periksa jaringan Anda.";
        }
        if (throwable instanceof UnknownHostException || throwable instanceof ConnectException) {
            return "Tidak dapat terhubung ke server. Periksa koneksi internet Anda.";
        }
        if (throwable instanceof IOException) {
            return "Gangguan jaringan terjadi. Silakan coba lagi.";
        }
        return "Terjadi kesalahan tak terduga. Silakan coba lagi.";
    }

    @Nullable
    private static String readErrorBody(@Nullable ResponseBody errorBody) {
        if (errorBody == null) {
            return null;
        }
        try {
            return errorBody.string();
        } catch (IOException ignored) {
            return null;
        }
    }

    @Nullable
    private static String extractMessageFromJson(@NonNull String json) {
        try {
            JsonElement rootElement = JsonParser.parseString(json);
            if (!rootElement.isJsonObject()) {
                return null;
            }

            JsonObject root = rootElement.getAsJsonObject();

            if (root.has("data") && root.get("data").isJsonObject()) {
                JsonObject dataObj = root.getAsJsonObject("data");
                if (dataObj.has("errors") && dataObj.get("errors").isJsonObject()) {
                    String firstFieldError = extractFirstFieldError(dataObj.getAsJsonObject("errors"));
                    if (firstFieldError != null) {
                        return firstFieldError;
                    }
                }
            }

            if (root.has("message") && root.get("message").isJsonPrimitive()) {
                return root.get("message").getAsString();
            }
        } catch (RuntimeException ignored) {
            return null;
        }
        return null;
    }

    @Nullable
    private static String extractFirstFieldError(@NonNull JsonObject errors) {
        for (Map.Entry<String, JsonElement> entry : errors.entrySet()) {
            JsonElement value = entry.getValue();
            if (value != null && value.isJsonArray()) {
                JsonArray arr = value.getAsJsonArray();
                if (!arr.isEmpty() && arr.get(0).isJsonPrimitive()) {
                    return arr.get(0).getAsString();
                }
            }
        }
        return null;
    }
}
