package com.example.sipanela;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.res.ResourcesCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.sipanela.network.ApiClient;
import com.example.sipanela.network.ApiErrorParser;
import com.example.sipanela.network.ApiUtils;
import com.example.sipanela.network.SessionManager;
import com.example.sipanela.network.model.ApiResponse;
import com.example.sipanela.network.model.ReportModels;
import com.example.sipanela.network.model.SurveyModels;

import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class StatusActivity extends AppCompatActivity {

    private SwipeRefreshLayout swipeRefresh;
    private LinearLayout navBeranda, navStatus, navNotifikasi, navProfil;
    private LinearLayout cardTimeline, llSurveySection, cardSurvey1, cardSurvey2;
    private LinearLayout btnIsiSurvei, btnLihatSurvei;
    private TextView tvCategoryLabel, tvStatusBadge, tvReportTitle, tvReportedDate, tvFotoName, tvFotoSize;
    private ImageView imgBuktiFoto;
    private TextView tvSurveiBadge89, tvSurveiBtnText89, tvSurveyTicket1, tvSurveyCategory1, tvSurveyDate1;
    private TextView tvSurveyTicket2, tvSurveyBadge2, tvSurveyCategory2, tvSurveyDate2, tvSurveiBtnText2;
    private ImageView ivSurveiBtnIcon89, ivSurveiBtnIcon2;

    private SurveyModels.SurveyRowDto firstSurveyRow = null;
    private SurveyModels.SurveyRowDto secondSurveyRow = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_status);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();
        setupListeners();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadMyReports();
        loadSurveyRows();
    }

    private void initViews() {
        swipeRefresh = findViewById(R.id.swipeRefresh);
        if (swipeRefresh != null) {
            swipeRefresh.setColorSchemeColors(Color.parseColor("#0C355A"), Color.parseColor("#0284C7"));
            swipeRefresh.setOnRefreshListener(() -> {
                loadMyReports();
                loadSurveyRows();
            });
        }

        navBeranda = findViewById(R.id.navBeranda);
        navStatus = findViewById(R.id.navStatus);
        navNotifikasi = findViewById(R.id.navNotifikasi);
        navProfil = findViewById(R.id.navProfil);

        tvCategoryLabel = findViewById(R.id.tvCategoryLabel);
        tvStatusBadge = findViewById(R.id.tvStatusBadge);
        tvReportTitle = findViewById(R.id.tvReportTitle);
        tvReportedDate = findViewById(R.id.tvReportedDate);
        imgBuktiFoto = findViewById(R.id.imgBuktiFoto);
        tvFotoName = findViewById(R.id.tvFotoName);
        tvFotoSize = findViewById(R.id.tvFotoSize);
        cardTimeline = findViewById(R.id.cardTimeline);
        llSurveySection = findViewById(R.id.llSurveySection);
        cardSurvey1 = findViewById(R.id.cardSurvey1);
        cardSurvey2 = findViewById(R.id.cardSurvey2);

        btnIsiSurvei = findViewById(R.id.btnIsiSurvei);
        btnLihatSurvei = findViewById(R.id.btnLihatSurvei);

        tvSurveiBadge89 = findViewById(R.id.tvSurveiBadge89);
        tvSurveiBtnText89 = findViewById(R.id.tvSurveiBtnText89);
        ivSurveiBtnIcon89 = findViewById(R.id.ivSurveiBtnIcon89);
        tvSurveyTicket1 = findViewById(R.id.tvSurveyTicket1);
        tvSurveyCategory1 = findViewById(R.id.tvSurveyCategory1);
        tvSurveyDate1 = findViewById(R.id.tvSurveyDate1);

        tvSurveyTicket2 = findViewById(R.id.tvSurveyTicket2);
        tvSurveyBadge2 = findViewById(R.id.tvSurveyBadge2);
        tvSurveyCategory2 = findViewById(R.id.tvSurveyCategory2);
        tvSurveyDate2 = findViewById(R.id.tvSurveyDate2);
        tvSurveiBtnText2 = findViewById(R.id.tvSurveiBtnText2);
        ivSurveiBtnIcon2 = findViewById(R.id.ivSurveiBtnIcon2);
    }

    private void loadMyReports() {
        ApiClient.getApiService(this).getMyReports().enqueue(new Callback<ApiResponse<ReportModels.MyReportsData>>() {
            @Override
            public void onResponse(
                    @NonNull Call<ApiResponse<ReportModels.MyReportsData>> call,
                    @NonNull Response<ApiResponse<ReportModels.MyReportsData>> response
            ) {
                if (swipeRefresh != null) swipeRefresh.setRefreshing(false);
                if (isFinishing() || isDestroyed()) return;

                if (response.code() == 401) {
                    handleUnauthorized();
                    return;
                }

                ApiResponse<ReportModels.MyReportsData> body = response.body();
                if (response.isSuccessful() && body != null && body.isSuccess() && body.getData() != null) {
                    bindActiveReport(body.getData().getReport());
                } else {
                    Toast.makeText(StatusActivity.this, ApiErrorParser.parseHttpError(response), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<ReportModels.MyReportsData>> call, @NonNull Throwable t) {
                if (swipeRefresh != null) swipeRefresh.setRefreshing(false);
                if (isFinishing() || isDestroyed()) return;
                Toast.makeText(StatusActivity.this, ApiErrorParser.parseNetworkFailure(t), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void bindActiveReport(ReportModels.ReportDetailDto report) {
        if (report == null) {
            if (tvCategoryLabel != null) tvCategoryLabel.setText("Kategori Laporan");
            if (tvStatusBadge != null) {
                tvStatusBadge.setText("Belum Ada");
                tvStatusBadge.setBackgroundResource(R.drawable.bg_badge_gray);
                tvStatusBadge.setTextColor(Color.parseColor("#475569"));
            }
            if (tvReportTitle != null) tvReportTitle.setText("Belum ada laporan yang dikirim");
            if (tvReportedDate != null) tvReportedDate.setText("-");
            if (tvFotoName != null) tvFotoName.setText("Tidak ada lampiran foto");
            if (tvFotoSize != null) tvFotoSize.setText("-");
            updateTimelineProgress(null, null);
            return;
        }

        if (tvCategoryLabel != null) {
            tvCategoryLabel.setText("Kategori Laporan");
        }
        if (tvReportTitle != null) {
            tvReportTitle.setText(report.getKategori() != null && !report.getKategori().trim().isEmpty()
                    ? report.getKategori()
                    : "-");
        }
        if (tvReportedDate != null) {
            tvReportedDate.setText("Dilaporkan pada: " + ApiUtils.formatIndonesianDateTime(report.getTanggalLaporan()));
        }

        applyStatusBadge(report.getStatus());
        updateTimelineProgress(report.getStatus(), report.getTanggalLaporan());

        List<ReportModels.EvidenceDto> evidences = report.getBuktiPendukung();
        if (evidences != null && !evidences.isEmpty() && evidences.get(0) != null) {
            int evidenceId = evidences.get(0).getIdBukti();
            if (imgBuktiFoto != null) {
                ApiUtils.loadAuthorizedImage(
                        this,
                        "my-reports/evidence/" + evidenceId,
                        imgBuktiFoto,
                        R.drawable.img_lab_komputer
                );
            }
            if (tvFotoName != null) {
                tvFotoName.setText("bukti_laporan_" + evidenceId + ".jpg");
            }
            if (tvFotoSize != null) {
                int count = Math.max(1, report.getBuktiPendukungCount());
                tvFotoSize.setText(count + " Lampiran • Terenkripsi");
            }
        } else {
            if (tvFotoName != null) tvFotoName.setText("Tidak ada lampiran foto");
            if (tvFotoSize != null) tvFotoSize.setText("0 Lampiran");
        }
    }

    private void applyStatusBadge(String rawStatus) {
        if (tvStatusBadge == null) return;
        String status = rawStatus != null ? rawStatus.toLowerCase(Locale.US) : "menunggu";
        switch (status) {
            case "diverifikasi":
                tvStatusBadge.setText("Diverifikasi");
                tvStatusBadge.setBackgroundResource(R.drawable.bg_badge_blue);
                tvStatusBadge.setTextColor(Color.parseColor("#0284C7"));
                break;
            case "investigasi":
                tvStatusBadge.setText("Investigasi");
                tvStatusBadge.setBackgroundResource(R.drawable.bg_badge_blue);
                tvStatusBadge.setTextColor(Color.parseColor("#0284C7"));
                break;
            case "selesai":
                tvStatusBadge.setText("Selesai");
                tvStatusBadge.setBackgroundResource(R.drawable.bg_badge_green);
                tvStatusBadge.setTextColor(Color.parseColor("#166534"));
                break;
            case "ditolak":
                tvStatusBadge.setText("Ditolak");
                tvStatusBadge.setBackgroundResource(R.drawable.bg_badge_red);
                tvStatusBadge.setTextColor(Color.parseColor("#991B1B"));
                break;
            default:
                tvStatusBadge.setText("Menunggu");
                tvStatusBadge.setBackgroundResource(R.drawable.bg_badge_gray);
                tvStatusBadge.setTextColor(Color.parseColor("#475569"));
                break;
        }
    }

    private void updateTimelineProgress(String rawStatus, String tanggalLaporan) {
        if (cardTimeline == null || cardTimeline.getChildCount() < 4) return;
        String status = rawStatus != null ? rawStatus.toLowerCase(Locale.US) : "";
        int activeIndex;
        boolean allCompleted = false;
        switch (status) {
            case "menunggu":
                activeIndex = 0;
                break;
            case "diverifikasi":
                activeIndex = 1;
                break;
            case "investigasi":
                activeIndex = 2;
                break;
            case "selesai":
                activeIndex = 4;
                allCompleted = true;
                break;
            case "ditolak":
                activeIndex = -1;
                break;
            default:
                activeIndex = -1;
                break;
        }

        String timeOnly = "-";
        java.util.Date parsed = ApiUtils.parseIsoDate(tanggalLaporan);
        if (parsed != null) {
            java.text.SimpleDateFormat tf = new java.text.SimpleDateFormat("HH:mm", Locale.US);
            tf.setTimeZone(java.util.TimeZone.getTimeZone("Asia/Jakarta"));
            timeOnly = tf.format(parsed);
        }

        Typeface fontRegular = ResourcesCompat.getFont(this, R.font.poppins);
        Typeface fontSemiBold = ResourcesCompat.getFont(this, R.font.poppins_semibold);

        float density = getResources().getDisplayMetrics().density;
        for (int i = 0; i < 4; i++) {
            View row = cardTimeline.getChildAt(i);
            if (!(row instanceof ViewGroup)) continue;
            ViewGroup rowGroup = (ViewGroup) row;
            if (rowGroup.getChildCount() < 2) continue;

            View indicatorCol = rowGroup.getChildAt(0);
            View contentCol = rowGroup.getChildAt(1);

            boolean isCompletedStep = allCompleted || (activeIndex > i);
            boolean isCurrentStep = !allCompleted && (activeIndex == i);

            if (indicatorCol instanceof ViewGroup) {
                ViewGroup indGroup = (ViewGroup) indicatorCol;
                if (indGroup.getChildCount() >= 1 && indGroup.getChildAt(0) instanceof FrameLayout) {
                    FrameLayout circle = (FrameLayout) indGroup.getChildAt(0);
                    circle.removeAllViews();
                    if (isCompletedStep) {
                        circle.setBackgroundResource(R.drawable.bg_circle_step_completed);
                        ImageView check = new ImageView(this);
                        int sizePx = Math.round(16 * density);
                        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(sizePx, sizePx, Gravity.CENTER);
                        check.setLayoutParams(lp);
                        check.setImageResource(R.drawable.ic_check_white);
                        circle.addView(check);
                    } else if (isCurrentStep) {
                        circle.setBackgroundResource(R.drawable.bg_circle_amber_solid);
                        ImageView hourglass = new ImageView(this);
                        int sizePx = Math.round(14 * density);
                        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(sizePx, sizePx, Gravity.CENTER);
                        hourglass.setLayoutParams(lp);
                        hourglass.setImageResource(R.drawable.ic_hourglass);
                        hourglass.setColorFilter(Color.WHITE);
                        circle.addView(hourglass);
                    } else {
                        circle.setBackgroundResource(R.drawable.bg_circle_grey_solid);
                        View dot = new View(this);
                        int sizePx = Math.round(10 * density);
                        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(sizePx, sizePx, Gravity.CENTER);
                        dot.setLayoutParams(lp);
                        dot.setBackgroundResource(R.drawable.bg_circle_dot_grey);
                        circle.addView(dot);
                    }
                }
                if (indGroup.getChildCount() >= 2) {
                    View line = indGroup.getChildAt(1);
                    line.setBackgroundColor(Color.parseColor(isCompletedStep ? "#16A34A" : "#CBD5E1"));
                }
            }

            if (contentCol instanceof ViewGroup) {
                ViewGroup cntGroup = (ViewGroup) contentCol;
                if (i == 0 && cntGroup.getChildCount() >= 1 && cntGroup.getChildAt(0) instanceof ViewGroup) {
                    ViewGroup headerRow = (ViewGroup) cntGroup.getChildAt(0);
                    if (headerRow.getChildCount() >= 2 && headerRow.getChildAt(1) instanceof TextView) {
                        ((TextView) headerRow.getChildAt(1)).setText(timeOnly);
                    }
                }
                if (i == 1 && cntGroup.getChildCount() >= 1 && cntGroup.getChildAt(0) instanceof ViewGroup) {
                    ViewGroup headerRow = (ViewGroup) cntGroup.getChildAt(0);
                    if (headerRow.getChildCount() >= 2) {
                        headerRow.getChildAt(1).setVisibility(isCurrentStep ? View.VISIBLE : View.GONE);
                    }
                }
                if (cntGroup.getChildCount() >= 1 && cntGroup.getChildAt(0) instanceof TextView) {
                    TextView titleTv = (TextView) cntGroup.getChildAt(0);
                    titleTv.setTextColor(Color.parseColor((isCompletedStep || isCurrentStep) ? "#0C355A" : "#64748B"));
                }
                if (cntGroup.getChildCount() >= 2 && cntGroup.getChildAt(1) instanceof TextView) {
                    TextView descTv = (TextView) cntGroup.getChildAt(1);
                    descTv.setTextColor(Color.parseColor(isCurrentStep ? "#0C355A" : "#8A99AD"));
                    if (isCurrentStep && fontSemiBold != null) {
                        descTv.setTypeface(fontSemiBold);
                    } else if (fontRegular != null) {
                        descTv.setTypeface(fontRegular);
                    }
                }
            }
        }
    }

    private void loadSurveyRows() {
        ApiClient.getApiService(this).getSurveys().enqueue(new Callback<ApiResponse<SurveyModels.SurveysData>>() {
            @Override
            public void onResponse(
                    @NonNull Call<ApiResponse<SurveyModels.SurveysData>> call,
                    @NonNull Response<ApiResponse<SurveyModels.SurveysData>> response
            ) {
                if (isFinishing() || isDestroyed()) return;
                ApiResponse<SurveyModels.SurveysData> body = response.body();
                if (response.isSuccessful() && body != null && body.isSuccess()
                        && body.getData() != null && body.getData().getSurveys() != null) {
                    List<SurveyModels.SurveyRowDto> rows = body.getData().getSurveys();
                    firstSurveyRow = !rows.isEmpty() ? rows.get(0) : null;
                    secondSurveyRow = rows.size() > 1 ? rows.get(1) : null;
                    updateSurveyButtons();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<SurveyModels.SurveysData>> call, @NonNull Throwable t) {
                // Abaikan jika gagal memuat daftar survei sekunder
            }
        });
    }

    private void updateSurveyButtons() {
        if (firstSurveyRow == null && secondSurveyRow == null) {
            if (llSurveySection != null) llSurveySection.setVisibility(View.GONE);
            return;
        }
        if (llSurveySection != null) llSurveySection.setVisibility(View.VISIBLE);

        bindSurveyCard(firstSurveyRow, cardSurvey1, tvSurveyTicket1, tvSurveiBadge89,
                tvSurveyCategory1, tvSurveyDate1, btnIsiSurvei, tvSurveiBtnText89, ivSurveiBtnIcon89);
        bindSurveyCard(secondSurveyRow, cardSurvey2, tvSurveyTicket2, tvSurveyBadge2,
                tvSurveyCategory2, tvSurveyDate2, btnLihatSurvei, tvSurveiBtnText2, ivSurveiBtnIcon2);
    }

    private void bindSurveyCard(
            SurveyModels.SurveyRowDto row,
            LinearLayout card,
            TextView tvTicket,
            TextView tvBadge,
            TextView tvCategory,
            TextView tvDate,
            LinearLayout btnAction,
            TextView tvBtnText,
            ImageView ivBtnIcon
    ) {
        if (row == null) {
            if (card != null) card.setVisibility(View.GONE);
            return;
        }
        if (card != null) card.setVisibility(View.VISIBLE);
        if (tvTicket != null) {
            tvTicket.setText("#" + ApiUtils.formatTicketNumber(row.getIdLaporan(), row.getIdTiket()));
        }
        if (tvCategory != null) {
            tvCategory.setText(row.getKategori() != null && !row.getKategori().trim().isEmpty()
                    ? row.getKategori()
                    : "Laporan Selesai");
        }
        if (tvDate != null) {
            tvDate.setText(ApiUtils.formatIndonesianDateTime(row.getTanggal()));
        }

        boolean isCompleted = row.isSudahDiisi();
        if (isCompleted) {
            if (tvBadge != null) {
                tvBadge.setText("Survei Terkirim");
                tvBadge.setBackgroundResource(R.drawable.bg_badge_green_pill);
                tvBadge.setTextColor(Color.WHITE);
            }
            if (btnAction != null) {
                btnAction.setBackgroundResource(R.drawable.bg_btn_navy_solid);
            }
            if (tvBtnText != null) {
                tvBtnText.setText("Lihat Survei");
                tvBtnText.setTextColor(Color.WHITE);
            }
            if (ivBtnIcon != null) {
                ivBtnIcon.setColorFilter(Color.WHITE);
            }
        } else {
            if (tvBadge != null) {
                tvBadge.setText("Survei Belum Terisi");
                tvBadge.setBackgroundResource(R.drawable.bg_badge_gray_pill);
                tvBadge.setTextColor(Color.parseColor("#475569"));
            }
            if (btnAction != null) {
                btnAction.setBackgroundResource(R.drawable.bg_btn_outline_navy);
            }
            if (tvBtnText != null) {
                tvBtnText.setText("Isi Survei");
                tvBtnText.setTextColor(Color.parseColor("#0C355A"));
            }
            if (ivBtnIcon != null) {
                ivBtnIcon.setColorFilter(Color.parseColor("#0C355A"));
            }
        }
    }

    private void openSurvey(SurveyModels.SurveyRowDto row) {
        if (row == null) {
            Toast.makeText(this, "Belum ada laporan selesai untuk survei", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent(StatusActivity.this, SurveyActivity.class);
        intent.putExtra(SurveyActivity.EXTRA_REPORT_ID, row.getIdLaporan());
        intent.putExtra(SurveyActivity.EXTRA_TICKET_ID, "#" + ApiUtils.formatTicketNumber(row.getIdLaporan(), row.getIdTiket()));
        intent.putExtra(SurveyActivity.EXTRA_READ_ONLY, row.isSudahDiisi());
        startActivity(intent);
    }

    private void handleUnauthorized() {
        new SessionManager(this).clearSession();
        Intent intent = new Intent(StatusActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void setupListeners() {
        if (btnIsiSurvei != null) {
            btnIsiSurvei.setOnClickListener(v -> openSurvey(firstSurveyRow));
        }

        if (btnLihatSurvei != null) {
            btnLihatSurvei.setOnClickListener(v -> openSurvey(secondSurveyRow != null ? secondSurveyRow : firstSurveyRow));
        }

        if (navBeranda != null) {
            navBeranda.setOnClickListener(v -> {
                Intent intent = new Intent(StatusActivity.this, DashboardActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
            });
        }

        if (navNotifikasi != null) {
            navNotifikasi.setOnClickListener(v -> {
                Intent intent = new Intent(StatusActivity.this, NotificationActivity.class);
                startActivity(intent);
                finish();
            });
        }

        if (navProfil != null) {
            navProfil.setOnClickListener(v -> {
                Intent intent = new Intent(StatusActivity.this, ProfileActivity.class);
                startActivity(intent);
                finish();
            });
        }
    }
}