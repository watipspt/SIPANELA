package com.example.sipanela.network.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public final class SurveyModels {

    private SurveyModels() {
    }

    public static class SurveysData {
        @SerializedName("surveys")
        private List<SurveyRowDto> surveys;

        public List<SurveyRowDto> getSurveys() {
            return surveys;
        }
    }

    public static class SurveyRowDto {
        @SerializedName("id_laporan")
        private int idLaporan;

        @SerializedName("idTiket")
        private String idTiket;

        @SerializedName("pelapor")
        private String pelapor;

        @SerializedName("kategori")
        private String kategori;

        @SerializedName("tanggal")
        private String tanggal;

        @SerializedName("sudahDiisi")
        private boolean sudahDiisi;

        @SerializedName("canSubmit")
        private boolean canSubmit;

        public int getIdLaporan() {
            return idLaporan;
        }

        public String getIdTiket() {
            return idTiket;
        }

        public String getPelapor() {
            return pelapor;
        }

        public String getKategori() {
            return kategori;
        }

        public String getTanggal() {
            return tanggal;
        }

        public boolean isSudahDiisi() {
            return sudahDiisi;
        }

        public boolean isCanSubmit() {
            return canSubmit;
        }
    }

    public static class SurveyDetailData {
        @SerializedName("report")
        private SurveyRowDto report;

        @SerializedName("survey")
        private SurveyAnswerDto survey;

        @SerializedName("can_submit")
        private boolean canSubmit;

        public SurveyRowDto getReport() {
            return report;
        }

        public SurveyAnswerDto getSurvey() {
            return survey;
        }

        public boolean isCanSubmit() {
            return canSubmit;
        }
    }

    public static class SurveyAnswerDto {
        @SerializedName("ratings")
        private List<Integer> ratings;

        @SerializedName("tanggal_pengisian")
        private String tanggalPengisian;

        public List<Integer> getRatings() {
            return ratings;
        }

        public String getTanggalPengisian() {
            return tanggalPengisian;
        }
    }

    public static class SubmitSurveyRequest {
        @SerializedName("ratings")
        private final List<Integer> ratings;

        public SubmitSurveyRequest(List<Integer> ratings) {
            this.ratings = ratings;
        }
    }
}
