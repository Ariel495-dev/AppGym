package com.eurocoin.gymtraker.api;

import com.google.gson.annotations.SerializedName;

public class AuthResponse {

    private boolean success;

    @SerializedName("user_id")
    private int userId;

    private String username;

    @SerializedName("session_token")
    private String sessionToken;

    public boolean isSuccess() {
        return success;
    }

    public int getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getSessionToken() {
        return sessionToken;
    }
}