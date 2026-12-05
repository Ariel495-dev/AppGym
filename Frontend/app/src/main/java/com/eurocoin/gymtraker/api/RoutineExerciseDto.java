package com.eurocoin.gymtraker.api;

import com.google.gson.annotations.SerializedName;

public class RoutineExerciseDto {

    private int id;
    private String name;
    private int order;

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getOrder() {
        return order;
    }
}