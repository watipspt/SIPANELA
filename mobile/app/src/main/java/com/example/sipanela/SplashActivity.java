package com.example.sipanela;

import android.content.Intent;
import android.os.Bundle;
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
import com.example.sipanela.network.SessionManager;
import com.example.sipanela.network.model.ApiResponse;
import com.example.sipanela.network.model.UserData;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SplashActivity extends AppCompatActivity {

    private boolean isNavigated = false;
    private boolean isAnimationFinished = false;
    private Class<?> targetActivity = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_splash);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageView ivSplashLogo = findViewById(R.id.ivSplashLogo);
        WaveView waveView = findViewById(R.id.waveView);

        // Step 1: Logo is visible on white background initially
        // Step 2: As blue wave sweeps up from bottom-right (delay 600ms), fade out logo so it disappears!
        if (ivSplashLogo != null) {
            ivSplashLogo.animate()
                    .alpha(0f)
                    .scaleX(0.85f)
                    .scaleY(0.85f)
                    .setStartDelay(600)
                    .setDuration(900)
                    .start();
        }

        startSessionValidation();

        if (waveView != null) {
            // Blue wave sweeps from bottom-right to top-left over 1800ms
            // Once screen is 100% blue (and logo disappeared), navigate after session validation completes
            waveView.startFillAnimation(600, 1800, this::onSplashAnimationFinished);
        } else {
            onSplashAnimationFinished();
        }
    }

    private void startSessionValidation() {
        SessionManager sessionManager = new SessionManager(this);
        if (!sessionManager.hasToken()) {
            setTargetAndNavigate(MainActivity.class);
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
                if (response.isSuccessful()
                        && body != null
                        && body.isSuccess()
                        && body.getData() != null
                        && body.getData().getUser() != null) {
                    if (token != null) {
                        sessionManager.saveSession(token, body.getData().getUser());
                    }
                    setTargetAndNavigate(DashboardActivity.class);
                } else if (response.code() == 401) {
                    sessionManager.clearSession();
                    setTargetAndNavigate(MainActivity.class);
                } else {
                    Toast.makeText(
                            SplashActivity.this,
                            ApiErrorParser.parseHttpError(response),
                            Toast.LENGTH_SHORT
                    ).show();
                    setTargetAndNavigate(MainActivity.class);
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<UserData>> call, @NonNull Throwable t) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                Toast.makeText(
                        SplashActivity.this,
                        ApiErrorParser.parseNetworkFailure(t),
                        Toast.LENGTH_SHORT
                ).show();
                setTargetAndNavigate(MainActivity.class);
            }
        });
    }

    private synchronized void onSplashAnimationFinished() {
        isAnimationFinished = true;
        tryNavigate();
    }

    private synchronized void setTargetAndNavigate(Class<?> destination) {
        targetActivity = destination;
        tryNavigate();
    }

    private synchronized void tryNavigate() {
        if (isNavigated || !isAnimationFinished || targetActivity == null || isFinishing() || isDestroyed()) {
            return;
        }
        isNavigated = true;

        Intent intent = new Intent(SplashActivity.this, targetActivity);
        startActivity(intent);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }
}
