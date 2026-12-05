package com.eurocoin.gymtraker;

import android.app.AlertDialog;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.eurocoin.gymtraker.api.Exercise;

import java.util.List;

public class ExerciseAdapter extends RecyclerView.Adapter<ExerciseAdapter.ExerciseViewHolder> {

    private final List<Exercise> exercises;

    public ExerciseAdapter(List<Exercise> exercises) {
        this.exercises = exercises;
    }

    @NonNull
    @Override
    public ExerciseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Usamos un layout con un TextView y un ImageButton para la X
        View view = LayoutInflater.from(parent.getContext())
                .inflate(android.R.layout.simple_list_item_1, parent, false);

        // NOTA: Para que se vea bien necesitamos un layout personalizado,
        // pero usaremos el del sistema y le añadiremos el botón programáticamente.
        return new ExerciseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ExerciseViewHolder holder, int position) {
        Exercise exercise = exercises.get(position);
        holder.text.setText(exercise.getName());

        // Configurar el botón de la X (lo hemos añadido en el ViewHolder)
        holder.deleteButton.setOnClickListener(v -> {
            new AlertDialog.Builder(v.getContext())
                    .setTitle("Eliminar ejercicio")
                    .setMessage("¿Desea eliminar este ejercicio?")
                    .setNegativeButton("No", null)
                    .setPositiveButton("Sí", (dialog, which) -> {
                        int currentPos = holder.getAdapterPosition();
                        if (currentPos != RecyclerView.NO_POSITION) {
                            exercises.remove(currentPos);
                            notifyItemRemoved(currentPos);
                            notifyItemRangeChanged(currentPos, exercises.size());
                        }
                    })
                    .show();
        });
    }

    @Override
    public int getItemCount() {
        return exercises.size();
    }

    static class ExerciseViewHolder extends RecyclerView.ViewHolder {
        final TextView text;
        final ImageButton deleteButton;

        ExerciseViewHolder(@NonNull View itemView) {
            super(itemView);
            text = itemView.findViewById(android.R.id.text1);

            // Como el layout simple_list_item_1 no tiene un botón,
            // lo creamos y lo añadimos al contenedor (que es un LinearLayout en este layout).
            android.widget.LinearLayout layout = (android.widget.LinearLayout) itemView;
            layout.setOrientation(android.widget.LinearLayout.HORIZONTAL);

            // Aseguramos que el texto ocupe el espacio disponible
            android.widget.LinearLayout.LayoutParams params = new android.widget.LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            text.setLayoutParams(params);

            deleteButton = new ImageButton(itemView.getContext());
            // Icono de "X" o "cerrar" del sistema
            deleteButton.setImageResource(android.R.drawable.ic_menu_close_clear_cancel);
            deleteButton.setBackgroundColor(android.graphics.Color.TRANSPARENT);

            // Añadir el botón al layout
            layout.addView(deleteButton);
        }
    }
}