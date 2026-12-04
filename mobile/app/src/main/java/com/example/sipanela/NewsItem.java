package com.example.sipanela;

public class NewsItem {
    private final int articleId;
    private final String categoryBadge;
    private final int imageResId;
    private final String imageUrl;
    private final String title;
    private final String authorAndDate;

    public NewsItem(String categoryBadge, int imageResId, String title, String authorAndDate) {
        this(0, categoryBadge, imageResId, null, title, authorAndDate);
    }

    public NewsItem(int articleId, String categoryBadge, int imageResId, String imageUrl, String title, String authorAndDate) {
        this.articleId = articleId;
        this.categoryBadge = categoryBadge;
        this.imageResId = imageResId;
        this.imageUrl = imageUrl;
        this.title = title;
        this.authorAndDate = authorAndDate;
    }

    public int getArticleId() { return articleId; }
    public String getCategoryBadge() { return categoryBadge; }
    public int getImageResId() { return imageResId; }
    public String getImageUrl() { return imageUrl; }
    public String getTitle() { return title; }
    public String getAuthorAndDate() { return authorAndDate; }
}
