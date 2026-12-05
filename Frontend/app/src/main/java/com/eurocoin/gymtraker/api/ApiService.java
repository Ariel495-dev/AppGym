package com.eurocoin.gymtraker.api;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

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

    @GET("routines/")
    Call<List<RoutineDto>> getRoutines(@Header("Authorization") String authorization);

    @POST("routines/")
    Call<RoutineDto> createRoutine(@Header("Authorization") String authorization,
                                   @Body CreateRoutineRequest request);

    @PUT("routines/{id}/")
    Call<RoutineDto> updateRoutine(@Header("Authorization") String authorization,
                                   @Path("id") int routineId,
                                   @Body CreateRoutineRequest request);

    @DELETE("routines/{id}/")
    Call<Void> deleteRoutine(@Header("Authorization") String authorization,
                             @Path("id") int routineId);

    @GET("routines/{id}/history/")
    Call<List<WorkoutSetHistoryDto>> getRoutineHistory(@Header("Authorization") String authorization,
                                                       @Path("id") int routineId);

    @GET("routines/{id}/progress/")
    Call<List<ProgressDto>> getRoutineProgress(@Header("Authorization") String authorization,
                                               @Path("id") int routineId);

    @POST("sessions/create/")
    Call<Void> createSession(@Header("Authorization") String authorization,
                             @Body CreateSessionRequest request);
}