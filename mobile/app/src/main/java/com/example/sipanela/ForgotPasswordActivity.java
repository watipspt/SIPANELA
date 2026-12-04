package com.example.sipanela;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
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

public class ForgotPasswordActivity extends AppCompatActivity {

    private ImageView btnBack;
    private EditText etRegisteredEmail;
    private Button btnKirimKode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_forgot_password);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        if (btnKirimKode != null) {
            btnKirimKode.setOnClickListener(v -> handleSendCode());
        }
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        etRegisteredEmail = findViewById(R.id.etRegisteredEmail);
        btnKirimKode = findViewById(R.id.btnKirimKode);
    }

    private void handleSendCode() {
        String email = etRegisteredEmail != null ? etRegisteredEmail.getText().toString().trim() : "";

        if (email.isEmpty()) {
            Toast.makeText(this, "Silakan masukkan email terdaftar Anda", Toast.LENGTH_SHORT).show();
            return;
        }

        if (btnKirimKode != null) {
            btnKirimKode.setEnabled(false);
        }

        ApiClient.getApiService(this)
                .forgotPassword(new PasswordModels.ForgotPasswordRequest(email))
                .enqueue(new Callback<ApiResponse<Object>>() {
                    @Override
                    public void onResponse(@NonNull Call<ApiResponse<Object>> call, @NonNull Response<ApiResponse<Object>> response) {
                        if (isFinishing() || isDestroyed()) return;
                        if (btnKirimKode != null) btnKirimKode.setEnabled(true);

                        ApiResponse<Object> body = response.body();
                        if (response.isSuccessful() && body != null && body.isSuccess()) {
                            String msg = body.getMessage() != null ? body.getMessage() : "Kode OTP telah dikirim ke " + email;
                            Toast.makeText(ForgotPasswordActivity.this, msg, Toast.LENGTH_SHORT).show();

                            android.content.Intent intent = new android.content.Intent(ForgotPasswordActivity.this, OtpVerificationActivity.class);
                            intent.putExtra("EMAIL_EXTRA", email);
                            startActivity(intent);
                        } else {
                            Toast.makeText(ForgotPasswordActivity.this, ApiErrorParser.parseHttpError(response), Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<ApiResponse<Object>> call, @NonNull Throwable t) {
                        if (isFinishing() || isDestroyed()) return;
                        if (btnKirimKode != null) btnKirimKode.setEnabled(true);
                        Toast.makeText(ForgotPasswordActivity.this, ApiErrorParser.parseNetworkFailure(t), Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
