package com.example.sipanela;

import android.content.Context;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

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

public class NewsListActivity extends AppCompatActivity {

    private ImageView btnBack, btnSearch, btnFilter, btnClearSearch;
    private LinearLayout llSearchBar, llEmptyNews;
    private EditText etSearchNews;
    private TextView chipSemuaBerita, chipBnnHukum, chipEdukasiKampus;
    private RecyclerView rvNews;

    private NewsAdapter adapter;
    private List<NewsItem> allNewsList;
    private List<NewsItem> filteredNewsList;

    private String selectedCategory = "ALL";
    private String currentSearchQuery = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_news_list);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();
        setupData();
        setupRecyclerView();
        setupListeners();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        btnSearch = findViewById(R.id.btnSearch);
        btnFilter = findViewById(R.id.btnFilter);
        btnClearSearch = findViewById(R.id.btnClearSearch);
        llSearchBar = findViewById(R.id.llSearchBar);
        llEmptyNews = findViewById(R.id.llEmptyNews);
        etSearchNews = findViewById(R.id.etSearchNews);
        chipSemuaBerita = findViewById(R.id.chipSemuaBerita);
        chipBnnHukum = findViewById(R.id.chipBnnHukum);
        chipEdukasiKampus = findViewById(R.id.chipEdukasiKampus);
        rvNews = findViewById(R.id.rvNews);
    }

    private void setupData() {
        allNewsList = new ArrayList<>();
        filteredNewsList = new ArrayList<>();
        loadArticlesFromApi();
    }

    private void loadArticlesFromApi() {
        ApiClient.getApiService(this).getPublicArticles().enqueue(new Callback<ApiResponse<ArticleModels.ArticlesData>>() {
            @Override
            public void onResponse(
                    @NonNull Call<ApiResponse<ArticleModels.ArticlesData>> call,
                    @NonNull Response<ApiResponse<ArticleModels.ArticlesData>> response
            ) {
                if (isFinishing() || isDestroyed()) return;
                ApiResponse<ArticleModels.ArticlesData> body = response.body();
                if (response.isSuccessful() && body != null && body.isSuccess() && body.getData() != null) {
                    allNewsList.clear();
                    List<ArticleModels.ArticleDto> articles = body.getData().getArticles();
                    if (articles != null) {
                        for (ArticleModels.ArticleDto dto : articles) {
                            String badge = dto.getKategori() != null && !dto.getKategori().trim().isEmpty()
                                    ? dto.getKategori().trim().toUpperCase(Locale.US)
                                    : "ARTIKEL";
                            String author = dto.getPenulis() != null && !dto.getPenulis().trim().isEmpty()
                                    ? dto.getPenulis().trim()
                                    : "SIPANELA";
                            String date = ApiUtils.formatIndonesianDateShort(dto.getTanggalUpload());
                            allNewsList.add(new NewsItem(
                                    dto.getIdArtikel(),
                                    badge,
                                    R.drawable.img_news_bnn,
                                    dto.getImageUrl(),
                                    dto.getJudul() != null ? dto.getJudul() : "",
                                    "Oleh " + author + " • " + date
                            ));
                        }
                    }
                    applyFilterAndSearch();
                } else {
                    Toast.makeText(NewsListActivity.this, ApiErrorParser.parseHttpError(response), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<ArticleModels.ArticlesData>> call, @NonNull Throwable t) {
                if (isFinishing() || isDestroyed()) return;
                Toast.makeText(NewsListActivity.this, ApiErrorParser.parseNetworkFailure(t), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupRecyclerView() {
        rvNews.setLayoutManager(new LinearLayoutManager(this));
        adapter = new NewsAdapter(this, filteredNewsList);
        rvNews.setAdapter(adapter);
    }

    private void setupListeners() {
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        if (btnSearch != null) {
            btnSearch.setOnClickListener(v -> toggleSearchBar());
        }

        if (btnFilter != null) {
            btnFilter.setOnClickListener(v -> 
                Toast.makeText(this, "Filter aktif: " + getSelectedCategoryName(), Toast.LENGTH_SHORT).show()
            );
        }

        if (btnClearSearch != null) {
            btnClearSearch.setOnClickListener(v -> {
                if (etSearchNews != null) {
                    etSearchNews.setText("");
                }
            });
        }

        if (etSearchNews != null) {
            etSearchNews.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    currentSearchQuery = s.toString().trim();
                    if (btnClearSearch != null) {
                        btnClearSearch.setVisibility(currentSearchQuery.isEmpty() ? View.GONE : View.VISIBLE);
                    }
                    applyFilterAndSearch();
                }

                @Override
                public void afterTextChanged(Editable s) {}
            });
        }

        if (chipSemuaBerita != null) {
            chipSemuaBerita.setOnClickListener(v -> {
                selectedCategory = "ALL";
                updateChipStyles();
                applyFilterAndSearch();
            });
        }

        if (chipBnnHukum != null) {
            chipBnnHukum.setOnClickListener(v -> {
                selectedCategory = "BNN_HUKUM";
                updateChipStyles();
                applyFilterAndSearch();
            });
        }

        if (chipEdukasiKampus != null) {
            chipEdukasiKampus.setOnClickListener(v -> {
                selectedCategory = "EDUKASI_KAMPUS";
                updateChipStyles();
                applyFilterAndSearch();
            });
        }
    }

    private String getSelectedCategoryName() {
        switch (selectedCategory) {
            case "BNN_HUKUM": return "BNN & Hukum";
            case "EDUKASI_KAMPUS": return "Edukasi Kampus";
            default: return "Semua Berita";
        }
    }

    private void toggleSearchBar() {
        if (llSearchBar == null) return;

        if (llSearchBar.getVisibility() == View.VISIBLE) {
            llSearchBar.setVisibility(View.GONE);
            if (etSearchNews != null) {
                etSearchNews.setText("");
            }
            hideKeyboard();
        } else {
            llSearchBar.setVisibility(View.VISIBLE);
            if (etSearchNews != null) {
                etSearchNews.requestFocus();
                showKeyboard(etSearchNews);
            }
        }
    }

    private void updateChipStyles() {
        int activeBg = R.drawable.bg_chip_news_active;
        int inactiveBg = R.drawable.bg_chip_news_inactive;
        int whiteColor = ContextCompat.getColor(this, R.color.white);
        int navyColor = ContextCompat.getColor(this, R.color.navy_primary);

        if (chipSemuaBerita != null) {
            boolean isActive = selectedCategory.equals("ALL");
            chipSemuaBerita.setBackgroundResource(isActive ? activeBg : inactiveBg);
            chipSemuaBerita.setTextColor(isActive ? whiteColor : navyColor);
        }

        if (chipBnnHukum != null) {
            boolean isActive = selectedCategory.equals("BNN_HUKUM");
            chipBnnHukum.setBackgroundResource(isActive ? activeBg : inactiveBg);
            chipBnnHukum.setTextColor(isActive ? whiteColor : navyColor);
        }

        if (chipEdukasiKampus != null) {
            boolean isActive = selectedCategory.equals("EDUKASI_KAMPUS");
            chipEdukasiKampus.setBackgroundResource(isActive ? activeBg : inactiveBg);
            chipEdukasiKampus.setTextColor(isActive ? whiteColor : navyColor);
        }
    }

    private void applyFilterAndSearch() {
        filteredNewsList.clear();

        for (NewsItem item : allNewsList) {
            boolean matchesCategory = false;
            if (selectedCategory.equals("ALL")) {
                matchesCategory = true;
            } else if (selectedCategory.equals("BNN_HUKUM")) {
                String badge = item.getCategoryBadge().toUpperCase();
                matchesCategory = badge.contains("SIARAN") || badge.contains("PENINDAKAN") 
                        || badge.contains("OPERASI") || badge.contains("REGULASI") || badge.contains("BNN");
            } else if (selectedCategory.equals("EDUKASI_KAMPUS")) {
                String badge = item.getCategoryBadge().toUpperCase();
                matchesCategory = badge.contains("SOSIALISASI") || badge.contains("EDUKASI") 
                        || badge.contains("PENCEGAHAN") || badge.contains("KAMPUS");
            }

            boolean matchesSearch = true;
            if (!currentSearchQuery.isEmpty()) {
                String queryLower = currentSearchQuery.toLowerCase();
                String titleLower = item.getTitle().toLowerCase();
                String badgeLower = item.getCategoryBadge().toLowerCase();
                String authorLower = item.getAuthorAndDate().toLowerCase();

                matchesSearch = titleLower.contains(queryLower) 
                        || badgeLower.contains(queryLower) 
                        || authorLower.contains(queryLower);
            }

            if (matchesCategory && matchesSearch) {
                filteredNewsList.add(item);
            }
        }

        if (adapter != null) {
            adapter.updateList(filteredNewsList);
        }

        if (llEmptyNews != null && rvNews != null) {
            if (filteredNewsList.isEmpty()) {
                llEmptyNews.setVisibility(View.VISIBLE);
                rvNews.setVisibility(View.GONE);
            } else {
                llEmptyNews.setVisibility(View.GONE);
                rvNews.setVisibility(View.VISIBLE);
            }
        }
    }

    private void showKeyboard(View view) {
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.showSoftInput(view, InputMethodManager.SHOW_IMPLICIT);
        }
    }

    private void hideKeyboard() {
        View view = getCurrentFocus();
        if (view != null) {
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
            }
        }
    }
}
