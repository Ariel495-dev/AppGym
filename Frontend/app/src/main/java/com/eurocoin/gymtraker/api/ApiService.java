package com.eurocoin.gymtraker.api;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;

public interface ApiService {

    @POST("login/")
    Call<AuthResponse> login(@Body LoginRequest request);

    @POST("register/")
    Call<AuthResponse> register(@Body RegisterRequest request);

    @GET("verify/")
    Call<Void> verifyToken(@Header("Authorization") String authorization);

    @POST("logout/")
    Call<Void> logout(@Header("Authorization") String authorization);

    @DELETE("delete/")
    Call<Void> deleteAccount(@Header("Authorization") String authorization);
}