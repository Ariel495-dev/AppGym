package com.eurocoin.gymtraker;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.fragment.app.Fragment;

import com.google.android.material.textfield.TextInputEditText;

public class LoginFragment extends Fragment {

    private TextInputEditText editUsername;
    private TextInputEditText editPassword;
    private TextView textError;
    private Button buttonLogin;
    private Button buttonRegister;
    private AuthRepository authRepository;
    private boolean loading = false;

    public LoginFragment() {
        super(R.layout.fragment_login);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        authRepository = new AuthRepository(requireContext());

        editUsername = view.findViewById(R.id.editUsername);
        editPassword = view.findViewById(R.id.editPassword);
        textError = view.findViewById(R.id.textError);
        buttonLogin = view.findViewById(R.id.buttonLogin);
        buttonRegister = view.findViewById(R.id.buttonRegister);

        TextWatcher watcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                textError.setVisibility(View.GONE);
                updateButtons();
            }
        };
        editUsername.addTextChangedListener(watcher);
        editPassword.addTextChangedListener(watcher);

        buttonLogin.setOnClickListener(v -> attemptLogin());
        buttonRegister.setOnClickListener(v -> attemptRegister());

        updateButtons();
    }

    private String getUsernameText() {
        return editUsername.getText() == null ? "" : editUsername.getText().toString().trim();
    }

    private String getPasswordText() {
        return editPassword.getText() == null ? "" : editPassword.getText().toString();
    }

    private void updateButtons() {
        boolean filled = !getUsernameText().isEmpty() && !getPasswordText().isEmpty();
        buttonLogin.setEnabled(filled && !loading);
        buttonRegister.setEnabled(filled && !loading);
    }

    private void attemptLogin() {
        String username = getUsernameText();
        String password = getPasswordText();

        loading = true;
        textError.setVisibility(View.GONE);
        updateButtons();

        authRepository.login(username, password, new AuthRepository.LoginCallback() {
            @Override
            public void onSuccess() {
                if (!isAdded()) {
                    return;
                }
                ((GymTracker) requireActivity()).showHome();
            }

            @Override
            public void onInvalidCredentials() {
                showError(R.string.login_error);
            }

            @Override
            public void onError() {
                showError(R.string.login_network_error);
            }
        });
    }

    private void attemptRegister() {
        String username = getUsernameText();
        String password = getPasswordText();

        TextInputEditText confirmEdit = new TextInputEditText(requireContext());
        confirmEdit.setHint(getString(R.string.hint_password_confirm));
        confirmEdit.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);

        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.button_register)
                .setView(confirmEdit)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.button_register, (dialog, which) -> {
                    String confirm = confirmEdit.getText() == null
                            ? "" : confirmEdit.getText().toString();
                    if (!password.equals(confirm)) {
                        showError(R.string.register_error);
                        return;
                    }
                    executeRegister(username, password, confirm);
                })
                .show();
    }

    private void executeRegister(String username, String password, String confirm) {
        loading = true;
        textError.setVisibility(View.GONE);
        updateButtons();

        authRepository.register(username, password, confirm, new AuthRepository.RegisterCallback() {
            @Override
            public void onSuccess() {
                if (!isAdded()) {
                    return;
                }
                Toast.makeText(requireContext(), R.string.register_success, Toast.LENGTH_SHORT).show();
                ((GymTracker) requireActivity()).showHome();
            }

            @Override
            public void onUsernameTaken() {
                showError(R.string.register_error_taken);
            }

            @Override
            public void onWeakPassword(String message) {
                if (!isAdded() || getView() == null) {
                    return;
                }
                loading = false;
                textError.setText(message);
                textError.setVisibility(View.VISIBLE);
                updateButtons();
            }

            @Override
            public void onError() {
                showError(R.string.register_error);
            }
        });
    }

    private void showError(@StringRes int messageRes) {
        loading = false;
        if (!isAdded() || getView() == null) {
            return;
        }
        textError.setText(messageRes);
        textError.setVisibility(View.VISIBLE);
        updateButtons();
    }
}