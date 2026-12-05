package com.eurocoin.gymtraker;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.eurocoin.gymtraker.api.RoutineDto;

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

    public void showRoutine() {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainer, new RoutineFragment())
                .addToBackStack(null)
                .commit();
    }

    public void showEditRoutine(RoutineDto routine) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainer, RoutineFragment.newInstanceForEdit(routine))
                .addToBackStack(null)
                .commit();
    }

    public void showRoutineList() {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainer, new RoutineListFragment())
                .addToBackStack(null)
                .commit();
    }

    public void showDoRoutine(RoutineDto routine) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainer, DoRoutineFragment.newInstance(routine))
                .addToBackStack(null)
                .commit();
    }

    public void showProgress(int routineId, String routineName) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainer, ProgressFragment.newInstance(routineId, routineName))
                .addToBackStack(null)
                .commit();
    }

    public void goBack() {
        if (getSupportFragmentManager().getBackStackEntryCount() > 0) {
            getSupportFragmentManager().popBackStack();
        }
    }
}