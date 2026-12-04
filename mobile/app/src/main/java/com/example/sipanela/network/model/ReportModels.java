package com.example.sipanela.network.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public final class ReportModels {

    private ReportModels() {
    }

    public static class CreateReportData {
        @SerializedName("report")
        private CreatedReportDto report;

        public CreatedReportDto getReport() {
            return report;
        }
    }

    public static class CreatedReportDto {
        @SerializedName("id_laporan")
        private int idLaporan;

        @SerializedName("status")
        private String status;

        @SerializedName("tanggal_laporan")
        private String tanggalLaporan;

        public int getIdLaporan() {
            return idLaporan;
        }

        public String getStatus() {
            return status;
        }

        public String getTanggalLaporan() {
            return tanggalLaporan;
        }
    }

    public static class MyReportsData {
        @SerializedName("summary")
        private ReportSummaryDto summary;

        @SerializedName("reports")
        private List<ReportListItemDto> reports;

        @SerializedName("report")
        private ReportDetailDto report;

        public ReportSummaryDto getSummary() {
            return summary;
        }

        public List<ReportListItemDto> getReports() {
            return reports;
        }

        public ReportDetailDto getReport() {
            return report;
        }
    }

    public static class ReportSummaryDto {
        @SerializedName("total")
        private int total;

        @SerializedName("in_process")
        private int inProcess;

        @SerializedName("completed")
        private int completed;

        public int getTotal() {
            return total;
        }

        public int getInProcess() {
            return inProcess;
        }

        public int getCompleted() {
            return completed;
        }
    }

    public static class ReportListItemDto {
        @SerializedName("id_laporan")
        private int idLaporan;

        @SerializedName("idTiket")
        private String idTiket;

        @SerializedName("kategori")
        private String kategori;

        @SerializedName("status")
        private String status;

        @SerializedName("tanggal_laporan")
        private String tanggalLaporan;

        public int getIdLaporan() {
            return idLaporan;
        }

        public String getIdTiket() {
            return idTiket;
        }

        public String getKategori() {
            return kategori;
        }

        public String getStatus() {
            return status;
        }

        public String getTanggalLaporan() {
            return tanggalLaporan;
        }
    }

    public static class ReportDetailDto {
        @SerializedName("id_laporan")
        private int idLaporan;

        @SerializedName("idTiket")
        private String idTiket;

        @SerializedName("kategori")
        private String kategori;

        @SerializedName("deskripsi_kejadian")
        private String deskripsiKejadian;

        @SerializedName("nama_tempat")
        private String namaTempat;

        @SerializedName("detail_tempat")
        private String detailTempat;

        @SerializedName("waktu_kejadian")
        private String waktuKejadian;

        @SerializedName("status")
        private String status;

        @SerializedName("tanggal_laporan")
        private String tanggalLaporan;

        @SerializedName("catatan_penanganan")
        private String catatanPenanganan;

        @SerializedName("hasil_akhir")
        private String hasilAkhir;

        @SerializedName("petugas")
        private String petugas;

        @SerializedName("bukti_pendukung_count")
        private int buktiPendukungCount;

        @SerializedName("bukti_pendukung")
        private List<EvidenceDto> buktiPendukung;

        public int getIdLaporan() {
            return idLaporan;
        }

        public String getIdTiket() {
            return idTiket;
        }

        public String getKategori() {
            return kategori;
        }

        public String getDeskripsiKejadian() {
            return deskripsiKejadian;
        }

        public String getNamaTempat() {
            return namaTempat;
        }

        public String getDetailTempat() {
            return detailTempat;
        }

        public String getWaktuKejadian() {
            return waktuKejadian;
        }

        public String getStatus() {
            return status;
        }

        public String getTanggalLaporan() {
            return tanggalLaporan;
        }

        public String getCatatanPenanganan() {
            return catatanPenanganan;
        }

        public String getHasilAkhir() {
            return hasilAkhir;
        }

        public String getPetugas() {
            return petugas;
        }

        public int getBuktiPendukungCount() {
            return buktiPendukungCount;
        }

        public List<EvidenceDto> getBuktiPendukung() {
            return buktiPendukung;
        }
    }

    public static class EvidenceDto {
        @SerializedName("id_bukti")
        private int idBukti;

        public int getIdBukti() {
            return idBukti;
        }
    }
}
