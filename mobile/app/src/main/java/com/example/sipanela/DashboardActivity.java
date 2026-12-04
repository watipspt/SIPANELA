package com.example.sipanela;

import android.os.Bundle;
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
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.sipanela.network.ApiClient;
import com.example.sipanela.network.ApiUtils;
import com.example.sipanela.network.SessionManager;
import com.example.sipanela.network.model.ApiResponse;
import com.example.sipanela.network.model.ArticleModels;
import com.example.sipanela.network.model.UserData;
import com.example.sipanela.network.model.UserDto;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DashboardActivity extends AppCompatActivity {

    private FrameLayout btnNotification;
    private FloatingActionButton fabAddReport;
    private LinearLayout navBeranda, navStatus, navNotifikasi, navProfil;
    private ArticleModels.ArticleDto featuredArticle = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_dashboard);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();
        setupListeners();
        loadDashboardData();
    }

    private void initViews() {
        btnNotification = findViewById(R.id.btnNotification);
        fabAddReport = findViewById(R.id.fabAddReport);
        navBeranda = findViewById(R.id.navBeranda);
        navStatus = findViewById(R.id.navStatus);
        navNotifikasi = findViewById(R.id.navNotifikasi);
        navProfil = findViewById(R.id.navProfil);
    }

    private void setupListeners() {
        LinearLayout btnEduTypes = findViewById(R.id.btnEduTypes);
        if (btnEduTypes != null) {
            btnEduTypes.setOnClickListener(v -> {
                android.content.Intent intent = new android.content.Intent(DashboardActivity.this, EducationTypesActivity.class);
                startActivity(intent);
            });
        }

        LinearLayout btnEduSymptoms = findViewById(R.id.btnEduSymptoms);
        if (btnEduSymptoms != null) {
            btnEduSymptoms.setOnClickListener(v -> {
                android.content.Intent intent = new android.content.Intent(DashboardActivity.this, EducationSymptomsActivity.class);
                startActivity(intent);
            });
        }

        LinearLayout btnEduPrevention = findViewById(R.id.btnEduPrevention);
        if (btnEduPrevention != null) {
            btnEduPrevention.setOnClickListener(v -> {
                android.content.Intent intent = new android.content.Intent(DashboardActivity.this, EducationPreventionActivity.class);
                startActivity(intent);
            });
        }

        LinearLayout btnEduImpact = findViewById(R.id.btnEduImpact);
        if (btnEduImpact != null) {
            btnEduImpact.setOnClickListener(v -> {
                android.content.Intent intent = new android.content.Intent(DashboardActivity.this, EducationImpactActivity.class);
                startActivity(intent);
            });
        }

        android.widget.TextView tvSeeAllNews = findViewById(R.id.tvSeeAllNews);
        if (tvSeeAllNews != null) {
            tvSeeAllNews.setOnClickListener(v -> {
                android.content.Intent intent = new android.content.Intent(DashboardActivity.this, NewsListActivity.class);
                startActivity(intent);
            });
        }

        androidx.cardview.widget.CardView cardNewsItem = findViewById(R.id.cardNewsItem);
        if (cardNewsItem != null) {
            cardNewsItem.setOnClickListener(v -> {
                if (featuredArticle == null) {
                    android.content.Intent intent = new android.content.Intent(DashboardActivity.this, NewsListActivity.class);
                    startActivity(intent);
                    return;
                }
                android.content.Intent intent = new android.content.Intent(DashboardActivity.this, NewsDetailActivity.class);
                intent.putExtra(NewsDetailActivity.EXTRA_ARTICLE_ID, featuredArticle.getIdArtikel());
                intent.putExtra(NewsDetailActivity.EXTRA_NEWS_TITLE, featuredArticle.getJudul());
                intent.putExtra(NewsDetailActivity.EXTRA_NEWS_BADGE,
                        featuredArticle.getKategori() != null ? featuredArticle.getKategori().toUpperCase(Locale.US) : "ARTIKEL");
                intent.putExtra(NewsDetailActivity.EXTRA_NEWS_META, ApiUtils.formatIndonesianDateShort(featuredArticle.getTanggalUpload()));
                intent.putExtra(NewsDetailActivity.EXTRA_NEWS_IMAGE_URL, featuredArticle.getImageUrl());
                startActivity(intent);
            });
        }

        if (btnNotification != null) {
            btnNotification.setOnClickListener(v -> {
                android.content.Intent intent = new android.content.Intent(DashboardActivity.this, NotificationActivity.class);
                startActivity(intent);
            });
        }

        if (fabAddReport != null) {
            fabAddReport.setOnClickListener(v -> {
                android.content.Intent intent = new android.content.Intent(DashboardActivity.this, CreateReportActivity.class);
                startActivity(intent);
            });
        }

        if (navStatus != null) {
            navStatus.setOnClickListener(v -> {
                android.content.Intent intent = new android.content.Intent(DashboardActivity.this, StatusActivity.class);
                startActivity(intent);
            });
        }

        if (navNotifikasi != null) {
            navNotifikasi.setOnClickListener(v -> {
                android.content.Intent intent = new android.content.Intent(DashboardActivity.this, NotificationActivity.class);
                startActivity(intent);
            });
        }

        if (navProfil != null) {
            navProfil.setOnClickListener(v -> {
                android.content.Intent intent = new android.content.Intent(DashboardActivity.this, ProfileActivity.class);
                startActivity(intent);
            });
        }
    }

    private void loadDashboardData() {
        SessionManager sessionManager = new SessionManager(this);
        UserDto cached = sessionManager.getUser();
        if (cached != null && cached.getName() != null && !cached.getName().trim().isEmpty()) {
            updateGreetingText(cached.getName());
        }

        if (sessionManager.hasToken()) {
            String token = sessionManager.getToken();
            ApiClient.getApiService(this).getUser().enqueue(new Callback<ApiResponse<UserData>>() {
                @Override
                public void onResponse(@NonNull Call<ApiResponse<UserData>> call, @NonNull Response<ApiResponse<UserData>> response) {
                    if (isFinishing() || isDestroyed()) return;
                    ApiResponse<UserData> body = response.body();
                    if (response.isSuccessful() && body != null && body.isSuccess()
                            && body.getData() != null && body.getData().getUser() != null) {
                        UserDto live = body.getData().getUser();
                        if (token != null) {
                            sessionManager.saveSession(token, live);
                        }
                        if (live.getName() != null && !live.getName().trim().isEmpty()) {
                            updateGreetingText(live.getName());
                        }
                    }
                }

                @Override
                public void onFailure(@NonNull Call<ApiResponse<UserData>> call, @NonNull Throwable t) {
                }
            });
        }

        ApiClient.getApiService(this).getPublicArticles().enqueue(new Callback<ApiResponse<ArticleModels.ArticlesData>>() {
            @Override
            public void onResponse(
                    @NonNull Call<ApiResponse<ArticleModels.ArticlesData>> call,
                    @NonNull Response<ApiResponse<ArticleModels.ArticlesData>> response
            ) {
                if (isFinishing() || isDestroyed()) return;
                ApiResponse<ArticleModels.ArticlesData> body = response.body();
                if (response.isSuccessful() && body != null && body.isSuccess()
                        && body.getData() != null && body.getData().getArticles() != null
                        && !body.getData().getArticles().isEmpty()) {
                    featuredArticle = body.getData().getArticles().get(0);
                    bindFeaturedArticleCard(featuredArticle);
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<ArticleModels.ArticlesData>> call, @NonNull Throwable t) {
            }
        });
    }

    private void updateGreetingText(String userName) {
        View root = findViewById(R.id.svContent);
        if (root instanceof ViewGroup) {
            TextView greeting = findTextViewContaining((ViewGroup) root, "Halo,");
            if (greeting != null) {
                greeting.setText("Halo, " + userName.trim() + " !");
            }
        }
    }

    private void bindFeaturedArticleCard(ArticleModels.ArticleDto article) {
        androidx.cardview.widget.CardView card = findViewById(R.id.cardNewsItem);
        if (card == null) return;
        ImageView firstImage = findFirstImageView(card);
        if (firstImage != null && article.getImageUrl() != null) {
            ApiUtils.loadPublicImage(this, article.getImageUrl(), firstImage, R.drawable.img_news_bnn);
        }
        TextView titleView = findLongestTextView(card);
        if (titleView != null && article.getJudul() != null) {
            titleView.setText(article.getJudul());
        }
    }

    private TextView findTextViewContaining(ViewGroup group, String needle) {
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child instanceof TextView) {
                CharSequence text = ((TextView) child).getText();
                if (text != null && text.toString().contains(needle)) {
                    return (TextView) child;
                }
            } else if (child instanceof ViewGroup) {
                TextView found = findTextViewContaining((ViewGroup) child, needle);
                if (found != null) return found;
            }
        }
        return null;
    }

    private ImageView findFirstImageView(ViewGroup group) {
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child instanceof ImageView) {
                return (ImageView) child;
            } else if (child instanceof ViewGroup) {
                ImageView found = findFirstImageView((ViewGroup) child);
                if (found != null) return found;
            }
        }
        return null;
    }

    private TextView findLongestTextView(ViewGroup group) {
        TextView best = null;
        int bestLen = -1;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child instanceof TextView) {
                CharSequence text = ((TextView) child).getText();
                int len = text != null ? text.length() : 0;
                if (len > bestLen) {
                    bestLen = len;
                    best = (TextView) child;
                }
            } else if (child instanceof ViewGroup) {
                TextView found = findLongestTextView((ViewGroup) child);
                if (found != null && found.getText() != null && found.getText().length() > bestLen) {
                    bestLen = found.getText().length();
                    best = found;
                }
            }
        }
        return best;
    }
}
