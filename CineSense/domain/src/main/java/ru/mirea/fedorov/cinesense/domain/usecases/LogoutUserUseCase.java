package ru.mirea.fedorov.cinesense.domain.usecases;

import ru.mirea.fedorov.cinesense.domain.repository.UserRepository;

public class LogoutUserUseCase {
    private final UserRepository userRepository;

    public LogoutUserUseCase(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public void execute() {
        userRepository.logout();
    }
}
