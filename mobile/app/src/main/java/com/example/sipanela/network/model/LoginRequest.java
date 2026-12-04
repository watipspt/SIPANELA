package com.example.sipanela.network.model;

import com.google.gson.annotations.SerializedName;

public class LoginRequest {
    @SerializedName("username")
    private final String username;

    @SerializedName("password")
    private final String password;

    @SerializedName("device_name")
    private final String deviceName;

    public LoginRequest(String username, String password, String deviceName) {
        this.username = username;
        this.password = password;
        this.deviceName = deviceName;
    }

    public String getUsername() {
        return username;
    }

    public String getDeviceName() {
        return deviceName;
    }
}
