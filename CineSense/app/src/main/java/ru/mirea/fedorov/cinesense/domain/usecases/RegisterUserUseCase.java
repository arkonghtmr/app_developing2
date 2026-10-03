package ru.mirea.fedorov.cinesense.domain.usecases;

import ru.mirea.fedorov.cinesense.domain.models.AuthOutcome;
import ru.mirea.fedorov.cinesense.domain.repository.UserRepository;

public class RegisterUserUseCase {
    private final UserRepository userRepository;

    public RegisterUserUseCase(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public AuthOutcome execute(String login, String password) {
        if (login == null || login.trim().length() < 3) {
            return AuthOutcome.failure("Логин должен содержать минимум 3 символа");
        }
        if (password == null || password.length() < 6) {
            return AuthOutcome.failure("Пароль должен быть не короче 6 символов");
        }
        return userRepository.register(login.trim(), password);
    }
}
