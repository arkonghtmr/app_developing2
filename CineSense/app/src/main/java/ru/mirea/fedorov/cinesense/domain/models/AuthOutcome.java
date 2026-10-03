package ru.mirea.fedorov.cinesense.domain.models;

public class AuthOutcome {
    private final boolean success;
    private final User user;
    private final String errorMessage;

    private AuthOutcome(boolean success, User user, String errorMessage) {
        this.success = success;
        this.user = user;
        this.errorMessage = errorMessage;
    }

    public static AuthOutcome success(User user) {
        return new AuthOutcome(true, user, null);
    }

    public static AuthOutcome failure(String errorMessage) {
        return new AuthOutcome(false, null, errorMessage);
    }

    public boolean isSuccess() {
        return success;
    }

    public User getUser() {
        return user;
    }

    public String getErrorMessage() {
        return errorMessage;
    }
}
