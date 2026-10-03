package ru.mirea.fedorov.cinesense.data.repository;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import ru.mirea.fedorov.cinesense.data.storage.ClientStorage;
import ru.mirea.fedorov.cinesense.domain.models.AuthOutcome;
import ru.mirea.fedorov.cinesense.domain.models.User;
import ru.mirea.fedorov.cinesense.domain.repository.UserRepository;

public class UserRepositoryImpl implements UserRepository {
    private final ClientStorage clientStorage;
    private final Map<String, String> testAccounts = new HashMap<>();
    private User currentUser;

    public UserRepositoryImpl(ClientStorage clientStorage) {
        this.clientStorage = clientStorage;
        testAccounts.put("student", "123456");
        restoreSession();
    }

    @Override
    public AuthOutcome login(String login, String password) {
        String normalized = normalize(login);
        String expected = testAccounts.get(normalized);
        if (expected == null || !expected.equals(password)) {
            return AuthOutcome.failure("Неверный логин или пароль (тест: student / 123456)");
        }
        return AuthOutcome.success(persistSession(normalized));
    }

    @Override
    public AuthOutcome register(String login, String password) {
        String normalized = normalize(login);
        if (testAccounts.containsKey(normalized)) {
            return AuthOutcome.failure("Пользователь с таким логином уже существует");
        }
        testAccounts.put(normalized, password);
        return AuthOutcome.success(persistSession(normalized));
    }

    @Override
    public void logout() {
        clientStorage.clearSession();
        currentUser = null;
    }

    @Override
    public User getCurrentUser() {
        return currentUser;
    }

    private void restoreSession() {
        String savedLogin = clientStorage.getLogin();
        if (savedLogin != null && !savedLogin.isEmpty()) {
            String savedEmail = clientStorage.getEmail();
            currentUser = new User(savedLogin, savedLogin, savedEmail);
        }
    }

    private User persistSession(String normalized) {
        String email = normalized.contains("@") ? normalized : normalized + "@cinesense.app";
        clientStorage.saveSession(normalized, email);
        currentUser = new User(normalized, normalized, email);
        return currentUser;
    }

    private String normalize(String login) {
        return login.trim().toLowerCase(Locale.ROOT);
    }
}
