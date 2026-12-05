package com.eurocoin.gymtraker;

import android.content.Context;

import androidx.annotation.NonNull;

import com.eurocoin.gymtraker.api.ApiClient;
import com.eurocoin.gymtraker.api.ApiService;
import com.eurocoin.gymtraker.api.AuthResponse;
import com.eurocoin.gymtraker.api.LoginRequest;
import com.eurocoin.gymtraker.api.RegisterRequest;

import java.io.IOException;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AuthRepository {

    public interface LoginCallback {
        void onSuccess();

        void onInvalidCredentials();

        void onError();
    }

    public interface RegisterCallback {
        void onSuccess();

        void onUsernameTaken();

        void onWeakPassword(String message);

        void onError();
    }

    public interface DeleteCallback {
        void onSuccess();

        void onError();
    }

    public interface VerifyCallback {
        void onValid();

        void onInvalid();

        void onNetworkError();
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

    public void register(String username, String password, String passwordConfirm,
                         RegisterCallback callback) {
        apiService.register(new RegisterRequest(username, password, passwordConfirm))
                .enqueue(new Callback<AuthResponse>() {
                    @Override
                    public void onResponse(@NonNull Call<AuthResponse> call, @NonNull Response<AuthResponse> response) {
                        AuthResponse body = response.body();
                        if (response.isSuccessful() && body != null && body.getSessionToken() != null) {
                            sessionManager.saveSession(body.getUsername(), body.getSessionToken());
                            callback.onSuccess();
                        } else if (response.code() == 400) {
                            String raw = readErrorBody(response);
                            if (raw.contains("\"username\"")) {
                                callback.onUsernameTaken();
                            } else if (raw.contains("\"password\"")) {
                                callback.onWeakPassword(extractMessage(raw));
                            } else {
                                callback.onError();
                            }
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

    public void verifySession(VerifyCallback callback) {
        String token = sessionManager.getToken();
        if (token == null) {
            callback.onInvalid();
            return;
        }

        apiService.verifyToken("Bearer " + token).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(@NonNull Call<Void> call, @NonNull Response<Void> response) {
                if (response.isSuccessful()) {
                    callback.onValid();
                } else if (response.code() == 401) {
                    sessionManager.clearSession();
                    callback.onInvalid();
                } else {
                    callback.onNetworkError();
                }
            }

            @Override
            public void onFailure(@NonNull Call<Void> call, @NonNull Throwable t) {
                callback.onNetworkError();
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

    public void deleteAccount(DeleteCallback callback) {
        String token = sessionManager.getToken();
        if (token == null) {
            callback.onError();
            return;
        }

        apiService.deleteAccount("Bearer " + token).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(@NonNull Call<Void> call, @NonNull Response<Void> response) {
                if (response.isSuccessful()) {
                    sessionManager.clearSession();
                    callback.onSuccess();
                } else {
                    callback.onError();
                }
            }

            @Override
            public void onFailure(@NonNull Call<Void> call, @NonNull Throwable t) {
                callback.onError();
            }
        });
    }

    public boolean isLoggedIn() {
        return sessionManager.isLoggedIn();
    }

    public String getUsername() {
        return sessionManager.getUsername();
    }

    private String readErrorBody(Response<?> response) {
        if (response.errorBody() == null) {
            return "";
        }
        try {
            return response.errorBody().string();
        } catch (IOException e) {
            return "";
        }
    }

    private String extractMessage(String raw) {
        int start = raw.indexOf('[');
        if (start < 0) {
            return raw;
        }
        int end = raw.indexOf(']', start);
        if (end < 0) {
            return raw;
        }
        String inner = raw.substring(start + 1, end).replace("\"", "").trim();
        return inner.isEmpty() ? raw : inner;
    }
}