package com.example.sipanela.network.model;

import com.google.gson.annotations.SerializedName;

public class UserDto {
    @SerializedName("id_users")
    private int idUsers;

    @SerializedName("name")
    private String name;

    @SerializedName("jabatan")
    private String jabatan;

    @SerializedName("username")
    private String username;

    @SerializedName("email")
    private String email;

    @SerializedName("no_hp")
    private String noHp;

    @SerializedName("role")
    private String role;

    @SerializedName("created_at")
    private String createdAt;

    public UserDto() {
    }

    public UserDto(int idUsers, String name, String jabatan, String username, String email, String noHp, String role) {
        this.idUsers = idUsers;
        this.name = name;
        this.jabatan = jabatan;
        this.username = username;
        this.email = email;
        this.noHp = noHp;
        this.role = role;
    }

    public int getIdUsers() {
        return idUsers;
    }

    public String getName() {
        return name;
    }

    public String getJabatan() {
        return jabatan;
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

    public String getRole() {
        return role;
    }

    public String getCreatedAt() {
        return createdAt;
    }
}
