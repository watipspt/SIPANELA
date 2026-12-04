package com.example.sipanela.network;

import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.OpenableColumns;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.model.GlideUrl;
import com.bumptech.glide.load.model.LazyHeaders;
import com.example.sipanela.BuildConfig;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;

public final class ApiUtils {

    public static final long MAX_ATTACHMENT_BYTES = 10L * 1024L * 1024L;
    private static final Locale LOCALE_ID = new Locale("id", "ID");

    private ApiUtils() {
    }

    @NonNull
    public static String resolveApiUrl(@Nullable String relativeOrAbsolute) {
        if (relativeOrAbsolute == null || relativeOrAbsolute.trim().isEmpty()) {
            return "";
        }
        String trimmed = relativeOrAbsolute.trim();
        if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            return trimmed;
        }
        String base = BuildConfig.API_BASE_URL.endsWith("/")
                ? BuildConfig.API_BASE_URL
                : BuildConfig.API_BASE_URL + "/";
        if (trimmed.startsWith("/")) {
            trimmed = trimmed.substring(1);
        }
        return base + trimmed;
    }

    public static void loadPublicImage(@NonNull Context context, @Nullable String imageUrl, @NonNull ImageView target, int placeholderRes) {
        String fullUrl = resolveApiUrl(imageUrl);
        if (fullUrl.isEmpty()) {
            target.setImageResource(placeholderRes);
            return;
        }
        Glide.with(context)
                .load(fullUrl)
                .placeholder(placeholderRes)
                .error(placeholderRes)
                .into(target);
    }

    public static void loadAuthorizedImage(@NonNull Context context, @NonNull String relativePath, @NonNull ImageView target, int placeholderRes) {
        String fullUrl = resolveApiUrl(relativePath);
        if (fullUrl.isEmpty()) {
            target.setImageResource(placeholderRes);
            return;
        }
        String token = new SessionManager(context).getToken();
        LazyHeaders.Builder headers = new LazyHeaders.Builder()
                .addHeader("Accept", "application/json");
        if (token != null && !token.trim().isEmpty()) {
            headers.addHeader("Authorization", "Bearer " + token.trim());
        }
        GlideUrl glideUrl = new GlideUrl(fullUrl, headers.build());
        Glide.with(context)
                .load(glideUrl)
                .placeholder(placeholderRes)
                .error(placeholderRes)
                .into(target);
    }

    @NonNull
    public static String formatDisplayPhone(@Nullable String rawNoHp) {
        if (rawNoHp == null || rawNoHp.trim().isEmpty()) {
            return "-";
        }
        String digits = rawNoHp.replaceAll("[^0-9]", "");
        if (digits.isEmpty()) {
            return rawNoHp.trim();
        }
        if (digits.startsWith("62")) {
            return "+" + digits;
        }
        if (digits.startsWith("0")) {
            return "+62 " + digits.substring(1);
        }
        if (digits.startsWith("8")) {
            return "+62 " + digits;
        }
        return digits;
    }

    @NonNull
    public static String formatTicketNumber(int idLaporan, @Nullable String existingTicket) {
        if (existingTicket != null && !existingTicket.trim().isEmpty()) {
            return existingTicket.trim();
        }
        return String.format(Locale.US, "SPN-%06d", idLaporan);
    }

    @NonNull
    public static String formatIndonesianDateTime(@Nullable String isoDate) {
        Date parsed = parseIsoDate(isoDate);
        if (parsed == null) {
            return isoDate != null ? isoDate : "-";
        }
        SimpleDateFormat out = new SimpleDateFormat("dd MMM yyyy, HH:mm 'WIB'", LOCALE_ID);
        out.setTimeZone(TimeZone.getTimeZone("Asia/Jakarta"));
        return out.format(parsed);
    }

    @NonNull
    public static String formatIndonesianDateShort(@Nullable String isoDate) {
        Date parsed = parseIsoDate(isoDate);
        if (parsed == null) {
            return isoDate != null ? isoDate : "-";
        }
        SimpleDateFormat out = new SimpleDateFormat("dd MMM yyyy", LOCALE_ID);
        out.setTimeZone(TimeZone.getTimeZone("Asia/Jakarta"));
        return out.format(parsed);
    }

    @NonNull
    public static String formatRelativeTime(@Nullable String isoDate) {
        Date parsed = parseIsoDate(isoDate);
        if (parsed == null) {
            return isoDate != null ? isoDate : "";
        }
        long diffMs = System.currentTimeMillis() - parsed.getTime();
        if (diffMs < 60_000L) {
            return "Baru saja";
        }
        long minutes = diffMs / 60_000L;
        if (minutes < 60L) {
            return minutes + " mnt lalu";
        }
        long hours = minutes / 60L;
        if (hours < 24L) {
            return hours + " jam lalu";
        }
        long days = hours / 24L;
        if (days == 1L) {
            return "Kemarin";
        }
        return formatIndonesianDateShort(isoDate);
    }

    @Nullable
    public static Date parseIsoDate(@Nullable String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        String normalized = value.trim();
        String[] patterns = new String[]{
                "yyyy-MM-dd'T'HH:mm:ss.SSSSSS'Z'",
                "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
                "yyyy-MM-dd'T'HH:mm:ss'Z'",
                "yyyy-MM-dd'T'HH:mm:ssXXX",
                "yyyy-MM-dd HH:mm:ss",
                "yyyy-MM-dd'T'HH:mm"
        };
        for (String pattern : patterns) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat(pattern, Locale.US);
                if (pattern.endsWith("'Z'")) {
                    sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
                }
                return sdf.parse(normalized);
            } catch (ParseException ignored) {
            }
        }
        return null;
    }

    @NonNull
    public static RequestBody textPart(@NonNull String value) {
        return RequestBody.create(value, MediaType.parse("text/plain"));
    }

    @Nullable
    public static String queryFileName(@NonNull Context context, @NonNull Uri uri) {
        try (Cursor cursor = context.getContentResolver().query(uri, null, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (idx >= 0) {
                    return cursor.getString(idx);
                }
            }
        } catch (RuntimeException ignored) {
        }
        return "bukti_laporan.jpg";
    }

    public static long queryFileSize(@NonNull Context context, @NonNull Uri uri) {
        try (Cursor cursor = context.getContentResolver().query(uri, null, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int idx = cursor.getColumnIndex(OpenableColumns.SIZE);
                if (idx >= 0 && !cursor.isNull(idx)) {
                    return cursor.getLong(idx);
                }
            }
        } catch (RuntimeException ignored) {
        }
        return -1L;
    }

    @NonNull
    public static MultipartBody.Part createImagePart(@NonNull Context context, @NonNull Uri uri, @NonNull String fieldName) throws IOException {
        ContentResolver resolver = context.getContentResolver();
        String mimeType = resolver.getType(uri);
        if (mimeType == null || (!mimeType.equals("image/jpeg") && !mimeType.equals("image/png") && !mimeType.equals("image/jpg"))) {
            throw new IOException("Format file harus JPG atau PNG.");
        }

        String ext = mimeType.equals("image/png") ? ".png" : ".jpg";
        File tempFile = File.createTempFile("sipanela_evidence_", ext, context.getCacheDir());
        long totalBytes = 0L;

        try (InputStream in = resolver.openInputStream(uri);
             FileOutputStream out = new FileOutputStream(tempFile)) {
            if (in == null) {
                throw new IOException("Gagal membaca file foto yang dipilih.");
            }
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) != -1) {
                totalBytes += read;
                if (totalBytes > MAX_ATTACHMENT_BYTES) {
                    throw new IOException("Ukuran foto melebihi batas maksimal 10 MB.");
                }
                out.write(buffer, 0, read);
            }
        } catch (IOException e) {
            //noinspection ResultOfMethodCallIgnored
            tempFile.delete();
            throw e;
        }

        String uploadName = queryFileName(context, uri);
        if (uploadName == null || uploadName.trim().isEmpty()) {
            uploadName = "evidence" + ext;
        }
        RequestBody requestFile = RequestBody.create(tempFile, MediaType.parse(mimeType));
        return MultipartBody.Part.createFormData(fieldName, uploadName, requestFile);
    }
}
