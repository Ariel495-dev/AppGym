package com.eurocoin.gymtraker.api;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class CreateSessionRequest {

    private final int routine;

    @SerializedName("date")
    private final String date;

    private final List<SetItem> sets;

    public CreateSessionRequest(int routine, String date, List<SetItem> sets) {
        this.routine = routine;
        this.date = date;
        this.sets = sets;
    }

    public static class SetItem {

        @SerializedName("exercise_id")
        private final int exerciseId;

        @SerializedName("set_number")
        private final int setNumber;

        private final String weight;
        private final int reps;

        public SetItem(int exerciseId, int setNumber, String weight, int reps) {
            this.exerciseId = exerciseId;
            this.setNumber = setNumber;
            this.weight = weight;
            this.reps = reps;
        }

        // --- GETTERS AÑADIDOS ---
        public int getExerciseId() {
            return exerciseId;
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
}