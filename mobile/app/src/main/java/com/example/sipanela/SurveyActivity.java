package com.example.sipanela;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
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
import com.example.sipanela.network.ApiErrorParser;
import com.example.sipanela.network.model.ApiResponse;
import com.example.sipanela.network.model.SurveyModels;
import com.google.android.material.button.MaterialButton;

import java.util.Arrays;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SurveyActivity extends AppCompatActivity {

    public static final String EXTRA_REPORT_ID = "extra_report_id";
    public static final String EXTRA_TICKET_ID = "extra_ticket_id";
    public static final String EXTRA_READ_ONLY = "extra_read_only";

    private int reportId = -1;
    private String ticketId = "-";
    private boolean isReadOnly = false;

    private ImageView btnBack;
    private TextView tvTicketId;
    private MaterialButton btnSubmitSurvey;

    private LinearLayout navBeranda, navStatus, navNotifikasi, navProfil;

    // Rating boxes
    private final TextView[] q1Boxes = new TextView[5];
    private final TextView[] q2Boxes = new TextView[5];
    private final TextView[] q3Boxes = new TextView[5];

    private final View[] q1Buttons = new View[5];
    private final View[] q2Buttons = new View[5];
    private final View[] q3Buttons = new View[5];

    private int q1Selected = 0;
    private int q2Selected = 0;
    private int q3Selected = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_survey);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        if (getIntent() != null) {
            reportId = getIntent().getIntExtra(EXTRA_REPORT_ID, -1);
            if (getIntent().hasExtra(EXTRA_TICKET_ID)) {
                ticketId = getIntent().getStringExtra(EXTRA_TICKET_ID);
            }
            isReadOnly = getIntent().getBooleanExtra(EXTRA_READ_ONLY, false);
        }

        initViews();
        setupDataAndListeners();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        tvTicketId = findViewById(R.id.tvTicketId);
        btnSubmitSurvey = findViewById(R.id.btnSubmitSurvey);

        if (tvTicketId != null && ticketId != null) {
            tvTicketId.setText("ID Laporan: " + ticketId);
        }

        navBeranda = findViewById(R.id.navBeranda);
        navStatus = findViewById(R.id.navStatus);
        navNotifikasi = findViewById(R.id.navNotifikasi);
        navProfil = findViewById(R.id.navProfil);

        // Q1 views
        q1Buttons[0] = findViewById(R.id.btnQ1_1);
        q1Buttons[1] = findViewById(R.id.btnQ1_2);
        q1Buttons[2] = findViewById(R.id.btnQ1_3);
        q1Buttons[3] = findViewById(R.id.btnQ1_4);
        q1Buttons[4] = findViewById(R.id.btnQ1_5);

        q1Boxes[0] = findViewById(R.id.tvBoxQ1_1);
        q1Boxes[1] = findViewById(R.id.tvBoxQ1_2);
        q1Boxes[2] = findViewById(R.id.tvBoxQ1_3);
        q1Boxes[3] = findViewById(R.id.tvBoxQ1_4);
        q1Boxes[4] = findViewById(R.id.tvBoxQ1_5);

        // Q2 views
        q2Buttons[0] = findViewById(R.id.btnQ2_1);
        q2Buttons[1] = findViewById(R.id.btnQ2_2);
        q2Buttons[2] = findViewById(R.id.btnQ2_3);
        q2Buttons[3] = findViewById(R.id.btnQ2_4);
        q2Buttons[4] = findViewById(R.id.btnQ2_5);

        q2Boxes[0] = findViewById(R.id.tvBoxQ2_1);
        q2Boxes[1] = findViewById(R.id.tvBoxQ2_2);
        q2Boxes[2] = findViewById(R.id.tvBoxQ2_3);
        q2Boxes[3] = findViewById(R.id.tvBoxQ2_4);
        q2Boxes[4] = findViewById(R.id.tvBoxQ2_5);

        // Q3 views
        q3Buttons[0] = findViewById(R.id.btnQ3_1);
        q3Buttons[1] = findViewById(R.id.btnQ3_2);
        q3Buttons[2] = findViewById(R.id.btnQ3_3);
        q3Buttons[3] = findViewById(R.id.btnQ3_4);
        q3Buttons[4] = findViewById(R.id.btnQ3_5);

        q3Boxes[0] = findViewById(R.id.tvBoxQ3_1);
        q3Boxes[1] = findViewById(R.id.tvBoxQ3_2);
        q3Boxes[2] = findViewById(R.id.tvBoxQ3_3);
        q3Boxes[3] = findViewById(R.id.tvBoxQ3_4);
        q3Boxes[4] = findViewById(R.id.tvBoxQ3_5);
    }

    private void setupDataAndListeners() {
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        if (isReadOnly) {
            applyReadOnlyState();
        } else {
            enableInteractiveMode();
        }

        if (reportId > 0) {
            loadSurveyDetailFromApi();
        }

        setupNavigation();
    }

    private void enableInteractiveMode() {
        for (int i = 0; i < 5; i++) {
            final int rating = i + 1;
            if (q1Buttons[i] != null) {
                q1Buttons[i].setOnClickListener(v -> selectRating(1, rating));
            }
            if (q2Buttons[i] != null) {
                q2Buttons[i].setOnClickListener(v -> selectRating(2, rating));
            }
            if (q3Buttons[i] != null) {
                q3Buttons[i].setOnClickListener(v -> selectRating(3, rating));
            }
        }

        if (btnSubmitSurvey != null) {
            btnSubmitSurvey.setOnClickListener(v -> submitSurvey());
        }
    }

    private void applyReadOnlyState() {
        isReadOnly = true;
        for (int i = 0; i < 5; i++) {
            if (q1Buttons[i] != null) q1Buttons[i].setOnClickListener(null);
            if (q2Buttons[i] != null) q2Buttons[i].setOnClickListener(null);
            if (q3Buttons[i] != null) q3Buttons[i].setOnClickListener(null);
        }
        if (btnSubmitSurvey != null) {
            btnSubmitSurvey.setText("Survei Terkirim");
            btnSubmitSurvey.setEnabled(false);
            btnSubmitSurvey.setAlpha(0.8f);
        }
    }

    private void loadSurveyDetailFromApi() {
        ApiClient.getApiService(this).getSurveyDetail(reportId).enqueue(new Callback<ApiResponse<SurveyModels.SurveyDetailData>>() {
            @Override
            public void onResponse(
                    @NonNull Call<ApiResponse<SurveyModels.SurveyDetailData>> call,
                    @NonNull Response<ApiResponse<SurveyModels.SurveyDetailData>> response
            ) {
                if (isFinishing() || isDestroyed()) return;
                ApiResponse<SurveyModels.SurveyDetailData> body = response.body();
                if (response.isSuccessful() && body != null && body.isSuccess() && body.getData() != null) {
                    SurveyModels.SurveyDetailData data = body.getData();
                    if (data.getReport() != null && data.getReport().getIdTiket() != null && tvTicketId != null) {
                        ticketId = data.getReport().getIdTiket();
                        tvTicketId.setText("ID Laporan: " + ticketId);
                    }
                    if (data.getSurvey() != null && data.getSurvey().getRatings() != null) {
                        List<Integer> ratings = data.getSurvey().getRatings();
                        if (ratings.size() >= 3) {
                            selectRating(1, ratings.get(0));
                            selectRating(2, ratings.get(1));
                            selectRating(3, ratings.get(2));
                        }
                        applyReadOnlyState();
                    } else if (!data.isCanSubmit()) {
                        applyReadOnlyState();
                    }
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<SurveyModels.SurveyDetailData>> call, @NonNull Throwable t) {
                if (isFinishing() || isDestroyed()) return;
                Toast.makeText(SurveyActivity.this, ApiErrorParser.parseNetworkFailure(t), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void selectRating(int questionIndex, int rating) {
        TextView[] boxes;
        if (questionIndex == 1) {
            q1Selected = rating;
            boxes = q1Boxes;
        } else if (questionIndex == 2) {
            q2Selected = rating;
            boxes = q2Boxes;
        } else {
            q3Selected = rating;
            boxes = q3Boxes;
        }

        for (int i = 0; i < 5; i++) {
            if (boxes[i] != null) {
                if (i + 1 == rating) {
                    boxes[i].setBackgroundResource(R.drawable.bg_rating_box_selected);
                    boxes[i].setTextColor(Color.WHITE);
                } else {
                    boxes[i].setBackgroundResource(R.drawable.bg_rating_box_unselected);
                    boxes[i].setTextColor(Color.parseColor("#0C355A"));
                }
            }
        }
    }

    private void submitSurvey() {
        if (q1Selected == 0 || q2Selected == 0 || q3Selected == 0) {
            Toast.makeText(this, "Silakan isi semua pertanyaan survei terlebih dahulu", Toast.LENGTH_SHORT).show();
            return;
        }
        if (reportId <= 0) {
            Toast.makeText(this, "ID laporan tidak valid", Toast.LENGTH_SHORT).show();
            return;
        }

        if (btnSubmitSurvey != null) {
            btnSubmitSurvey.setEnabled(false);
        }

        SurveyModels.SubmitSurveyRequest request = new SurveyModels.SubmitSurveyRequest(
                Arrays.asList(q1Selected, q2Selected, q3Selected)
        );
        ApiClient.getApiService(this).submitSurvey(reportId, request).enqueue(new Callback<ApiResponse<SurveyModels.SurveyDetailData>>() {
            @Override
            public void onResponse(
                    @NonNull Call<ApiResponse<SurveyModels.SurveyDetailData>> call,
                    @NonNull Response<ApiResponse<SurveyModels.SurveyDetailData>> response
            ) {
                if (isFinishing() || isDestroyed()) return;
                if (btnSubmitSurvey != null) btnSubmitSurvey.setEnabled(true);

                ApiResponse<SurveyModels.SurveyDetailData> body = response.body();
                if (response.isSuccessful() && body != null && body.isSuccess()) {
                    String msg = body.getMessage() != null ? body.getMessage() : "Terima kasih, survei Anda telah berhasil dikirim!";
                    Toast.makeText(SurveyActivity.this, msg, Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(SurveyActivity.this, ApiErrorParser.parseHttpError(response), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<SurveyModels.SurveyDetailData>> call, @NonNull Throwable t) {
                if (isFinishing() || isDestroyed()) return;
                if (btnSubmitSurvey != null) btnSubmitSurvey.setEnabled(true);
                Toast.makeText(SurveyActivity.this, ApiErrorParser.parseNetworkFailure(t), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupNavigation() {
        if (navBeranda != null) {
            navBeranda.setOnClickListener(v -> {
                Intent intent = new Intent(SurveyActivity.this, DashboardActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
            });
        }

        if (navStatus != null) {
            navStatus.setOnClickListener(v -> {
                Intent intent = new Intent(SurveyActivity.this, StatusActivity.class);
                startActivity(intent);
                finish();
            });
        }

        if (navNotifikasi != null) {
            navNotifikasi.setOnClickListener(v -> {
                Intent intent = new Intent(SurveyActivity.this, NotificationActivity.class);
                startActivity(intent);
                finish();
            });
        }

        if (navProfil != null) {
            navProfil.setOnClickListener(v -> {
                Intent intent = new Intent(SurveyActivity.this, ProfileActivity.class);
                startActivity(intent);
                finish();
            });
        }
    }
}
