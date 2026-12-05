package com.eurocoin.gymtraker;

import android.content.Context;

import androidx.annotation.NonNull;

import com.eurocoin.gymtraker.api.ApiClient;
import com.eurocoin.gymtraker.api.ApiService;
import com.eurocoin.gymtraker.api.CreateRoutineRequest;
import com.eurocoin.gymtraker.api.CreateSessionRequest;
import com.eurocoin.gymtraker.api.ProgressDto;
import com.eurocoin.gymtraker.api.RoutineDto;
import com.eurocoin.gymtraker.api.WorkoutSetHistoryDto;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RoutineRepository {

    public interface RoutinesCallback {
        void onSuccess(List<RoutineDto> routines);
        void onError();
    }

    public interface CreateRoutineCallback {
        void onSuccess(RoutineDto routine);
        void onError();
    }

    public interface SimpleCallback {
        void onSuccess();
        void onError();
    }

    public interface HistoryCallback {
        void onSuccess(List<WorkoutSetHistoryDto> history);
        void onError();
    }

    public interface ProgressCallback {
        void onSuccess(List<ProgressDto> progress);
        void onError();
    }

    private final SessionManager sessionManager;
    private final ApiService apiService;

    public RoutineRepository(Context context) {
        this.sessionManager = new SessionManager(context);
        this.apiService = ApiClient.getApiService();
    }

    private String bearer() {
        String token = sessionManager.getToken();
        return token == null ? "" : "Bearer " + token;
    }

    public void listRoutines(RoutinesCallback callback) {
        apiService.getRoutines(bearer()).enqueue(new Callback<List<RoutineDto>>() {
            @Override
            public void onResponse(@NonNull Call<List<RoutineDto>> call, @NonNull Response<List<RoutineDto>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError();
                }
            }
            @Override
            public void onFailure(@NonNull Call<List<RoutineDto>> call, @NonNull Throwable t) {
                callback.onError();
            }
        });
    }

    public void createRoutine(String name, List<String> exerciseNames, CreateRoutineCallback callback) {
        java.util.List<CreateRoutineRequest.ExerciseName> items = new java.util.ArrayList<>();
        for (String n : exerciseNames) {
            items.add(new CreateRoutineRequest.ExerciseName(n));
        }
        CreateRoutineRequest request = new CreateRoutineRequest(name, items);

        apiService.createRoutine(bearer(), request).enqueue(new Callback<RoutineDto>() {
            @Override
            public void onResponse(@NonNull Call<RoutineDto> call, @NonNull Response<RoutineDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError();
                }
            }
            @Override
            public void onFailure(@NonNull Call<RoutineDto> call, @NonNull Throwable t) {
                callback.onError();
            }
        });
    }

    public void updateRoutine(int routineId, String name, List<String> exerciseNames, CreateRoutineCallback callback) {
        java.util.List<CreateRoutineRequest.ExerciseName> items = new java.util.ArrayList<>();
        for (String n : exerciseNames) {
            items.add(new CreateRoutineRequest.ExerciseName(n));
        }
        CreateRoutineRequest request = new CreateRoutineRequest(name, items);

        apiService.updateRoutine(bearer(), routineId, request).enqueue(new Callback<RoutineDto>() {
            @Override
            public void onResponse(@NonNull Call<RoutineDto> call, @NonNull Response<RoutineDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError();
                }
            }
            @Override
            public void onFailure(@NonNull Call<RoutineDto> call, @NonNull Throwable t) {
                callback.onError();
            }
        });
    }

    public void deleteRoutine(int routineId, SimpleCallback callback) {
        apiService.deleteRoutine(bearer(), routineId).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(@NonNull Call<Void> call, @NonNull Response<Void> response) {
                if (response.isSuccessful()) {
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

    public void createSession(int routineId, String date, List<CreateSessionRequest.SetItem> sets, SimpleCallback callback) {
        CreateSessionRequest request = new CreateSessionRequest(routineId, date, sets);
        apiService.createSession(bearer(), request).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(@NonNull Call<Void> call, @NonNull Response<Void> response) {
                if (response.isSuccessful()) {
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

    public void getHistory(int routineId, HistoryCallback callback) {
        apiService.getRoutineHistory(bearer(), routineId).enqueue(new Callback<List<WorkoutSetHistoryDto>>() {
            @Override
            public void onResponse(@NonNull Call<List<WorkoutSetHistoryDto>> call, @NonNull Response<List<WorkoutSetHistoryDto>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError();
                }
            }
            @Override
            public void onFailure(@NonNull Call<List<WorkoutSetHistoryDto>> call, @NonNull Throwable t) {
                callback.onError();
            }
        });
    }

    public void getProgress(int routineId, ProgressCallback callback) {
        apiService.getRoutineProgress(bearer(), routineId).enqueue(new Callback<List<ProgressDto>>() {
            @Override
            public void onResponse(@NonNull Call<List<ProgressDto>> call, @NonNull Response<List<ProgressDto>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError();
                }
            }
            @Override
            public void onFailure(@NonNull Call<List<ProgressDto>> call, @NonNull Throwable t) {
                callback.onError();
            }
        });
    }
}