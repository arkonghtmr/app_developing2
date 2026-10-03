package ru.mirea.fedorov.cinesense.domain.usecases;

import ru.mirea.fedorov.cinesense.domain.models.Show;
import ru.mirea.fedorov.cinesense.domain.models.User;
import ru.mirea.fedorov.cinesense.domain.models.WatchStatus;
import ru.mirea.fedorov.cinesense.domain.repository.UserRepository;
import ru.mirea.fedorov.cinesense.domain.repository.WatchlistRepository;

public class ToggleWatchlistUseCase {
    private final WatchlistRepository watchlistRepository;
    private final UserRepository userRepository;

    public ToggleWatchlistUseCase(
            WatchlistRepository watchlistRepository,
            UserRepository userRepository
    ) {
        this.watchlistRepository = watchlistRepository;
        this.userRepository = userRepository;
    }

    public boolean saveStatus(Show show, WatchStatus status) {
        User currentUser = userRepository.getCurrentUser();
        if (currentUser == null || show == null || status == null) {
            return false;
        }
        return watchlistRepository.addOrUpdate(currentUser.getLogin(), show, status);
    }

    public boolean remove(int showId) {
        User currentUser = userRepository.getCurrentUser();
        if (currentUser == null || showId <= 0) {
            return false;
        }
        return watchlistRepository.remove(currentUser.getLogin(), showId);
    }
}
