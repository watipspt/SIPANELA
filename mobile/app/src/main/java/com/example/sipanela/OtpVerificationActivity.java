package com.example.sipanela;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.Editable;
import android.text.Html;
import android.text.TextWatcher;
import android.view.KeyEvent;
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

import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OtpVerificationActivity extends AppCompatActivity {

    private ImageView btnBack;
    private TextView tvResendCode;
    private Button btnVerifikasi;

    private EditText etOtp1, etOtp2, etOtp3, etOtp4, etOtp5, etOtp6;
    private EditText[] otpInputs;

    private CountDownTimer countDownTimer;
    private boolean isTimerRunning = false;
    private String registeredEmail = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_otp_verification);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        if (getIntent() != null && getIntent().hasExtra("EMAIL_EXTRA")) {
            String extra = getIntent().getStringExtra("EMAIL_EXTRA");
            registeredEmail = extra != null ? extra.trim() : "";
        }

        initViews();
        setupOtpInputs();
        setupListeners();
        startResendTimer();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        tvResendCode = findViewById(R.id.tvResendCode);
        btnVerifikasi = findViewById(R.id.btnVerifikasi);

        etOtp1 = findViewById(R.id.etOtp1);
        etOtp2 = findViewById(R.id.etOtp2);
        etOtp3 = findViewById(R.id.etOtp3);
        etOtp4 = findViewById(R.id.etOtp4);
        etOtp5 = findViewById(R.id.etOtp5);
        etOtp6 = findViewById(R.id.etOtp6);

        otpInputs = new EditText[]{etOtp1, etOtp2, etOtp3, etOtp4, etOtp5, etOtp6};
    }

    private boolean isUpdatingOtp = false;

    private void setupOtpInputs() {
        for (int i = 0; i < otpInputs.length; i++) {
            final int index = i;

            otpInputs[i].setOnFocusChangeListener((v, hasFocus) -> {
                if (hasFocus) {
                    otpInputs[index].selectAll();
                }
            });

            otpInputs[i].addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {}

                @Override
                public void afterTextChanged(Editable s) {
                    if (isUpdatingOtp) return;

                    String text = s.toString();
                    if (text.length() > 1) {
                        isUpdatingOtp = true;
                        char[] chars = text.toCharArray();
                        for (int j = 0; j < chars.length && (index + j) < otpInputs.length; j++) {
                            otpInputs[index + j].setText(String.valueOf(chars[j]));
                        }
                        int nextFocus = Math.min(index + chars.length, otpInputs.length - 1);
                        otpInputs[nextFocus].requestFocus();
                        otpInputs[nextFocus].setSelection(otpInputs[nextFocus].getText().length());
                        isUpdatingOtp = false;
                    } else if (text.length() == 1 && index < otpInputs.length - 1) {
                        otpInputs[index + 1].requestFocus();
                    }
                }
            });

            otpInputs[i].setOnKeyListener((v, keyCode, event) -> {
                if (keyCode == KeyEvent.KEYCODE_DEL && event.getAction() == KeyEvent.ACTION_DOWN) {
                    if (otpInputs[index].getText().toString().isEmpty() && index > 0) {
                        otpInputs[index - 1].requestFocus();
                        otpInputs[index - 1].setText("");
                        return true;
                    }
                }
                return false;
            });
        }
    }

    private void setupListeners() {
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        if (btnVerifikasi != null) {
            btnVerifikasi.setOnClickListener(v -> handleVerification());
        }

        if (tvResendCode != null) {
            tvResendCode.setOnClickListener(v -> {
                if (!isTimerRunning && !registeredEmail.isEmpty()) {
                    resendOtpCode();
                }
            });
        }
    }

    private void resendOtpCode() {
        ApiClient.getApiService(this)
                .forgotPassword(new PasswordModels.ForgotPasswordRequest(registeredEmail))
                .enqueue(new Callback<ApiResponse<Object>>() {
                    @Override
                    public void onResponse(@NonNull Call<ApiResponse<Object>> call, @NonNull Response<ApiResponse<Object>> response) {
                        if (isFinishing() || isDestroyed()) return;
                        ApiResponse<Object> body = response.body();
                        if (response.isSuccessful() && body != null && body.isSuccess()) {
                            Toast.makeText(OtpVerificationActivity.this, "Kode OTP baru telah dikirim ke email Anda", Toast.LENGTH_SHORT).show();
                            startResendTimer();
                        } else {
                            Toast.makeText(OtpVerificationActivity.this, ApiErrorParser.parseHttpError(response), Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<ApiResponse<Object>> call, @NonNull Throwable t) {
                        if (isFinishing() || isDestroyed()) return;
                        Toast.makeText(OtpVerificationActivity.this, ApiErrorParser.parseNetworkFailure(t), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void startResendTimer() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }

        isTimerRunning = true;
        if (tvResendCode != null) {
            tvResendCode.setClickable(false);
        }

        countDownTimer = new CountDownTimer(60000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                long seconds = millisUntilFinished / 1000;
                long minutes = seconds / 60;
                long remainingSeconds = seconds % 60;

                String timeFormatted = String.format(Locale.getDefault(), "%02d:%02d", minutes, remainingSeconds);
                String resendText = "Kirim ulang kode dalam <b>" + timeFormatted + "</b>";

                if (tvResendCode != null) {
                    tvResendCode.setText(Html.fromHtml(resendText, Html.FROM_HTML_MODE_LEGACY));
                }
            }

            @Override
            public void onFinish() {
                isTimerRunning = false;
                if (tvResendCode != null) {
                    tvResendCode.setText(Html.fromHtml("<u>Kirim ulang kode</u>", Html.FROM_HTML_MODE_LEGACY));
                    tvResendCode.setClickable(true);
                }
            }
        }.start();
    }

    private void handleVerification() {
        StringBuilder otpBuilder = new StringBuilder();
        for (EditText editText : otpInputs) {
            if (editText != null) {
                otpBuilder.append(editText.getText().toString().trim());
            }
        }

        String otpCode = otpBuilder.toString();
        if (otpCode.length() < 6) {
            Toast.makeText(this, "Silakan masukkan 6 digit kode OTP", Toast.LENGTH_SHORT).show();
            return;
        }

        if (registeredEmail.isEmpty()) {
            Toast.makeText(this, "Email tidak ditemukan. Ulangi proses lupa password.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (btnVerifikasi != null) {
            btnVerifikasi.setEnabled(false);
        }

        ApiClient.getApiService(this)
                .verifyPasswordResetOtp(new PasswordModels.VerifyOtpRequest(registeredEmail, otpCode))
                .enqueue(new Callback<ApiResponse<PasswordModels.VerifyOtpData>>() {
                    @Override
                    public void onResponse(
                            @NonNull Call<ApiResponse<PasswordModels.VerifyOtpData>> call,
                            @NonNull Response<ApiResponse<PasswordModels.VerifyOtpData>> response
                    ) {
                        if (isFinishing() || isDestroyed()) return;
                        if (btnVerifikasi != null) btnVerifikasi.setEnabled(true);

                        ApiResponse<PasswordModels.VerifyOtpData> body = response.body();
                        if (response.isSuccessful() && body != null && body.isSuccess()
                                && body.getData() != null && body.getData().getResetToken() != null) {
                            Toast.makeText(OtpVerificationActivity.this, "Verifikasi OTP Berhasil!", Toast.LENGTH_SHORT).show();

                            android.content.Intent intent = new android.content.Intent(OtpVerificationActivity.this, ResetPasswordActivity.class);
                            intent.putExtra(ResetPasswordActivity.EXTRA_RESET_TOKEN, body.getData().getResetToken());
                            startActivity(intent);
                            finish();
                        } else {
                            Toast.makeText(OtpVerificationActivity.this, ApiErrorParser.parseHttpError(response), Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<ApiResponse<PasswordModels.VerifyOtpData>> call, @NonNull Throwable t) {
                        if (isFinishing() || isDestroyed()) return;
                        if (btnVerifikasi != null) btnVerifikasi.setEnabled(true);
                        Toast.makeText(OtpVerificationActivity.this, ApiErrorParser.parseNetworkFailure(t), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }
}
