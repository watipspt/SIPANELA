package com.example.sipanela.network;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.sipanela.network.model.UserDto;

public class SessionManager implements TokenProvider {

    private static final String PREF_NAME = "sipanela_auth_session";
    private static final String KEY_AUTH_TOKEN = "auth_token";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USER_NAME = "user_name";
    private static final String KEY_USER_JABATAN = "user_jabatan";
    private static final String KEY_USER_USERNAME = "user_username";
    private static final String KEY_USER_EMAIL = "user_email";
    private static final String KEY_USER_NO_HP = "user_no_hp";
    private static final String KEY_USER_ROLE = "user_role";

    private final SharedPreferences prefs;

    public SessionManager(@NonNull Context context) {
        this.prefs = context.getApplicationContext()
                .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void saveSession(@NonNull String token, @Nullable UserDto user) {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(KEY_AUTH_TOKEN, token);

        if (user != null) {
            editor.putInt(KEY_USER_ID, user.getIdUsers());
            editor.putString(KEY_USER_NAME, user.getName());
            editor.putString(KEY_USER_JABATAN, user.getJabatan());
            editor.putString(KEY_USER_USERNAME, user.getUsername());
            editor.putString(KEY_USER_EMAIL, user.getEmail());
            editor.putString(KEY_USER_NO_HP, user.getNoHp());
            editor.putString(KEY_USER_ROLE, user.getRole());
        }

        editor.apply();
    }

    @Nullable
    @Override
    public String getToken() {
        return prefs.getString(KEY_AUTH_TOKEN, null);
    }

    public boolean hasToken() {
        String token = getToken();
        return token != null && !token.trim().isEmpty();
    }

    @Nullable
    public UserDto getUser() {
        int id = prefs.getInt(KEY_USER_ID, -1);
        if (id <= 0) {
            return null;
        }

        return new UserDto(
                id,
                prefs.getString(KEY_USER_NAME, ""),
                prefs.getString(KEY_USER_JABATAN, ""),
                prefs.getString(KEY_USER_USERNAME, ""),
                prefs.getString(KEY_USER_EMAIL, ""),
                prefs.getString(KEY_USER_NO_HP, ""),
                prefs.getString(KEY_USER_ROLE, "")
        );
    }

    public void clearSession() {
        prefs.edit().clear().apply();
    }
}
