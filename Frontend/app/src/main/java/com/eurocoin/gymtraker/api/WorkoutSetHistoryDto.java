package com.eurocoin.gymtraker.api;

import com.google.gson.annotations.SerializedName;

public class WorkoutSetHistoryDto {

    private int id;

    @SerializedName("exercise_name")
    private String exerciseName;

    private String date;

    @SerializedName("set_number")
    private int setNumber;

    private String weight;
    private int reps;

    public int getId() {
        return id;
    }

    public String getExerciseName() {
        return exerciseName;
    }

    public String getDate() {
        return date;
    }

    public int getSetNumber() {
        return setNumber;
    }

    public String getWeight() {
        return weight;
    }

    public int getReps() {
        return reps;
    }
}