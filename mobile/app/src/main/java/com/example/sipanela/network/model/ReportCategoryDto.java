package com.example.sipanela.network.model;

import com.google.gson.annotations.SerializedName;

public class ReportCategoryDto {
    @SerializedName("id_jenis")
    private int idJenis;

    @SerializedName("nama_jenis")
    private String namaJenis;

    @SerializedName("deskripsi")
    private String deskripsi;

    public int getIdJenis() {
        return idJenis;
    }

    public String getNamaJenis() {
        return namaJenis;
    }

    public String getDeskripsi() {
        return deskripsi;
    }
}
