package com.example.sipanela;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.Html;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.sipanela.network.ApiClient;
import com.example.sipanela.network.ApiErrorParser;
import com.example.sipanela.network.model.ApiResponse;
import com.example.sipanela.network.model.PasswordModels;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ResetPasswordActivity extends AppCompatActivity {

    public static final String EXTRA_RESET_TOKEN = "extra_reset_token";
    private String resetToken = "";

    private ImageView btnBack;
    private EditText etNewPassword;
    private ImageView ivToggleNewPassword;
    private View barStrength1, barStrength2, barStrength3;
    private TextView tvStrengthLabel;
    private EditText etConfirmPassword;
    private ImageView ivToggleConfirmPassword;
    private Button btnSimpan;

    private boolean isNewPasswordVisible = false;
    private boolean isConfirmPasswordVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_reset_password);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        if (getIntent() != null && getIntent().hasExtra(EXTRA_RESET_TOKEN)) {
            String extra = getIntent().getStringExtra(EXTRA_RESET_TOKEN);
            resetToken = extra != null ? extra.trim() : "";
        }

        initViews();
        setupListeners();
        updatePasswordStrength("");
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        etNewPassword = findViewById(R.id.etNewPassword);
        ivToggleNewPassword = findViewById(R.id.ivToggleNewPassword);
        barStrength1 = findViewById(R.id.barStrength1);
        barStrength2 = findViewById(R.id.barStrength2);
        barStrength3 = findViewById(R.id.barStrength3);
        tvStrengthLabel = findViewById(R.id.tvStrengthLabel);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        ivToggleConfirmPassword = findViewById(R.id.ivToggleConfirmPassword);
        btnSimpan = findViewById(R.id.btnSimpan);
    }

    private void setupListeners() {
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        if (ivToggleNewPassword != null) {
            ivToggleNewPassword.setOnClickListener(v -> toggleNewPasswordVisibility());
        }

        if (ivToggleConfirmPassword != null) {
            ivToggleConfirmPassword.setOnClickListener(v -> toggleConfirmPasswordVisibility());
        }

        if (etNewPassword != null) {
            etNewPassword.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    updatePasswordStrength(s.toString());
                }

                @Override
                public void afterTextChanged(Editable s) {}
            });
        }

        if (btnSimpan != null) {
            btnSimpan.setOnClickListener(v -> handleSavePassword());
        }
    }

    private void toggleNewPasswordVisibility() {
        if (etNewPassword == null || ivToggleNewPassword == null) return;

        if (isNewPasswordVisible) {
            etNewPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            ivToggleNewPassword.setImageResource(R.drawable.ic_eye_off);
        } else {
            etNewPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
            ivToggleNewPassword.setImageResource(R.drawable.ic_eye);
        }
        etNewPassword.setTypeface(etNewPassword.getTypeface());
        etNewPassword.setSelection(etNewPassword.getText().length());
        isNewPasswordVisible = !isNewPasswordVisible;
    }

    private void toggleConfirmPasswordVisibility() {
        if (etConfirmPassword == null || ivToggleConfirmPassword == null) return;

        if (isConfirmPasswordVisible) {
            etConfirmPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            ivToggleConfirmPassword.setImageResource(R.drawable.ic_eye_off);
        } else {
            etConfirmPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
            ivToggleConfirmPassword.setImageResource(R.drawable.ic_eye);
        }
        etConfirmPassword.setTypeface(etConfirmPassword.getTypeface());
        etConfirmPassword.setSelection(etConfirmPassword.getText().length());
        isConfirmPasswordVisible = !isConfirmPasswordVisible;
    }

    private void updatePasswordStrength(String password) {
        if (barStrength1 == null || barStrength2 == null || barStrength3 == null || tvStrengthLabel == null) return;

        int activeBars;
        String strengthText;
        String colorHex;

        if (password.isEmpty()) {
            activeBars = 0;
            strengthText = "Belum diisi";
            colorHex = "#7A8B9B";
        } else if (password.length() >= 8 && password.matches(".*[A-Za-z].*") && password.matches(".*[0-9].*")) {
            activeBars = 3;
            strengthText = "Kuat";
            colorHex = "#10B981";
        } else if (password.length() >= 8 || (password.matches(".*[A-Za-z].*") && password.matches(".*[0-9].*"))) {
            activeBars = 2;
            strengthText = "Sedang";
            colorHex = "#F59E0B";
        } else {
            activeBars = 1;
            strengthText = "Lemah";
            colorHex = "#EF4444";
        }

        setBarState(barStrength1, activeBars >= 1, colorHex);
        setBarState(barStrength2, activeBars >= 2, colorHex);
        setBarState(barStrength3, activeBars >= 3, colorHex);

        String styledLabel = "Kekuatan Kata Sandi: <font color='" + colorHex + "'><b>" + strengthText + "</b></font>";
        tvStrengthLabel.setText(Html.fromHtml(styledLabel, Html.FROM_HTML_MODE_LEGACY));
    }

    private void setBarState(View bar, boolean active, String colorHex) {
        if (active) {
            bar.setBackgroundResource(R.drawable.bg_strength_bar_active);
            if (bar.getBackground() != null) {
                bar.getBackground().setTint(android.graphics.Color.parseColor(colorHex));
            }
        } else {
            bar.setBackgroundResource(R.drawable.bg_strength_bar_inactive);
        }
    }

    private void handleSavePassword() {
        String newPassword = etNewPassword != null ? etNewPassword.getText().toString().trim() : "";
        String confirmPassword = etConfirmPassword != null ? etConfirmPassword.getText().toString().trim() : "";

        if (newPassword.isEmpty()) {
            Toast.makeText(this, "Silakan masukkan password baru Anda", Toast.LENGTH_SHORT).show();
            return;
        }

        if (newPassword.length() < 8) {
            Toast.makeText(this, "Password harus memiliki minimal 8 karakter", Toast.LENGTH_SHORT).show();
            return;
        }

        if (confirmPassword.isEmpty()) {
            Toast.makeText(this, "Silakan konfirmasi password baru Anda", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            Toast.makeText(this, "Konfirmasi password tidak cocok", Toast.LENGTH_SHORT).show();
            return;
        }

        if (resetToken.isEmpty()) {
            Toast.makeText(this, "Token reset password tidak tersedia. Ulangi verifikasi OTP.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (btnSimpan != null) {
            btnSimpan.setEnabled(false);
        }

        PasswordModels.ResetPasswordRequest request = new PasswordModels.ResetPasswordRequest(
                resetToken, newPassword, confirmPassword
        );
        ApiClient.getApiService(this).resetPassword(request).enqueue(new Callback<ApiResponse<Object>>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<Object>> call, @NonNull Response<ApiResponse<Object>> response) {
                if (isFinishing() || isDestroyed()) return;
                if (btnSimpan != null) btnSimpan.setEnabled(true);

                ApiResponse<Object> body = response.body();
                if (response.isSuccessful() && body != null && body.isSuccess()) {
                    String msg = body.getMessage() != null ? body.getMessage() : "Password berhasil diperbarui!";
                    Toast.makeText(ResetPasswordActivity.this, msg, Toast.LENGTH_SHORT).show();

                    Intent intent = new Intent(ResetPasswordActivity.this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(ResetPasswordActivity.this, ApiErrorParser.parseHttpError(response), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<Object>> call, @NonNull Throwable t) {
                if (isFinishing() || isDestroyed()) return;
                if (btnSimpan != null) btnSimpan.setEnabled(true);
                Toast.makeText(ResetPasswordActivity.this, ApiErrorParser.parseNetworkFailure(t), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
