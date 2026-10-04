package ru.mirea.fedorov.cinesense.data.repository;

import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseUser;

import java.util.Locale;

import ru.mirea.fedorov.cinesense.data.firebase.FirebaseAuthDataSource;
import ru.mirea.fedorov.cinesense.data.storage.ClientStorageContract;
import ru.mirea.fedorov.cinesense.domain.models.AuthOutcome;
import ru.mirea.fedorov.cinesense.domain.models.User;
import ru.mirea.fedorov.cinesense.domain.repository.UserRepository;

public class UserRepositoryImpl implements UserRepository {
    private final FirebaseAuthDataSource firebaseAuthDataSource;
    private final ClientStorageContract clientStorage;
    private volatile User currentUser;

    public UserRepositoryImpl(
            FirebaseAuthDataSource firebaseAuthDataSource,
            ClientStorageContract clientStorage
    ) {
        this.firebaseAuthDataSource = firebaseAuthDataSource;
        this.clientStorage = clientStorage;
        restoreSession();
    }

    @Override
    public AuthOutcome login(String login, String password) {
        try {
            String email = toEmail(login);
            FirebaseUser firebaseUser = firebaseAuthDataSource.login(email, password);
            String uid = firebaseUser != null ? firebaseUser.getUid() : normalize(login);
            return AuthOutcome.success(persist(uid, login, email));
        } catch (Exception exception) {
            return AuthOutcome.failure(messageFrom(exception));
        }
    }

    @Override
    public AuthOutcome register(String login, String password) {
        try {
            String email = toEmail(login);
            FirebaseUser firebaseUser = firebaseAuthDataSource.register(email, password);
            String uid = firebaseUser != null ? firebaseUser.getUid() : normalize(login);
            return AuthOutcome.success(persist(uid, login, email));
        } catch (Exception exception) {
            return AuthOutcome.failure(messageFrom(exception));
        }
    }

    @Override
    public void logout() {
        firebaseAuthDataSource.logout();
        clientStorage.clearSession();
        currentUser = null;
    }

    @Override
    public User getCurrentUser() {
        return currentUser;
    }

    private void restoreSession() {
        FirebaseUser firebaseUser = firebaseAuthDataSource.getCurrentUser();
        if (firebaseUser == null) {
            return;
        }
        String savedLogin = clientStorage.getLogin();
        String savedEmail = clientStorage.getEmail();
        if (savedLogin == null || savedLogin.isEmpty()) {
            savedEmail = firebaseUser.getEmail() != null ? firebaseUser.getEmail() : "";
            savedLogin = savedEmail.contains("@")
                    ? savedEmail.substring(0, savedEmail.indexOf('@'))
                    : firebaseUser.getUid();
        }
        currentUser = new User(firebaseUser.getUid(), savedLogin, savedEmail);
    }

    private User persist(String uid, String login, String email) {
        String normalized = normalize(login);
        clientStorage.saveSession(uid, normalized, email);
        currentUser = new User(uid, normalized, email);
        return currentUser;
    }

    private String toEmail(String login) {
        String normalized = normalize(login);
        if (normalized.contains("@")) {
            return normalized;
        }
        return normalized + "@cinesense.app";
    }

    private String normalize(String login) {
        return login.trim().toLowerCase(Locale.ROOT);
    }

    private String messageFrom(Exception exception) {
        Throwable cause = exception;
        while (cause != null) {
            if (cause instanceof FirebaseAuthException) {
                String code = ((FirebaseAuthException) cause).getErrorCode();
                if (code == null) {
                    code = "";
                }
                String normalized = code.toLowerCase(Locale.ROOT);
                if (normalized.contains("email_already_in_use")
                        || normalized.contains("email-already-in-use")) {
                    return "Такой логин уже зарегистрирован";
                }
                if (normalized.contains("weak_password") || normalized.contains("weak-password")) {
                    return "Пароль должен быть не короче 6 символов";
                }
                if (normalized.contains("invalid_email") || normalized.contains("invalid-email")) {
                    return "Некорректный логин. Укажите email или латиницу без пробелов";
                }
                if (normalized.contains("wrong_password") || normalized.contains("wrong-password")
                        || normalized.contains("invalid_credential")
                        || normalized.contains("invalid-credential")
                        || normalized.contains("user_not_found")
                        || normalized.contains("user-not-found")) {
                    return "Неверный логин или пароль";
                }
                if (normalized.contains("operation_not_allowed")
                        || normalized.contains("operation-not-allowed")) {
                    return "В Firebase не включён вход по Email/Password";
                }
                return "Ошибка Firebase: " + code;
            }
            cause = cause.getCause();
        }
        String message = exception.getMessage();
        if (message == null || message.isEmpty()) {
            return "Не удалось выполнить вход";
        }
        return "Ошибка авторизации: " + message;
    }
}
