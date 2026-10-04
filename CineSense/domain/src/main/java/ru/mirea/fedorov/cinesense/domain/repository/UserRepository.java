package ru.mirea.fedorov.cinesense.domain.repository;

import ru.mirea.fedorov.cinesense.domain.models.AuthOutcome;
import ru.mirea.fedorov.cinesense.domain.models.User;

public interface UserRepository {
    AuthOutcome login(String login, String password);

    AuthOutcome register(String login, String password);

    void logout();

    User getCurrentUser();
}
