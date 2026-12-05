package com.eurocoin.gymtraker;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.eurocoin.gymtraker.api.ProgressDto;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ProgressFragment extends Fragment {

    private static final String ARG_ID = "routine_id";
    private static final String ARG_NAME = "routine_name";
    private int routineId;
    private String routineName;

    private LineChart chart;
    private TextView textEmpty;
    private RoutineRepository routineRepository;

    public static ProgressFragment newInstance(int routineId, String routineName) {
        ProgressFragment f = new ProgressFragment();
        Bundle b = new Bundle();
        b.putInt(ARG_ID, routineId);
        b.putString(ARG_NAME, routineName);
        f.setArguments(b);
        return f;
    }

    public ProgressFragment() {
        super(R.layout.fragment_progress);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        routineId = requireArguments().getInt(ARG_ID);
        routineName = requireArguments().getString(ARG_NAME);

        routineRepository = new RoutineRepository(requireContext());
        chart = view.findViewById(R.id.chartProgress);
        textEmpty = view.findViewById(R.id.textEmptyProgress);

        TextView title = view.findViewById(R.id.textProgressTitle);
        title.setText("Progreso: " + routineName);

        Button buttonBack = view.findViewById(R.id.buttonBackProgress);
        buttonBack.setOnClickListener(v -> ((GymTracker) requireActivity()).goBack());

        setupChart();
        loadProgress();
    }

    private void setupChart() {
        chart.getDescription().setEnabled(false);
        chart.setTouchEnabled(true);
        chart.setDragEnabled(true);
        chart.setScaleEnabled(true);

        XAxis xAxis = chart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setDrawGridLines(false);
    }

    private void loadProgress() {
        routineRepository.getProgress(routineId, new RoutineRepository.ProgressCallback() {
            @Override
            public void onSuccess(List<ProgressDto> progress) {
                if (!isAdded()) return;
                if (progress.isEmpty()) {
                    textEmpty.setVisibility(View.VISIBLE);
                    chart.setVisibility(View.GONE);
                    return;
                }
                textEmpty.setVisibility(View.GONE);
                chart.setVisibility(View.VISIBLE);
                drawChart(progress);
            }

            @Override
            public void onError() {
                if (!isAdded()) return;
                Toast.makeText(requireContext(), "Error al cargar el progreso", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void drawChart(List<ProgressDto> data) {
        Map<String, Map<String, Float>> groupedData = new LinkedHashMap<>();

        for (ProgressDto dto : data) {
            if (!groupedData.containsKey(dto.getExerciseName())) {
                groupedData.put(dto.getExerciseName(), new LinkedHashMap<>());
            }
            groupedData.get(dto.getExerciseName()).put(dto.getDate(), dto.getPerformance());
        }

        List<String> allDates = new ArrayList<>();
        for (Map<String, Float> dates : groupedData.values()) {
            for (String date : dates.keySet()) {
                if (!allDates.contains(date)) {
                    allDates.add(date);
                }
            }
        }
        java.util.Collections.sort(allDates);

        chart.getXAxis().setValueFormatter(new IndexAxisValueFormatter(allDates));
        chart.getXAxis().setLabelRotationAngle(-45f);

        int[] colors = {Color.BLUE, Color.RED, Color.GREEN, Color.MAGENTA, Color.CYAN, Color.YELLOW};

        LineData lineData = new LineData();
        int colorIndex = 0;

        for (Map.Entry<String, Map<String, Float>> entry : groupedData.entrySet()) {
            String exName = entry.getKey();
            Map<String, Float> dateValues = entry.getValue();

            List<Entry> entries = new ArrayList<>();
            for (int i = 0; i < allDates.size(); i++) {
                String date = allDates.get(i);
                if (dateValues.containsKey(date)) {
                    entries.add(new Entry(i, dateValues.get(date)));
                }
            }

            LineDataSet dataSet = new LineDataSet(entries, exName);
            dataSet.setColor(colors[colorIndex % colors.length]);
            dataSet.setCircleColor(colors[colorIndex % colors.length]);
            dataSet.setLineWidth(2f);
            dataSet.setCircleRadius(4f);
            dataSet.setValueTextSize(10f);
            lineData.addDataSet(dataSet);

            colorIndex++;
        }

        chart.setData(lineData);
        chart.invalidate();
    }
}