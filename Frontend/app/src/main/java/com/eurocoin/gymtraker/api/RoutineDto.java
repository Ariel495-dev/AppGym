package com.eurocoin.gymtraker.api;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class RoutineDto {

    private int id;
    private String name;

    @SerializedName("created_at")
    private String createdAt;

    private List<RoutineExerciseDto> exercises;

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public List<RoutineExerciseDto> getExercises() {
        return exercises;
    }
}