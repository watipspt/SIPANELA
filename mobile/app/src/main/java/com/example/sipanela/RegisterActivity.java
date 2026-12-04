package com.example.sipanela;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.sipanela.network.ApiClient;
import com.example.sipanela.network.ApiErrorParser;
import com.example.sipanela.network.model.ApiResponse;
import com.example.sipanela.network.model.RegisterRequest;
import com.example.sipanela.network.model.UserData;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterActivity extends AppCompatActivity {

    private EditText etNamaLengkap, etNpmNip, etEmail, etPhone, etPassword, etConfirmPassword;
    private ImageView ivTogglePassword, ivToggleConfirmPassword;
    private Button btnSubmitDaftar;
    private TextView tvLogin;

    private boolean isPasswordVisible = false;
    private boolean isConfirmPasswordVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();
        setupPasswordToggle();
        setupLoginTextLink();

        if (btnSubmitDaftar != null) {
            btnSubmitDaftar.setOnClickListener(v -> handleRegistration());
        }
    }

    private void initViews() {
        etNamaLengkap = findViewById(R.id.etNamaLengkap);
        etNpmNip = findViewById(R.id.etNpmNip);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        ivTogglePassword = findViewById(R.id.ivTogglePassword);
        ivToggleConfirmPassword = findViewById(R.id.ivToggleConfirmPassword);
        btnSubmitDaftar = findViewById(R.id.btnSubmitDaftar);
        tvLogin = findViewById(R.id.tvLogin);
    }

    private void setupPasswordToggle() {
        if (ivTogglePassword != null && etPassword != null) {
            ivTogglePassword.setOnClickListener(v -> {
                isPasswordVisible = !isPasswordVisible;
                if (isPasswordVisible) {
                    etPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                    ivTogglePassword.setImageResource(R.drawable.ic_eye);
                } else {
                    etPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                    ivTogglePassword.setImageResource(R.drawable.ic_eye_off);
                }
                etPassword.setSelection(etPassword.getText().length());
            });
        }

        if (ivToggleConfirmPassword != null && etConfirmPassword != null) {
            ivToggleConfirmPassword.setOnClickListener(v -> {
                isConfirmPasswordVisible = !isConfirmPasswordVisible;
                if (isConfirmPasswordVisible) {
                    etConfirmPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                    ivToggleConfirmPassword.setImageResource(R.drawable.ic_eye);
                } else {
                    etConfirmPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                    ivToggleConfirmPassword.setImageResource(R.drawable.ic_eye_off);
                }
                etConfirmPassword.setSelection(etConfirmPassword.getText().length());
            });
        }
    }

    private void setupLoginTextLink() {
        if (tvLogin == null) return;

        String fullText = getString(R.string.already_have_account) + getString(R.string.login_link);
        SpannableString spannableString = new SpannableString(fullText);

        int loginStart = fullText.indexOf(getString(R.string.login_link));
        int loginEnd = loginStart + getString(R.string.login_link).length();

        if (loginStart >= 0) {
            int blueColor = ContextCompat.getColor(this, R.color.indicator_active);
            spannableString.setSpan(new ForegroundColorSpan(blueColor), loginStart, loginEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            spannableString.setSpan(new StyleSpan(android.graphics.Typeface.BOLD), loginStart, loginEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

            ClickableSpan clickableSpan = new ClickableSpan() {
                @Override
                public void onClick(@NonNull View widget) {
                    Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
                    startActivity(intent);
                    finish();
                }

                @Override
                public void updateDrawState(@NonNull TextPaint ds) {
                    super.updateDrawState(ds);
                    ds.setUnderlineText(false);
                    ds.setColor(blueColor);
                }
            };
            spannableString.setSpan(clickableSpan, loginStart, loginEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }

        tvLogin.setText(spannableString);
        tvLogin.setMovementMethod(LinkMovementMethod.getInstance());
    }

    private void handleRegistration() {
        String nama = etNamaLengkap != null ? etNamaLengkap.getText().toString().trim() : "";
        String npmNip = etNpmNip != null ? etNpmNip.getText().toString().trim() : "";
        String email = etEmail != null ? etEmail.getText().toString().trim() : "";
        String phone = etPhone != null ? etPhone.getText().toString().trim() : "";
        String password = etPassword != null ? etPassword.getText().toString().trim() : "";
        String confirmPassword = etConfirmPassword != null ? etConfirmPassword.getText().toString().trim() : "";

        if (nama.isEmpty()) {
            Toast.makeText(this, "Silakan masukkan nama lengkap Anda", Toast.LENGTH_SHORT).show();
            return;
        }

        if (npmNip.isEmpty()) {
            Toast.makeText(this, "Silakan masukkan NPM / NIP / NIK Anda", Toast.LENGTH_SHORT).show();
            return;
        }

        if (email.isEmpty()) {
            Toast.makeText(this, "Silakan masukkan email Anda", Toast.LENGTH_SHORT).show();
            return;
        }

        if (phone.isEmpty()) {
            Toast.makeText(this, "Silakan masukkan nomor telepon Anda", Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.isEmpty()) {
            Toast.makeText(this, "Silakan masukkan kata sandi", Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.length() < 8) {
            Toast.makeText(this, "Kata sandi minimal 8 karakter", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!password.equals(confirmPassword)) {
            Toast.makeText(this, "Konfirmasi kata sandi tidak cocok", Toast.LENGTH_SHORT).show();
            return;
        }

        String normalizedPhone = normalizePhoneNumber(phone);
        if (normalizedPhone.length() < 9 || normalizedPhone.length() > 13) {
            Toast.makeText(this, "Nomor telepon harus terdiri dari 9 hingga 13 digit angka", Toast.LENGTH_SHORT).show();
            return;
        }

        if (btnSubmitDaftar != null) {
            btnSubmitDaftar.setEnabled(false);
        }

        RegisterRequest request = new RegisterRequest(nama, npmNip, email, normalizedPhone, password);
        ApiClient.getApiService(this).register(request).enqueue(new Callback<ApiResponse<UserData>>() {
            @Override
            public void onResponse(
                    @NonNull Call<ApiResponse<UserData>> call,
                    @NonNull Response<ApiResponse<UserData>> response
            ) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                if (btnSubmitDaftar != null) {
                    btnSubmitDaftar.setEnabled(true);
                }

                ApiResponse<UserData> body = response.body();
                if (response.isSuccessful() && body != null && body.isSuccess()) {
                    String successMessage = body.getMessage() != null && !body.getMessage().trim().isEmpty()
                            ? body.getMessage()
                            : "Akun Berhasil Dibuat! Silakan Masuk.";
                    Toast.makeText(RegisterActivity.this, successMessage, Toast.LENGTH_SHORT).show();

                    Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
                    startActivity(intent);
                    finish();
                } else {
                    String errorMessage = response.isSuccessful()
                            ? "Respons server tidak valid. Silakan coba lagi."
                            : ApiErrorParser.parseHttpError(response);
                    Toast.makeText(RegisterActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<UserData>> call, @NonNull Throwable t) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                if (btnSubmitDaftar != null) {
                    btnSubmitDaftar.setEnabled(true);
                }
                Toast.makeText(RegisterActivity.this, ApiErrorParser.parseNetworkFailure(t), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String normalizePhoneNumber(String rawPhone) {
        String digits = rawPhone.replaceAll("[^0-9]", "");
        if (digits.startsWith("62")) {
            digits = "0" + digits.substring(2);
        } else if (digits.startsWith("8")) {
            digits = "0" + digits;
        }
        return digits;
    }
}
