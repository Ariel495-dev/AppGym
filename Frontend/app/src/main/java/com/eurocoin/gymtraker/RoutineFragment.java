package com.eurocoin.gymtraker;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.eurocoin.gymtraker.api.Exercise;
import com.eurocoin.gymtraker.api.RoutineDto;
import com.eurocoin.gymtraker.api.RoutineExerciseDto;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

public class RoutineFragment extends Fragment {

    private final List<Exercise> exercises = new ArrayList<>();
    private ExerciseAdapter adapter;
    private RoutineRepository routineRepository;
    private String routineName = "";
    private int editRoutineId = -1; // -1 significa que es nueva
    private boolean saving = false;

    public RoutineFragment() {
        super(R.layout.fragment_routine);
    }

    public static RoutineFragment newInstanceForEdit(RoutineDto routine) {
        RoutineFragment fragment = new RoutineFragment();
        Bundle args = new Bundle();
        args.putInt("edit_id", routine.getId());
        args.putString("edit_name", routine.getName());
        List<String> exNames = new ArrayList<>();
        for (RoutineExerciseDto ex : routine.getExercises()) {
            exNames.add(ex.getName());
        }
        args.putStringArrayList("edit_exercises", (ArrayList<String>) exNames);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        routineRepository = new RoutineRepository(requireContext());

        if (getArguments() != null) {
            editRoutineId = getArguments().getInt("edit_id", -1);
            routineName = getArguments().getString("edit_name", "");
            ArrayList<String> exNames = getArguments().getStringArrayList("edit_exercises");
            if (exNames != null) {
                for (String n : exNames) {
                    exercises.add(new Exercise(n));
                }
            }
        }

        Button buttonBack = view.findViewById(R.id.buttonBack);
        Button buttonAddExercise = view.findViewById(R.id.buttonAddExercise);
        Button buttonSaveRoutine = view.findViewById(R.id.buttonSaveRoutine);
        RecyclerView recycler = view.findViewById(R.id.recyclerExercises);

        adapter = new ExerciseAdapter(exercises);
        recycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        recycler.setAdapter(adapter);

        // CAMBIO: Ahora usa goBack()
        buttonBack.setOnClickListener(v ->
                ((GymTracker) requireActivity()).goBack());

        buttonAddExercise.setOnClickListener(v -> showAddExerciseDialog());
        buttonSaveRoutine.setOnClickListener(v -> attemptSave());
    }

    private void showAddExerciseDialog() {
        TextInputEditText input = new TextInputEditText(requireContext());
        input.setHint(getString(R.string.hint_exercise_name));

        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.dialog_add_exercise_title)
                .setView(input)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.dialog_add, (dialog, which) -> {
                    String name = input.getText() == null
                            ? "" : input.getText().toString().trim();
                    if (name.isEmpty()) {
                        Toast.makeText(requireContext(),
                                R.string.exercise_name_empty, Toast.LENGTH_SHORT).show();
                        return;
                    }
                    exercises.add(new Exercise(name));
                    adapter.notifyItemInserted(exercises.size() - 1);
                })
                .show();
    }

    private void attemptSave() {
        if (saving) return;
        if (exercises.isEmpty()) {
            Toast.makeText(requireContext(), R.string.routine_empty_error, Toast.LENGTH_SHORT).show();
            return;
        }

        TextInputEditText input = new TextInputEditText(requireContext());
        input.setHint(getString(R.string.hint_routine_name));
        input.setText(routineName);

        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.dialog_save_routine_title)
                .setView(input)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.button_save_routine, (dialog, which) -> {
                    String name = input.getText() == null
                            ? "" : input.getText().toString().trim();
                    if (name.isEmpty()) {
                        Toast.makeText(requireContext(), R.string.routine_name_empty, Toast.LENGTH_SHORT).show();
                        return;
                    }
                    routineName = name;
                    saveToBackend();
                })
                .show();
    }

    private void saveToBackend() {
        saving = true;
        List<String> names = new ArrayList<>();
        for (Exercise e : exercises) {
            names.add(e.getName());
        }

        RoutineRepository.CreateRoutineCallback callback = new RoutineRepository.CreateRoutineCallback() {
            @Override
            public void onSuccess(RoutineDto routine) {
                saving = false;
                if (!isAdded()) return;
                Toast.makeText(requireContext(), getString(R.string.routine_saved, exercises.size()), Toast.LENGTH_SHORT).show();
                // CAMBIO: Vuelve a la pantalla anterior
                ((GymTracker) requireActivity()).goBack();
            }

            @Override
            public void onError() {
                saving = false;
                if (!isAdded()) return;
                Toast.makeText(requireContext(), R.string.routine_save_error, Toast.LENGTH_SHORT).show();
            }
        };

        if (editRoutineId != -1) {
            routineRepository.updateRoutine(editRoutineId, routineName, names, callback);
        } else {
            routineRepository.createRoutine(routineName, names, callback);
        }
    }
}