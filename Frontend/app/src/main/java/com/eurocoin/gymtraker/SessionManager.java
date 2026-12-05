package com.eurocoin.gymtraker;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

import java.io.IOException;
import java.security.GeneralSecurityException;

public class SessionManager {

    private static final String PREFS_NAME = "gymtracker_session_enc";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_TOKEN = "session_token";

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        SharedPreferences result;
        try {
            MasterKey masterKey = new MasterKey.Builder(context)
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build();

            result = EncryptedSharedPreferences.create(
                    context,
                    PREFS_NAME,
                    masterKey,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            );
        } catch (GeneralSecurityException | IOException e) {
            // Fallback si el Keystore falla: prefs normales (mejor que crashear).
            result = context.getApplicationContext()
                    .getSharedPreferences("gymtracker_session_fallback", Context.MODE_PRIVATE);
        }
        this.prefs = result;
    }

    public void saveSession(String username, String token) {
        prefs.edit()
                .putString(KEY_USERNAME, username)
                .putString(KEY_TOKEN, token)
                .apply();
    }

    public void clearSession() {
        prefs.edit()
                .remove(KEY_USERNAME)
                .remove(KEY_TOKEN)
                .apply();
    }

    public boolean isLoggedIn() {
        return prefs.getString(KEY_TOKEN, null) != null;
    }

    public String getUsername() {
        return prefs.getString(KEY_USERNAME, "");
    }

    public String getToken() {
        return prefs.getString(KEY_TOKEN, null);
    }
}