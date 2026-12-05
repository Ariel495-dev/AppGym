package com.eurocoin.gymtraker;

import android.content.Context;

import androidx.annotation.NonNull;

import com.eurocoin.gymtraker.api.ApiClient;
import com.eurocoin.gymtraker.api.ApiService;
import com.eurocoin.gymtraker.api.AuthResponse;
import com.eurocoin.gymtraker.api.LoginRequest;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AuthRepository {

    public interface LoginCallback {
        void onSuccess();

        void onInvalidCredentials();

        void onError();
    }

    private final SessionManager sessionManager;
    private final ApiService apiService;

    public AuthRepository(Context context) {
        this.sessionManager = new SessionManager(context);
        this.apiService = ApiClient.getApiService();
    }

    public void login(String username, String password, LoginCallback callback) {
        apiService.login(new LoginRequest(username, password)).enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(@NonNull Call<AuthResponse> call, @NonNull Response<AuthResponse> response) {
                AuthResponse body = response.body();
                if (response.isSuccessful() && body != null && body.getSessionToken() != null) {
                    sessionManager.saveSession(body.getUsername(), body.getSessionToken());
                    callback.onSuccess();
                } else if (response.code() == 401) {
                    callback.onInvalidCredentials();
                } else {
                    callback.onError();
                }
            }

            @Override
            public void onFailure(@NonNull Call<AuthResponse> call, @NonNull Throwable t) {
                callback.onError();
            }
        });
    }

    public void logout() {
        String token = sessionManager.getToken();
        sessionManager.clearSession();

        if (token == null) {
            return;
        }

        apiService.logout("Bearer " + token).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(@NonNull Call<Void> call, @NonNull Response<Void> response) {
            }

            @Override
            public void onFailure(@NonNull Call<Void> call, @NonNull Throwable t) {
            }
        });
    }

    public boolean isLoggedIn() {
        return sessionManager.isLoggedIn();
    }

    public String getUsername() {
        return sessionManager.getUsername();
    }
}