package com.example.sipanela.network.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public final class NotificationModels {

    private NotificationModels() {
    }

    public static class NotificationsData {
        @SerializedName("notifications")
        private List<NotificationDto> notifications;

        @SerializedName("unread_count")
        private int unreadCount;

        public List<NotificationDto> getNotifications() {
            return notifications;
        }

        public int getUnreadCount() {
            return unreadCount;
        }
    }

    public static class NotificationDto {
        @SerializedName("id_notifikasi")
        private int idNotifikasi;

        @SerializedName("id_laporan")
        private int idLaporan;

        @SerializedName("judul")
        private String judul;

        @SerializedName("pesan")
        private String pesan;

        @SerializedName("status_baca")
        private boolean statusBaca;

        @SerializedName("tanggal")
        private String tanggal;

        public int getIdNotifikasi() {
            return idNotifikasi;
        }

        public int getIdLaporan() {
            return idLaporan;
        }

        public String getJudul() {
            return judul;
        }

        public String getPesan() {
            return pesan;
        }

        public boolean isStatusBaca() {
            return statusBaca;
        }

        public String getTanggal() {
            return tanggal;
        }
    }
}
