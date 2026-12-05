package com.eurocoin.gymtraker;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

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
                updateLoginButton();
            }
        };
        editUsername.addTextChangedListener(watcher);
        editPassword.addTextChangedListener(watcher);

        buttonLogin.setOnClickListener(v -> attemptLogin());

        updateLoginButton();
    }

    private String getUsernameText() {
        return editUsername.getText() == null ? "" : editUsername.getText().toString().trim();
    }

    private String getPasswordText() {
        return editPassword.getText() == null ? "" : editPassword.getText().toString();
    }

    private void updateLoginButton() {
        boolean filled = !getUsernameText().isEmpty() && !getPasswordText().isEmpty();
        buttonLogin.setEnabled(filled && !loading);
    }

    private void attemptLogin() {
        String username = getUsernameText();
        String password = getPasswordText();

        loading = true;
        textError.setVisibility(View.GONE);
        updateLoginButton();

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

    private void showError(@StringRes int messageRes) {
        loading = false;
        if (!isAdded() || getView() == null) {
            return;
        }
        textError.setText(messageRes);
        textError.setVisibility(View.VISIBLE);
        updateLoginButton();
    }
}