package com.example.sipanela;

import android.content.Intent;
import android.os.Build;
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
import com.example.sipanela.network.SessionManager;
import com.example.sipanela.network.model.ApiResponse;
import com.example.sipanela.network.model.LoginData;
import com.example.sipanela.network.model.LoginRequest;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private EditText etLoginNpmNip, etLoginPassword;
    private ImageView ivLoginTogglePassword;
    private TextView tvForgotPassword, tvRegisterLink;
    private Button btnSubmitMasuk;

    private boolean isPasswordVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();
        setupPasswordToggle();
        setupRegisterTextLink();

        if (btnSubmitMasuk != null) {
            btnSubmitMasuk.setOnClickListener(v -> handleLogin());
        }

        if (tvForgotPassword != null) {
            tvForgotPassword.setOnClickListener(v -> {
                Intent intent = new Intent(LoginActivity.this, ForgotPasswordActivity.class);
                startActivity(intent);
            });
        }
    }

    private void initViews() {
        etLoginNpmNip = findViewById(R.id.etLoginNpmNip);
        etLoginPassword = findViewById(R.id.etLoginPassword);
        ivLoginTogglePassword = findViewById(R.id.ivLoginTogglePassword);
        tvForgotPassword = findViewById(R.id.tvForgotPassword);
        tvRegisterLink = findViewById(R.id.tvRegisterLink);
        btnSubmitMasuk = findViewById(R.id.btnSubmitMasuk);
    }

    private void setupPasswordToggle() {
        if (ivLoginTogglePassword != null && etLoginPassword != null) {
            ivLoginTogglePassword.setOnClickListener(v -> {
                isPasswordVisible = !isPasswordVisible;
                if (isPasswordVisible) {
                    etLoginPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                    ivLoginTogglePassword.setImageResource(R.drawable.ic_eye);
                } else {
                    etLoginPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                    ivLoginTogglePassword.setImageResource(R.drawable.ic_eye_off);
                }
                etLoginPassword.setSelection(etLoginPassword.getText().length());
            });
        }
    }

    private void setupRegisterTextLink() {
        if (tvRegisterLink == null) return;

        String fullText = getString(R.string.dont_have_account) + getString(R.string.register_link);
        SpannableString spannableString = new SpannableString(fullText);

        int registerStart = fullText.indexOf(getString(R.string.register_link));
        int registerEnd = registerStart + getString(R.string.register_link).length();

        if (registerStart >= 0) {
            int blueColor = ContextCompat.getColor(this, R.color.indicator_active);
            spannableString.setSpan(new ForegroundColorSpan(blueColor), registerStart, registerEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            spannableString.setSpan(new StyleSpan(android.graphics.Typeface.BOLD), registerStart, registerEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

            ClickableSpan clickableSpan = new ClickableSpan() {
                @Override
                public void onClick(@NonNull View widget) {
                    Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
                    startActivity(intent);
                }

                @Override
                public void updateDrawState(@NonNull TextPaint ds) {
                    super.updateDrawState(ds);
                    ds.setUnderlineText(false);
                    ds.setColor(blueColor);
                }
            };
            spannableString.setSpan(clickableSpan, registerStart, registerEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }

        tvRegisterLink.setText(spannableString);
        tvRegisterLink.setMovementMethod(LinkMovementMethod.getInstance());
    }

    private void handleLogin() {
        String npmNip = etLoginNpmNip != null ? etLoginNpmNip.getText().toString().trim() : "";
        String password = etLoginPassword != null ? etLoginPassword.getText().toString().trim() : "";

        if (npmNip.isEmpty()) {
            Toast.makeText(this, "Silakan masukkan NPM atau NIP Anda", Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.isEmpty()) {
            Toast.makeText(this, "Silakan masukkan kata sandi", Toast.LENGTH_SHORT).show();
            return;
        }

        if (btnSubmitMasuk != null) {
            btnSubmitMasuk.setEnabled(false);
        }

        String deviceName = Build.MODEL != null && !Build.MODEL.trim().isEmpty()
                ? Build.MODEL.trim()
                : "mobile-android";
        LoginRequest request = new LoginRequest(npmNip, password, deviceName);

        ApiClient.getApiService(this).mobileLogin(request).enqueue(new Callback<ApiResponse<LoginData>>() {
            @Override
            public void onResponse(
                    @NonNull Call<ApiResponse<LoginData>> call,
                    @NonNull Response<ApiResponse<LoginData>> response
            ) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                if (btnSubmitMasuk != null) {
                    btnSubmitMasuk.setEnabled(true);
                }

                ApiResponse<LoginData> body = response.body();
                if (response.isSuccessful()
                        && body != null
                        && body.isSuccess()
                        && body.getData() != null
                        && body.getData().getToken() != null
                        && !body.getData().getToken().trim().isEmpty()) {
                    SessionManager sessionManager = new SessionManager(LoginActivity.this);
                    sessionManager.saveSession(body.getData().getToken(), body.getData().getUser());

                    Toast.makeText(LoginActivity.this, "Berhasil Masuk!", Toast.LENGTH_SHORT).show();

                    Intent intent = new Intent(LoginActivity.this, DashboardActivity.class);
                    startActivity(intent);
                    finish();
                } else {
                    String errorMessage = ApiErrorParser.parseHttpError(response);
                    Toast.makeText(LoginActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<LoginData>> call, @NonNull Throwable t) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                if (btnSubmitMasuk != null) {
                    btnSubmitMasuk.setEnabled(true);
                }
                Toast.makeText(LoginActivity.this, ApiErrorParser.parseNetworkFailure(t), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
