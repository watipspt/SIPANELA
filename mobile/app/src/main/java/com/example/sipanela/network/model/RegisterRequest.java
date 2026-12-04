package com.example.sipanela.network.model;

import com.google.gson.annotations.SerializedName;

public class RegisterRequest {
    @SerializedName("name")
    private final String name;

    @SerializedName("username")
    private final String username;

    @SerializedName("email")
    private final String email;

    @SerializedName("no_hp")
    private final String noHp;

    @SerializedName("password")
    private final String password;

    public RegisterRequest(String name, String username, String email, String noHp, String password) {
        this.name = name;
        this.username = username;
        this.email = email;
        this.noHp = noHp;
        this.password = password;
    }

    public String getName() {
        return name;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getNoHp() {
        return noHp;
    }
}
