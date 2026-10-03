package ru.mirea.fedorov.cinesense.domain.models;

public class User {
    private final String uid;
    private final String login;
    private final String email;

    public User(String uid, String login, String email) {
        this.uid = uid;
        this.login = login;
        this.email = email;
    }

    public String getUid() {
        return uid;
    }

    public String getLogin() {
        return login;
    }

    public String getEmail() {
        return email;
    }
}
