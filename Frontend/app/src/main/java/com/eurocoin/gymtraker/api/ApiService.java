package com.eurocoin.gymtraker.api;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Header;
import retrofit2.http.POST;

public interface ApiService {

    @POST("login/")
    Call<AuthResponse> login(@Body LoginRequest request);

    @POST("logout/")
    Call<Void> logout(@Header("Authorization") String authorization);
}