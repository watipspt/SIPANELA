package com.example.sipanela.network.model;

import com.google.gson.annotations.SerializedName;

public class LoginData {
    @SerializedName("token")
    private String token;

    @SerializedName("token_type")
    private String tokenType;

    @SerializedName("user")
    private UserDto user;

    public String getToken() {
        return token;
    }

    public String getTokenType() {
        return tokenType;
    }

    public UserDto getUser() {
        return user;
    }
}
