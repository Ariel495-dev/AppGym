package com.eurocoin.gymtraker;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.eurocoin.gymtraker.api.CreateSessionRequest;
import com.eurocoin.gymtraker.api.RoutineDto;
import com.eurocoin.gymtraker.api.RoutineExerciseDto;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DoRoutineFragment extends Fragment {

    private static final String ARG_ID = "routine_id";
    private static final String ARG_NAME = "routine_name";
    private static final String ARG_EX_IDS = "exercise_ids";
    private static final String ARG_EX_NAMES = "exercise_names";

    private RoutineRepository routineRepository;
    private int routineId;
    private String routineName;
    private int[] exerciseIds;
    private String[] exerciseNames;
    private String selectedDate;
    private final List<CreateSessionRequest.SetItem> sets = new ArrayList<>();
    private final Map<Integer, Integer> countByExercise = new HashMap<>();
    private TextView textDate;
    private TextView textSets;
    private boolean saving = false;

    public static DoRoutineFragment newInstance(RoutineDto routine) {
        DoRoutineFragment f = new DoRoutineFragment();
        Bundle b = new Bundle();
        b.putInt(ARG_ID, routine.getId());
        b.putString(ARG_NAME, routine.getName());
        List<RoutineExerciseDto> exs = routine.getExercises();
        int[] ids = new int[exs.size()];
        String[] names = new String[exs.size()];
        for (int i = 0; i < exs.size(); i++) {
            ids[i] = exs.get(i).getId();
            names[i] = exs.get(i).getName();
        }
        b.putIntArray(ARG_EX_IDS, ids);
        b.putStringArray(ARG_EX_NAMES, names);
        f.setArguments(b);
        return f;
    }

    public DoRoutineFragment() {
        super(R.layout.fragment_do_routine);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        Bundle args = requireArguments();
        routineId = args.getInt(ARG_ID);
        routineName = args.getString(ARG_NAME, "");
        exerciseIds = args.getIntArray(ARG_EX_IDS);
        exerciseNames = args.getStringArray(ARG_EX_NAMES);

        routineRepository = new RoutineRepository(requireContext());

        TextView textTitle = view.findViewById(R.id.textRoutineTitle);
        textDate = view.findViewById(R.id.textDate);
        textSets = view.findViewById(R.id.textSets);
        Button buttonPickDate = view.findViewById(R.id.buttonPickDate);
        Button buttonAddSet = view.findViewById(R.id.buttonAddSet);
        Button buttonSave = view.findViewById(R.id.buttonSaveSession);
        Button buttonHistory = view.findViewById(R.id.buttonHistory);
        Button buttonBack = view.findViewById(R.id.buttonBack);

        textTitle.setText(routineName);

        Calendar today = Calendar.getInstance();
        selectedDate = String.format("%04d-%02d-%02d",
                today.get(Calendar.YEAR),
                today.get(Calendar.MONTH) + 1,
                today.get(Calendar.DAY_OF_MONTH));
        textDate.setText(getString(R.string.date_label, selectedDate));

        buttonPickDate.setOnClickListener(v -> showDatePicker());
        buttonAddSet.setOnClickListener(v -> showExerciseChooser());
        buttonSave.setOnClickListener(v -> attemptSave());
        buttonHistory.setOnClickListener(v -> showCurrentRoutineHistory());
        buttonBack.setOnClickListener(v ->
                ((GymTracker) requireActivity()).showRoutineList());

        updateSetsLabel();
    }

    // --- NUEVO MÉTODO PARA VER EL HISTORIAL ACTUAL ---
    private void showCurrentRoutineHistory() {
        if (sets.isEmpty()) {
            Toast.makeText(requireContext(), "Aún no has añadido ninguna serie a esta rutina", Toast.LENGTH_SHORT).show();
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Fecha: ").append(selectedDate).append("\n\n");

        // Agrupar las series que se han añadido en esta sesión
        Map<String, List<CreateSessionRequest.SetItem>> setsByExercise = new HashMap<>();
        for (CreateSessionRequest.SetItem item : sets) {
            // Buscar el nombre del ejercicio a partir del ID
            String exName = "Ejercicio desconocido";
            for (int i = 0; i < exerciseIds.length; i++) {
                if (exerciseIds[i] == item.getExerciseId()) {
                    exName = exerciseNames[i];
                    break;
                }
            }
            if (!setsByExercise.containsKey(exName)) {
                setsByExercise.put(exName, new ArrayList<>());
            }
            setsByExercise.get(exName).add(item);
        }

        // Construir el texto
        for (Map.Entry<String, List<CreateSessionRequest.SetItem>> entry : setsByExercise.entrySet()) {
            sb.append("🏋️ ").append(entry.getKey()).append(":\n");
            for (CreateSessionRequest.SetItem item : entry.getValue()) {
                sb.append("  Serie ").append(item.getSetNumber())
                        .append(": ").append(item.getWeight()).append(" kg x ")
                        .append(item.getReps()).append(" reps\n");
            }
            sb.append("\n");
        }

        new AlertDialog.Builder(requireContext())
                .setTitle("Resumen actual: " + routineName)
                .setMessage(sb.toString().trim())
                .setPositiveButton("Cerrar", null)
                .show();
    }

    private void showDatePicker() {
        Calendar c = Calendar.getInstance();
        new DatePickerDialog(requireContext(), (view, year, month, day) -> {
            selectedDate = String.format("%04d-%02d-%02d", year, month + 1, day);
            textDate.setText(getString(R.string.date_label, selectedDate));
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void showExerciseChooser() {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.dialog_choose_exercise)
                .setItems(exerciseNames, (dialog, which) ->
                        showSetDialog(exerciseIds[which], exerciseNames[which]))
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void showSetDialog(int exerciseId, String exerciseName) {
        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(32, 16, 32, 0);

        TextInputEditText weightInput = new TextInputEditText(requireContext());
        weightInput.setHint(getString(R.string.hint_weight));
        weightInput.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        layout.addView(weightInput);

        TextInputEditText repsInput = new TextInputEditText(requireContext());
        repsInput.setHint(getString(R.string.hint_reps));
        repsInput.setInputType(InputType.TYPE_CLASS_NUMBER);
        layout.addView(repsInput);

        new AlertDialog.Builder(requireContext())
                .setTitle(exerciseName)
                .setView(layout)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.dialog_add, (dialog, which) -> {
                    String weightStr = weightInput.getText() == null
                            ? "" : weightInput.getText().toString().trim();
                    String repsStr = repsInput.getText() == null
                            ? "" : repsInput.getText().toString().trim();
                    if (weightStr.isEmpty() || repsStr.isEmpty()) {
                        Toast.makeText(requireContext(), R.string.invalid_set, Toast.LENGTH_SHORT).show();
                        return;
                    }
                    Integer prev = countByExercise.get(exerciseId);
                    int next = prev == null ? 1 : prev + 1;
                    countByExercise.put(exerciseId, next);
                    sets.add(new CreateSessionRequest.SetItem(
                            exerciseId, next, weightStr, Integer.parseInt(repsStr)));
                    updateSetsLabel();
                })
                .show();
    }

    private void updateSetsLabel() {
        textSets.setText(getString(R.string.sets_count, sets.size()));
    }

    private void attemptSave() {
        if (saving) return;
        if (sets.isEmpty()) {
            Toast.makeText(requireContext(), R.string.session_empty, Toast.LENGTH_SHORT).show();
            return;
        }
        saving = true;
        routineRepository.createSession(routineId, selectedDate, sets,
                new RoutineRepository.SimpleCallback() {
                    @Override
                    public void onSuccess() {
                        saving = false;
                        if (!isAdded()) return;
                        Toast.makeText(requireContext(), R.string.session_saved, Toast.LENGTH_SHORT).show();
                        ((GymTracker) requireActivity()).showRoutineList();
                    }

                    @Override
                    public void onError() {
                        saving = false;
                        if (!isAdded()) return;
                        Toast.makeText(requireContext(), R.string.session_save_error, Toast.LENGTH_SHORT).show();
                    }
                });
    }
}