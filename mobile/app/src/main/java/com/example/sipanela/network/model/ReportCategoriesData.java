package com.example.sipanela.network.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class ReportCategoriesData {
    @SerializedName("categories")
    private List<String> categories;

    public List<String> getCategories() {
        return categories;
    }
}
