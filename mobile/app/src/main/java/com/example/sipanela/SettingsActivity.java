package com.example.sipanela;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.switchmaterial.SwitchMaterial;

public class SettingsActivity extends AppCompatActivity {

    private ImageView btnBack;
    private SwitchMaterial switchNotification;
    private LinearLayout btnAboutApp;
    private SharedPreferences preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_settings);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        preferences = getSharedPreferences("app_settings", MODE_PRIVATE);

        initViews();
        setupListeners();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        switchNotification = findViewById(R.id.switchNotification);
        btnAboutApp = findViewById(R.id.btnAboutApp);

        if (switchNotification != null) {
            boolean isNotificationEnabled = preferences.getBoolean("notification_enabled", true);
            switchNotification.setChecked(isNotificationEnabled);
        }
    }

    private void setupListeners() {
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        if (btnAboutApp != null) {
            btnAboutApp.setOnClickListener(v -> {
                Intent intent = new Intent(SettingsActivity.this, AboutActivity.class);
                startActivity(intent);
            });
        }

        if (switchNotification != null) {
            switchNotification.setOnCheckedChangeListener((buttonView, isChecked) -> {
                preferences.edit().putBoolean("notification_enabled", isChecked).apply();
                if (isChecked) {
                    Toast.makeText(this, "Notifikasi Diaktifkan", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Notifikasi Dinonaktifkan", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }
}
