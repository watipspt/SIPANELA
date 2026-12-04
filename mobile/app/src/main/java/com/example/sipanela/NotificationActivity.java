package com.example.sipanela;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sipanela.network.ApiClient;
import com.example.sipanela.network.ApiErrorParser;
import com.example.sipanela.network.ApiUtils;
import com.example.sipanela.network.model.ApiResponse;
import com.example.sipanela.network.model.NotificationModels;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class NotificationActivity extends AppCompatActivity {

    private ImageView btnBack;
    private RecyclerView rvNotifications;
    private NotificationAdapter adapter;
    private List<NotificationItem> notificationList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_notification);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();
        setupRecyclerView();

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        android.view.View navBeranda = findViewById(R.id.navBeranda);
        if (navBeranda != null) {
            navBeranda.setOnClickListener(v -> {
                android.content.Intent intent = new android.content.Intent(NotificationActivity.this, DashboardActivity.class);
                intent.setFlags(android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP | android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
            });
        }

        android.view.View navStatus = findViewById(R.id.navStatus);
        if (navStatus != null) {
            navStatus.setOnClickListener(v -> {
                android.content.Intent intent = new android.content.Intent(NotificationActivity.this, StatusActivity.class);
                startActivity(intent);
                finish();
            });
        }

        android.view.View navProfil = findViewById(R.id.navProfil);
        if (navProfil != null) {
            navProfil.setOnClickListener(v -> {
                android.content.Intent intent = new android.content.Intent(NotificationActivity.this, ProfileActivity.class);
                startActivity(intent);
                finish();
            });
        }
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        rvNotifications = findViewById(R.id.rvNotifications);
    }

    private void setupRecyclerView() {
        notificationList = new ArrayList<>();
        rvNotifications.setLayoutManager(new LinearLayoutManager(this));
        adapter = new NotificationAdapter(this, notificationList);
        rvNotifications.setAdapter(adapter);
        loadNotificationsFromApi();
    }

    private void loadNotificationsFromApi() {
        ApiClient.getApiService(this).getNotifications().enqueue(new Callback<ApiResponse<NotificationModels.NotificationsData>>() {
            @Override
            public void onResponse(
                    @NonNull Call<ApiResponse<NotificationModels.NotificationsData>> call,
                    @NonNull Response<ApiResponse<NotificationModels.NotificationsData>> response
            ) {
                if (isFinishing() || isDestroyed()) return;
                ApiResponse<NotificationModels.NotificationsData> body = response.body();
                if (response.isSuccessful() && body != null && body.isSuccess() && body.getData() != null) {
                    notificationList.clear();
                    List<NotificationModels.NotificationDto> items = body.getData().getNotifications();
                    if (items != null) {
                        for (NotificationModels.NotificationDto dto : items) {
                            notificationList.add(mapNotification(dto));
                        }
                    }
                    adapter.notifyDataSetChanged();

                    if (body.getData().getUnreadCount() > 0) {
                        markAllRead();
                    }
                } else {
                    Toast.makeText(NotificationActivity.this, ApiErrorParser.parseHttpError(response), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<NotificationModels.NotificationsData>> call, @NonNull Throwable t) {
                if (isFinishing() || isDestroyed()) return;
                Toast.makeText(NotificationActivity.this, ApiErrorParser.parseNetworkFailure(t), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private NotificationItem mapNotification(NotificationModels.NotificationDto dto) {
        String ticketId = "#" + ApiUtils.formatTicketNumber(dto.getIdLaporan(), null);
        String combined = ((dto.getJudul() != null ? dto.getJudul() : "") + " "
                + (dto.getPesan() != null ? dto.getPesan() : "")).toLowerCase(Locale.US);

        String badgeText = "Pembaruan Status";
        int badgeBg = R.drawable.bg_badge_gray;
        int badgeColor = Color.parseColor("#475569");

        if (combined.contains("ditolak")) {
            badgeText = "Laporan Ditolak";
            badgeBg = R.drawable.bg_badge_red;
            badgeColor = Color.parseColor("#991B1B");
        } else if (combined.contains("selesai")) {
            badgeText = "Penanganan Selesai";
            badgeBg = R.drawable.bg_badge_green;
            badgeColor = Color.parseColor("#166534");
        } else if (combined.contains("investigasi")) {
            badgeText = "Investigasi";
            badgeBg = R.drawable.bg_badge_blue;
            badgeColor = Color.parseColor("#0284C7");
        } else if (combined.contains("diverifikasi")) {
            badgeText = "Diverifikasi";
            badgeBg = R.drawable.bg_badge_blue;
            badgeColor = Color.parseColor("#0284C7");
        } else if (combined.contains("dikirim") || combined.contains("menunggu")) {
            badgeText = "Menunggu";
            badgeBg = R.drawable.bg_badge_gray;
            badgeColor = Color.parseColor("#475569");
        }

        return new NotificationItem(
                ticketId,
                badgeText,
                badgeBg,
                badgeColor,
                ApiUtils.formatRelativeTime(dto.getTanggal()),
                !dto.isStatusBaca(),
                dto.getJudul() != null ? dto.getJudul() : "Notifikasi",
                dto.getPesan() != null ? dto.getPesan() : ""
        );
    }

    private void markAllRead() {
        ApiClient.getApiService(this).markNotificationsAsRead().enqueue(new Callback<ApiResponse<Object>>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<Object>> call, @NonNull Response<ApiResponse<Object>> response) {
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<Object>> call, @NonNull Throwable t) {
            }
        });
    }
}
