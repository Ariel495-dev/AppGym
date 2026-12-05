package com.eurocoin.gymtraker;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

public class GymTracker extends AppCompatActivity {

    private AuthRepository authRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gymtracker);

        authRepository = new AuthRepository(this);

        if (savedInstanceState == null) {
            if (authRepository.isLoggedIn()) {
                verifyStoredSession();
            } else {
                showLogin();
            }
        }
    }

    private void verifyStoredSession() {
        authRepository.verifySession(new AuthRepository.VerifyCallback() {
            @Override
            public void onValid() {
                showHome();
            }

            @Override
            public void onInvalid() {
                showLogin();
            }

            @Override
            public void onNetworkError() {
                // Sin red: mantenemos la sesión local y entramos en modo offline.
                // Si el token estuviera revocado, fallará al hacer peticiones y
                // podrás expulsar al usuario entonces.
                showHome();
            }
        });
    }

    public void showLogin() {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainer, new LoginFragment())
                .commit();
    }

    public void showHome() {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainer, new HomeFragment())
                .commit();
    }
}