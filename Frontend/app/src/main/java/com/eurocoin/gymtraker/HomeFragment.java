package com.eurocoin.gymtraker;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class HomeFragment extends Fragment {

    private AuthRepository authRepository;

    public HomeFragment() {
        super(R.layout.fragment_home);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        authRepository = new AuthRepository(requireContext());

        TextView textWelcome = view.findViewById(R.id.textWelcome);
        Button buttonAddRoutine = view.findViewById(R.id.buttonAddRoutine);
        Button buttonViewRoutines = view.findViewById(R.id.buttonViewRoutines);
        Button buttonLogout = view.findViewById(R.id.buttonLogout);
        Button buttonDelete = view.findViewById(R.id.buttonDeleteAccount);

        textWelcome.setText(getString(R.string.home_welcome, authRepository.getUsername()));

        buttonAddRoutine.setOnClickListener(v ->
                ((GymTracker) requireActivity()).showRoutine());

        buttonViewRoutines.setOnClickListener(v ->
                ((GymTracker) requireActivity()).showRoutineList());

        buttonLogout.setOnClickListener(v -> {
            authRepository.logout();
            ((GymTracker) requireActivity()).showLogin();
        });

        buttonDelete.setOnClickListener(v -> new AlertDialog.Builder(requireContext())
                .setTitle(R.string.delete_confirm_title)
                .setMessage(R.string.delete_confirm_message)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.button_delete_account, (dialog, which) -> doDelete())
                .show());
    }

    private void doDelete() {
        authRepository.deleteAccount(new AuthRepository.DeleteCallback() {
            @Override
            public void onSuccess() {
                if (!isAdded()) {
                    return;
                }
                Toast.makeText(requireContext(), R.string.delete_success, Toast.LENGTH_SHORT).show();
                ((GymTracker) requireActivity()).showLogin();
            }

            @Override
            public void onError() {
                if (!isAdded()) {
                    return;
                }
                Toast.makeText(requireContext(), R.string.delete_error, Toast.LENGTH_SHORT).show();
            }
        });
    }
}