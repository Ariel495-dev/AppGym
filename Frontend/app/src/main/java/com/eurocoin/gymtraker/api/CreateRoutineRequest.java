package com.eurocoin.gymtraker.api;

import java.util.List;

public class CreateRoutineRequest {

    private final String name;
    private final List<ExerciseName> exercises;

    public CreateRoutineRequest(String name, List<ExerciseName> exercises) {
        this.name = name;
        this.exercises = exercises;
    }

    public String getName() {
        return name;
    }

    public List<ExerciseName> getExercises() {
        return exercises;
    }

    public static class ExerciseName {
        private final String name;

        public ExerciseName(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }
    }
}