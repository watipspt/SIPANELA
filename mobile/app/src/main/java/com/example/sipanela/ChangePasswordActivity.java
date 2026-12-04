package com.example.sipanela;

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

public class ChangePasswordActivity extends AppCompatActivity {

    private ImageView btnBack;
    private EditText etOldPassword, etNewPassword, etConfirmPassword;
    private ImageView ivToggleOldPassword, ivToggleNewPassword, ivToggleConfirmPassword;
    private View barStrength1, barStrength2, barStrength3;
    private TextView tvStrengthLabel;
    private Button btnSimpan;

    private boolean isOldPasswordVisible = false;
    private boolean isNewPasswordVisible = false;
    private boolean isConfirmPasswordVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_change_password);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();
        setupListeners();
        updatePasswordStrength("");
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        etOldPassword = findViewById(R.id.etOldPassword);
        etNewPassword = findViewById(R.id.etNewPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);

        ivToggleOldPassword = findViewById(R.id.ivToggleOldPassword);
        ivToggleNewPassword = findViewById(R.id.ivToggleNewPassword);
        ivToggleConfirmPassword = findViewById(R.id.ivToggleConfirmPassword);

        barStrength1 = findViewById(R.id.barStrength1);
        barStrength2 = findViewById(R.id.barStrength2);
        barStrength3 = findViewById(R.id.barStrength3);
        tvStrengthLabel = findViewById(R.id.tvStrengthLabel);

        btnSimpan = findViewById(R.id.btnSimpan);
    }

    private void setupListeners() {
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        if (ivToggleOldPassword != null) {
            ivToggleOldPassword.setOnClickListener(v -> toggleOldPasswordVisibility());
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

    private void toggleOldPasswordVisibility() {
        if (etOldPassword == null || ivToggleOldPassword == null) return;

        if (isOldPasswordVisible) {
            etOldPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            ivToggleOldPassword.setImageResource(R.drawable.ic_eye_off);
        } else {
            etOldPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
            ivToggleOldPassword.setImageResource(R.drawable.ic_eye);
        }
        etOldPassword.setTypeface(etOldPassword.getTypeface());
        etOldPassword.setSelection(etOldPassword.getText().length());
        isOldPasswordVisible = !isOldPasswordVisible;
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

        String styledLabel = "Kekuatan: <font color='" + colorHex + "'><b>" + strengthText + "</b></font>";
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
        String oldPassword = etOldPassword != null ? etOldPassword.getText().toString().trim() : "";
        String newPassword = etNewPassword != null ? etNewPassword.getText().toString().trim() : "";
        String confirmPassword = etConfirmPassword != null ? etConfirmPassword.getText().toString().trim() : "";

        if (oldPassword.isEmpty()) {
            Toast.makeText(this, "Silakan masukkan password lama Anda", Toast.LENGTH_SHORT).show();
            return;
        }

        if (newPassword.isEmpty()) {
            Toast.makeText(this, "Silakan masukkan password baru Anda", Toast.LENGTH_SHORT).show();
            return;
        }

        if (newPassword.length() < 8) {
            Toast.makeText(this, "Password baru minimal 8 karakter", Toast.LENGTH_SHORT).show();
            return;
        }

        if (confirmPassword.isEmpty()) {
            Toast.makeText(this, "Silakan ulangi password baru Anda", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            Toast.makeText(this, "Konfirmasi password baru tidak cocok", Toast.LENGTH_SHORT).show();
            return;
        }

        if (btnSimpan != null) {
            btnSimpan.setEnabled(false);
        }

        PasswordModels.ChangePasswordRequest request = new PasswordModels.ChangePasswordRequest(
                oldPassword, newPassword, confirmPassword
        );
        ApiClient.getApiService(this).changePassword(request).enqueue(new Callback<ApiResponse<Object>>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<Object>> call, @NonNull Response<ApiResponse<Object>> response) {
                if (isFinishing() || isDestroyed()) return;
                if (btnSimpan != null) btnSimpan.setEnabled(true);

                ApiResponse<Object> body = response.body();
                if (response.isSuccessful() && body != null && body.isSuccess()) {
                    String msg = body.getMessage() != null ? body.getMessage() : "Password berhasil diperbarui!";
                    Toast.makeText(ChangePasswordActivity.this, msg, Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(ChangePasswordActivity.this, ApiErrorParser.parseHttpError(response), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<Object>> call, @NonNull Throwable t) {
                if (isFinishing() || isDestroyed()) return;
                if (btnSimpan != null) btnSimpan.setEnabled(true);
                Toast.makeText(ChangePasswordActivity.this, ApiErrorParser.parseNetworkFailure(t), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
