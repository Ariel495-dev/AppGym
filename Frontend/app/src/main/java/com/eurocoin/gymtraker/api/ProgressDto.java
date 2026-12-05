package com.eurocoin.gymtraker.api;

import com.google.gson.annotations.SerializedName;

public class ProgressDto {
    @SerializedName("exercise_name")
    private String exerciseName;

    private String date;

    private float performance;

    public String getExerciseName() { return exerciseName; }
    public String getDate() { return date; }
    public float getPerformance() { return performance; }
}