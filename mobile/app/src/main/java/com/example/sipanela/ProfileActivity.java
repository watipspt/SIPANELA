package com.example.sipanela;

import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.sipanela.network.ApiClient;
import com.example.sipanela.network.ApiUtils;
import com.example.sipanela.network.SessionManager;
import com.example.sipanela.network.model.ApiResponse;
import com.example.sipanela.network.model.UserData;
import com.example.sipanela.network.model.UserDto;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileActivity extends AppCompatActivity {

    private TextView tvProfileName, tvProfileIdentity, tvNpmNip, tvEmail, tvPhone;
    private LinearLayout btnChangePassword, btnSettings, btnLogout;
    private LinearLayout navBeranda, navStatus, navNotifikasi, navProfil;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_profile);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();
        bindProfileData();
        setupListeners();
    }

    private void initViews() {
        tvProfileName = findViewById(R.id.tvProfileName);
        tvProfileIdentity = findViewById(R.id.tvProfileIdentity);
        tvNpmNip = findViewById(R.id.tvNpmNip);
        tvEmail = findViewById(R.id.tvEmail);
        tvPhone = findViewById(R.id.tvPhone);

        btnChangePassword = findViewById(R.id.btnChangePassword);
        btnSettings = findViewById(R.id.btnSettings);
        btnLogout = findViewById(R.id.btnLogout);

        navBeranda = findViewById(R.id.navBeranda);
        navStatus = findViewById(R.id.navStatus);
        navNotifikasi = findViewById(R.id.navNotifikasi);
        navProfil = findViewById(R.id.navProfil);
    }

    private void setupListeners() {
        if (btnChangePassword != null) {
            btnChangePassword.setOnClickListener(v -> {
                Intent intent = new Intent(ProfileActivity.this, ChangePasswordActivity.class);
                startActivity(intent);
            });
        }

        if (btnSettings != null) {
            btnSettings.setOnClickListener(v -> {
                Intent intent = new Intent(ProfileActivity.this, SettingsActivity.class);
                startActivity(intent);
            });
        }

        if (btnLogout != null) {
            btnLogout.setOnClickListener(v -> showLogoutConfirmationDialog());
        }

        if (navBeranda != null) {
            navBeranda.setOnClickListener(v -> {
                Intent intent = new Intent(ProfileActivity.this, DashboardActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
            });
        }

        if (navStatus != null) {
            navStatus.setOnClickListener(v -> {
                Intent intent = new Intent(ProfileActivity.this, StatusActivity.class);
                startActivity(intent);
            });
        }

        if (navNotifikasi != null) {
            navNotifikasi.setOnClickListener(v -> {
                Intent intent = new Intent(ProfileActivity.this, NotificationActivity.class);
                startActivity(intent);
            });
        }
    }

    private void showLogoutConfirmationDialog() {
        com.google.android.material.bottomsheet.BottomSheetDialog bottomSheetDialog =
                new com.google.android.material.bottomsheet.BottomSheetDialog(this);
        android.view.View dialogView = getLayoutInflater().inflate(R.layout.dialog_logout_confirmation, null);
        bottomSheetDialog.setContentView(dialogView);

        if (bottomSheetDialog.getWindow() != null) {
            bottomSheetDialog.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT));
        }

        android.view.View btnConfirmLogout = dialogView.findViewById(R.id.btnConfirmLogout);
        android.view.View btnCancelLogout = dialogView.findViewById(R.id.btnCancelLogout);

        if (btnConfirmLogout != null) {
            btnConfirmLogout.setOnClickListener(v -> {
                bottomSheetDialog.dismiss();
                handleLogout();
            });
        }

        if (btnCancelLogout != null) {
            btnCancelLogout.setOnClickListener(v -> bottomSheetDialog.dismiss());
        }

        bottomSheetDialog.show();
    }

    private void bindProfileData() {
        SessionManager sessionManager = new SessionManager(this);
        UserDto cached = sessionManager.getUser();
        if (cached != null) {
            applyUserToViews(cached);
        }

        if (!sessionManager.hasToken()) {
            return;
        }

        String token = sessionManager.getToken();
        ApiClient.getApiService(this).getUser().enqueue(new Callback<ApiResponse<UserData>>() {
            @Override
            public void onResponse(
                    @NonNull Call<ApiResponse<UserData>> call,
                    @NonNull Response<ApiResponse<UserData>> response
            ) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                ApiResponse<UserData> body = response.body();
                if (response.isSuccessful() && body != null && body.isSuccess()
                        && body.getData() != null && body.getData().getUser() != null) {
                    UserDto liveUser = body.getData().getUser();
                    if (token != null) {
                        sessionManager.saveSession(token, liveUser);
                    }
                    applyUserToViews(liveUser);
                } else if (response.code() == 401) {
                    completeLocalLogout(sessionManager);
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<UserData>> call, @NonNull Throwable t) {
                // Pertahankan data cache lokal saat offline
            }
        });
    }

    private void applyUserToViews(UserDto user) {
        if (tvProfileName != null && user.getName() != null && !user.getName().trim().isEmpty()) {
            tvProfileName.setText(user.getName());
        }
        if (tvProfileIdentity != null) {
            String jabatan = user.getJabatan() != null && !user.getJabatan().trim().isEmpty()
                    ? user.getJabatan().substring(0, 1).toUpperCase() + user.getJabatan().substring(1)
                    : "Pelapor";
            tvProfileIdentity.setText(jabatan + " • Politeknik Negeri Lampung");
        }
        if (tvNpmNip != null) {
            tvNpmNip.setText(user.getUsername() != null && !user.getUsername().isEmpty() ? user.getUsername() : "-");
        }
        if (tvEmail != null) {
            tvEmail.setText(user.getEmail() != null && !user.getEmail().isEmpty() ? user.getEmail() : "-");
        }
        if (tvPhone != null) {
            tvPhone.setText(ApiUtils.formatDisplayPhone(user.getNoHp()));
        }
    }

    private void handleLogout() {
        SessionManager sessionManager = new SessionManager(this);
        if (!sessionManager.hasToken()) {
            completeLocalLogout(sessionManager);
            return;
        }

        ApiClient.getApiService(this).mobileLogout().enqueue(new Callback<ApiResponse<Object>>() {
            @Override
            public void onResponse(
                    @NonNull Call<ApiResponse<Object>> call,
                    @NonNull Response<ApiResponse<Object>> response
            ) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                completeLocalLogout(sessionManager);
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<Object>> call, @NonNull Throwable t) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                completeLocalLogout(sessionManager);
            }
        });
    }

    private void completeLocalLogout(SessionManager sessionManager) {
        sessionManager.clearSession();
        Toast.makeText(this, "Berhasil Keluar", Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
