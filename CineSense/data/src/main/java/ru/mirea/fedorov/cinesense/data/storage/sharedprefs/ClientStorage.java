package ru.mirea.fedorov.cinesense.data.storage.sharedprefs;

import android.content.Context;
import android.content.SharedPreferences;

import ru.mirea.fedorov.cinesense.data.storage.ClientStorageContract;

public class ClientStorage implements ClientStorageContract {
    private static final String PREFS_NAME = "cinesense_client_prefs";
    private static final String KEY_UID = "client_uid";
    private static final String KEY_LOGIN = "client_login";
    private static final String KEY_EMAIL = "client_email";
    private static final String KEY_LAYOUT_MODE = "layout_mode";

    private final SharedPreferences prefs;

    public ClientStorage(Context context) {
        this.prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    @Override
    public void saveSession(String uid, String login, String email) {
        prefs.edit()
                .putString(KEY_UID, uid)
                .putString(KEY_LOGIN, login)
                .putString(KEY_EMAIL, email)
                .apply();
    }

    @Override
    public String getUid() {
        return prefs.getString(KEY_UID, "");
    }

    @Override
    public String getLogin() {
        return prefs.getString(KEY_LOGIN, "");
    }

    @Override
    public String getEmail() {
        return prefs.getString(KEY_EMAIL, "");
    }

    @Override
    public void clearSession() {
        prefs.edit()
                .remove(KEY_UID)
                .remove(KEY_LOGIN)
                .remove(KEY_EMAIL)
                .apply();
    }

    @Override
    public void saveLayoutMode(int mode) {
        prefs.edit().putInt(KEY_LAYOUT_MODE, mode).apply();
    }

    @Override
    public int getLayoutMode() {
        return prefs.getInt(KEY_LAYOUT_MODE, 0);
    }
}
