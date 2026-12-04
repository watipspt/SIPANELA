package com.example.sipanela.network.model;

import com.google.gson.annotations.SerializedName;

public class UserData {
    @SerializedName("user")
    private UserDto user;

    public UserDto getUser() {
        return user;
    }
}
