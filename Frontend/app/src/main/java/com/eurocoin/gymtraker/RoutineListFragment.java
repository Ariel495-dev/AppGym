package com.eurocoin.gymtraker;

import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.eurocoin.gymtraker.api.RoutineDto;
import com.eurocoin.gymtraker.api.RoutineExerciseDto;

import java.util.List;

public class RoutineListFragment extends Fragment {

    private RoutineRepository routineRepository;
    private LinearLayout container;
    private TextView textEmpty;

    public RoutineListFragment() {
        super(R.layout.fragment_routine_list);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        routineRepository = new RoutineRepository(requireContext());

        container = view.findViewById(R.id.containerRoutines);
        textEmpty = view.findViewById(R.id.textEmpty);
        Button buttonBack = view.findViewById(R.id.buttonBack);

        buttonBack.setOnClickListener(v ->
                ((GymTracker) requireActivity()).goBack());

        loadRoutines();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (isAdded()) {
            loadRoutines();
        }
    }

    private void loadRoutines() {
        routineRepository.listRoutines(new RoutineRepository.RoutinesCallback() {
            @Override
            public void onSuccess(List<RoutineDto> routines) {
                if (!isAdded() || container == null) return;
                container.removeAllViews();
                if (routines.isEmpty()) {
                    textEmpty.setVisibility(View.VISIBLE);
                    return;
                }
                textEmpty.setVisibility(View.GONE);
                for (RoutineDto routine : routines) {
                    container.addView(buildRoutineCard(routine));
                }
            }

            @Override
            public void onError() {
                if (!isAdded()) return;
                Toast.makeText(requireContext(), R.string.routines_load_error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private View buildRoutineCard(RoutineDto routine) {
        LinearLayout card = new LinearLayout(requireContext());
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(16, 16, 16, 16);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        params.bottomMargin = 16;
        card.setLayoutParams(params);

        LinearLayout headerRow = new LinearLayout(requireContext());
        headerRow.setOrientation(LinearLayout.HORIZONTAL);
        headerRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView title = new TextView(requireContext());
        title.setText(routine.getName());
        title.setTextSize(18);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        );
        title.setLayoutParams(titleParams);
        headerRow.addView(title);

        ImageButton editButton = new ImageButton(requireContext());
        editButton.setImageResource(android.R.drawable.ic_menu_edit);
        editButton.setBackgroundColor(android.graphics.Color.TRANSPARENT);
        editButton.setOnClickListener(v ->
                ((GymTracker) requireActivity()).showEditRoutine(routine));
        headerRow.addView(editButton);

        ImageButton deleteButton = new ImageButton(requireContext());
        deleteButton.setImageResource(android.R.drawable.ic_menu_close_clear_cancel);
        deleteButton.setBackgroundColor(android.graphics.Color.TRANSPARENT);
        deleteButton.setOnClickListener(v -> confirmDeleteRoutine(routine));
        headerRow.addView(deleteButton);

        card.addView(headerRow);

        if (routine.getExercises() != null) {
            for (RoutineExerciseDto ex : routine.getExercises()) {
                TextView line = new TextView(requireContext());
                line.setText("• " + ex.getName());
                card.addView(line);
            }
        }

        Button doButton = new Button(requireContext());
        doButton.setText(R.string.button_do_routine);
        doButton.setOnClickListener(v ->
                ((GymTracker) requireActivity()).showDoRoutine(routine));
        card.addView(doButton);

        Button progressButton = new Button(requireContext());
        progressButton.setText("Ver progreso");
        progressButton.setOnClickListener(v ->
                ((GymTracker) requireActivity()).showProgress(routine.getId(), routine.getName()));
        card.addView(progressButton);

        return card;
    }

    private void confirmDeleteRoutine(RoutineDto routine) {
        new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle("Eliminar rutina")
                .setMessage("¿Estás seguro de que quieres eliminar la rutina '" + routine.getName() + "'?")
                .setNegativeButton("No", null)
                .setPositiveButton("Sí", (dialog, which) -> {
                    routineRepository.deleteRoutine(routine.getId(), new RoutineRepository.SimpleCallback() {
                        @Override
                        public void onSuccess() {
                            if (!isAdded()) return;
                            Toast.makeText(requireContext(), "Rutina eliminada", Toast.LENGTH_SHORT).show();
                            loadRoutines();
                        }

                        @Override
                        public void onError() {
                            if (!isAdded()) return;
                            Toast.makeText(requireContext(), "Error al eliminar la rutina", Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .show();
    }
}