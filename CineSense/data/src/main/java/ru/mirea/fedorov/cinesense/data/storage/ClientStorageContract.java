package ru.mirea.fedorov.cinesense.data.storage;

public interface ClientStorageContract {
    void saveSession(String uid, String login, String email);

    String getUid();

    String getLogin();

    String getEmail();

    void clearSession();

    void saveLayoutMode(int mode);

    int getLayoutMode();
}
