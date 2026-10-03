package ru.mirea.fedorov.cinesense.data.storage;

import android.content.Context;
import android.content.SharedPreferences;

public class ClientStorage {
    private static final String PREFS_NAME = "cinesense_client_prefs";
    private static final String KEY_LOGIN = "client_login";
    private static final String KEY_EMAIL = "client_email";
    private static final String KEY_LAYOUT_MODE = "layout_mode";

    private final SharedPreferences prefs;

    public ClientStorage(Context context) {
        this.prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public void saveSession(String login, String email) {
        prefs.edit()
                .putString(KEY_LOGIN, login)
                .putString(KEY_EMAIL, email)
                .apply();
    }

    public String getLogin() {
        return prefs.getString(KEY_LOGIN, "");
    }

    public String getEmail() {
        return prefs.getString(KEY_EMAIL, "");
    }

    public void clearSession() {
        prefs.edit()
                .remove(KEY_LOGIN)
                .remove(KEY_EMAIL)
                .apply();
    }

    public void saveLayoutMode(int mode) {
        prefs.edit().putInt(KEY_LAYOUT_MODE, mode).apply();
    }

    public int getLayoutMode() {
        return prefs.getInt(KEY_LAYOUT_MODE, 0);
    }
}
