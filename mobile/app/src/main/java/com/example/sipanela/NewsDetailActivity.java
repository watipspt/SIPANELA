package com.example.sipanela;

import android.content.Intent;
import android.os.Bundle;
import android.text.method.LinkMovementMethod;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.text.HtmlCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.sipanela.network.ApiClient;
import com.example.sipanela.network.ApiErrorParser;
import com.example.sipanela.network.ApiUtils;
import com.example.sipanela.network.model.ApiResponse;
import com.example.sipanela.network.model.ArticleModels;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class NewsDetailActivity extends AppCompatActivity {

    public static final String EXTRA_ARTICLE_ID = "extra_article_id";
    public static final String EXTRA_NEWS_TITLE = "extra_news_title";
    public static final String EXTRA_NEWS_BADGE = "extra_news_badge";
    public static final String EXTRA_NEWS_META = "extra_news_meta";
    public static final String EXTRA_NEWS_IMAGE = "extra_news_image";
    public static final String EXTRA_NEWS_IMAGE_URL = "extra_news_image_url";

    private ImageView btnBack, btnBookmark, btnShare, ivNewsImage;
    private TextView tvCategoryBadge, tvViewsCount, tvNewsTitle, tvAuthorName, tvAuthorDate;
    private TextView tvHeading1, tvParagraph1, tvParagraph2, tvSeeAllRelated;
    private LinearLayout cardRelated1, cardRelated2;

    private int articleId = 0;
    private ArticleModels.ArticleDto relatedArticle1 = null;
    private ArticleModels.ArticleDto relatedArticle2 = null;
    private boolean isBookmarked = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_news_detail);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();
        loadIntentData();
        setupListeners();
        if (articleId > 0) {
            loadArticleDetailFromApi();
            loadRelatedArticlesFromApi();
        }
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        btnBookmark = findViewById(R.id.btnBookmark);
        btnShare = findViewById(R.id.btnShare);
        ivNewsImage = findViewById(R.id.ivNewsImage);
        tvCategoryBadge = findViewById(R.id.tvCategoryBadge);
        tvViewsCount = findViewById(R.id.tvViewsCount);
        tvNewsTitle = findViewById(R.id.tvNewsTitle);
        tvAuthorName = findViewById(R.id.tvAuthorName);
        tvAuthorDate = findViewById(R.id.tvAuthorDate);
        tvHeading1 = findViewById(R.id.tvHeading1);
        tvParagraph1 = findViewById(R.id.tvParagraph1);
        tvParagraph2 = findViewById(R.id.tvParagraph2);
        tvSeeAllRelated = findViewById(R.id.tvSeeAllRelated);
        cardRelated1 = findViewById(R.id.cardRelated1);
        cardRelated2 = findViewById(R.id.cardRelated2);
    }

    private void loadIntentData() {
        if (getIntent() != null) {
            articleId = getIntent().getIntExtra(EXTRA_ARTICLE_ID, 0);
            String title = getIntent().getStringExtra(EXTRA_NEWS_TITLE);
            String badge = getIntent().getStringExtra(EXTRA_NEWS_BADGE);
            String meta = getIntent().getStringExtra(EXTRA_NEWS_META);
            String imageUrl = getIntent().getStringExtra(EXTRA_NEWS_IMAGE_URL);
            int imageRes = getIntent().getIntExtra(EXTRA_NEWS_IMAGE, 0);

            if (title != null && tvNewsTitle != null) {
                tvNewsTitle.setText(title);
            }
            if (badge != null && tvCategoryBadge != null) {
                tvCategoryBadge.setText(badge);
            }
            if (meta != null && tvAuthorDate != null) {
                tvAuthorDate.setText(meta);
            }
            if (imageUrl != null && !imageUrl.trim().isEmpty() && ivNewsImage != null) {
                ApiUtils.loadPublicImage(this, imageUrl, ivNewsImage, R.drawable.img_news_bnn);
            } else if (imageRes != 0 && ivNewsImage != null) {
                ivNewsImage.setImageResource(imageRes);
            }
        }
    }

    private void loadArticleDetailFromApi() {
        ApiClient.getApiService(this).getPublicArticleDetail(articleId)
                .enqueue(new Callback<ApiResponse<ArticleModels.ArticleDetailData>>() {
                    @Override
                    public void onResponse(
                            @NonNull Call<ApiResponse<ArticleModels.ArticleDetailData>> call,
                            @NonNull Response<ApiResponse<ArticleModels.ArticleDetailData>> response
                    ) {
                        if (isFinishing() || isDestroyed()) return;
                        ApiResponse<ArticleModels.ArticleDetailData> body = response.body();
                        if (response.isSuccessful() && body != null && body.isSuccess()
                                && body.getData() != null && body.getData().getArticle() != null) {
                            bindArticle(body.getData().getArticle());
                        } else {
                            Toast.makeText(NewsDetailActivity.this, ApiErrorParser.parseHttpError(response), Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<ApiResponse<ArticleModels.ArticleDetailData>> call, @NonNull Throwable t) {
                        if (isFinishing() || isDestroyed()) return;
                        Toast.makeText(NewsDetailActivity.this, ApiErrorParser.parseNetworkFailure(t), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void bindArticle(ArticleModels.ArticleDto article) {
        if (tvNewsTitle != null && article.getJudul() != null) {
            tvNewsTitle.setText(article.getJudul());
        }
        if (tvCategoryBadge != null && article.getKategori() != null) {
            tvCategoryBadge.setText(article.getKategori().toUpperCase(Locale.US));
        }
        if (tvAuthorName != null) {
            String author = article.getPenulis() != null && !article.getPenulis().trim().isEmpty()
                    ? article.getPenulis().trim()
                    : "SIPANELA";
            tvAuthorName.setText(author);
        }
        if (tvAuthorDate != null) {
            tvAuthorDate.setText(ApiUtils.formatIndonesianDateTime(article.getTanggalUpload()));
        }
        if (tvViewsCount != null) {
            tvViewsCount.setVisibility(View.GONE);
        }
        if (ivNewsImage != null && article.getImageUrl() != null) {
            ApiUtils.loadPublicImage(this, article.getImageUrl(), ivNewsImage, R.drawable.img_news_bnn);
        }
        if (tvHeading1 != null) {
            tvHeading1.setVisibility(View.GONE);
        }
        if (tvParagraph1 != null) {
            String html = article.getDeskripsi() != null ? article.getDeskripsi() : "";
            tvParagraph1.setText(HtmlCompat.fromHtml(html, HtmlCompat.FROM_HTML_MODE_LEGACY));
            tvParagraph1.setMovementMethod(LinkMovementMethod.getInstance());
        }
        if (tvParagraph2 != null) {
            tvParagraph2.setVisibility(View.GONE);
        }
    }

    private void loadRelatedArticlesFromApi() {
        ApiClient.getApiService(this).getPublicArticles().enqueue(new Callback<ApiResponse<ArticleModels.ArticlesData>>() {
            @Override
            public void onResponse(
                    @NonNull Call<ApiResponse<ArticleModels.ArticlesData>> call,
                    @NonNull Response<ApiResponse<ArticleModels.ArticlesData>> response
            ) {
                if (isFinishing() || isDestroyed()) return;
                ApiResponse<ArticleModels.ArticlesData> body = response.body();
                if (response.isSuccessful() && body != null && body.isSuccess()
                        && body.getData() != null && body.getData().getArticles() != null) {
                    List<ArticleModels.ArticleDto> others = new ArrayList<>();
                    for (ArticleModels.ArticleDto dto : body.getData().getArticles()) {
                        if (dto.getIdArtikel() != articleId) {
                            others.add(dto);
                        }
                    }
                    relatedArticle1 = !others.isEmpty() ? others.get(0) : null;
                    relatedArticle2 = others.size() > 1 ? others.get(1) : null;
                    if (cardRelated1 != null) {
                        cardRelated1.setVisibility(relatedArticle1 != null ? View.VISIBLE : View.GONE);
                    }
                    if (cardRelated2 != null) {
                        cardRelated2.setVisibility(relatedArticle2 != null ? View.VISIBLE : View.GONE);
                    }
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<ArticleModels.ArticlesData>> call, @NonNull Throwable t) {
            }
        });
    }

    private void openRelated(ArticleModels.ArticleDto article) {
        if (article == null) return;
        Intent intent = new Intent(NewsDetailActivity.this, NewsDetailActivity.class);
        intent.putExtra(EXTRA_ARTICLE_ID, article.getIdArtikel());
        intent.putExtra(EXTRA_NEWS_TITLE, article.getJudul());
        intent.putExtra(EXTRA_NEWS_BADGE, article.getKategori() != null ? article.getKategori().toUpperCase(Locale.US) : "ARTIKEL");
        intent.putExtra(EXTRA_NEWS_META, ApiUtils.formatIndonesianDateShort(article.getTanggalUpload()));
        intent.putExtra(EXTRA_NEWS_IMAGE_URL, article.getImageUrl());
        startActivity(intent);
    }

    private void setupListeners() {
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        if (btnBookmark != null) {
            btnBookmark.setOnClickListener(v -> {
                isBookmarked = !isBookmarked;
                if (isBookmarked) {
                    btnBookmark.setImageResource(R.drawable.ic_bookmark);
                    Toast.makeText(this, "Berita disimpan ke Markah", Toast.LENGTH_SHORT).show();
                } else {
                    btnBookmark.setImageResource(R.drawable.ic_bookmark);
                    Toast.makeText(this, "Berita dihapus dari Markah", Toast.LENGTH_SHORT).show();
                }
            });
        }

        if (btnShare != null) {
            btnShare.setOnClickListener(v -> {
                Intent shareIntent = new Intent(Intent.ACTION_SEND);
                shareIntent.setType("text/plain");
                String titleText = tvNewsTitle != null ? tvNewsTitle.getText().toString() : "Berita SIPANELA";
                shareIntent.putExtra(Intent.EXTRA_SUBJECT, titleText);
                shareIntent.putExtra(Intent.EXTRA_TEXT, titleText + "\n\nBaca selengkapnya di aplikasi SIPANELA.");
                startActivity(Intent.createChooser(shareIntent, "Bagikan Berita via"));
            });
        }

        if (tvSeeAllRelated != null) {
            tvSeeAllRelated.setOnClickListener(v -> finish());
        }

        if (cardRelated1 != null) {
            cardRelated1.setOnClickListener(v -> openRelated(relatedArticle1));
        }

        if (cardRelated2 != null) {
            cardRelated2.setOnClickListener(v -> openRelated(relatedArticle2));
        }
    }
}
