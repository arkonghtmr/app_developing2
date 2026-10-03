package ru.mirea.fedorov.cinesense.domain.usecases;

import ru.mirea.fedorov.cinesense.domain.models.AuthOutcome;
import ru.mirea.fedorov.cinesense.domain.repository.UserRepository;

public class LoginUserUseCase {
    private final UserRepository userRepository;

    public LoginUserUseCase(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public AuthOutcome execute(String login, String password) {
        if (login == null || login.trim().isEmpty()) {
            return AuthOutcome.failure("Введите логин или email");
        }
        if (password == null || password.length() < 6) {
            return AuthOutcome.failure("Пароль должен быть не короче 6 символов");
        }
        return userRepository.login(login.trim(), password);
    }
}
