package com.example.sipanela.network.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public final class ArticleModels {

    private ArticleModels() {
    }

    public static class ArticlesData {
        @SerializedName("articles")
        private List<ArticleDto> articles;

        public List<ArticleDto> getArticles() {
            return articles;
        }
    }

    public static class ArticleDetailData {
        @SerializedName("article")
        private ArticleDto article;

        public ArticleDto getArticle() {
            return article;
        }
    }

    public static class ArticleDto {
        @SerializedName("id_artikel")
        private int idArtikel;

        @SerializedName("judul")
        private String judul;

        @SerializedName("kategori")
        private String kategori;

        @SerializedName("penulis")
        private String penulis;

        @SerializedName("deskripsi")
        private String deskripsi;

        @SerializedName("tanggal_upload")
        private String tanggalUpload;

        @SerializedName("image_url")
        private String imageUrl;

        public int getIdArtikel() {
            return idArtikel;
        }

        public String getJudul() {
            return judul;
        }

        public String getKategori() {
            return kategori;
        }

        public String getPenulis() {
            return penulis;
        }

        public String getDeskripsi() {
            return deskripsi;
        }

        public String getTanggalUpload() {
            return tanggalUpload;
        }

        public String getImageUrl() {
            return imageUrl;
        }
    }
}
