package ru.mirea.fedorov.cinesense.domain.usecases;

import ru.mirea.fedorov.cinesense.domain.models.User;
import ru.mirea.fedorov.cinesense.domain.models.WatchStatus;
import ru.mirea.fedorov.cinesense.domain.repository.UserRepository;
import ru.mirea.fedorov.cinesense.domain.repository.WatchlistRepository;

public class GetWatchStatusUseCase {
    private final WatchlistRepository watchlistRepository;
    private final UserRepository userRepository;

    public GetWatchStatusUseCase(
            WatchlistRepository watchlistRepository,
            UserRepository userRepository
    ) {
        this.watchlistRepository = watchlistRepository;
        this.userRepository = userRepository;
    }

    public WatchStatus execute(int showId) {
        User currentUser = userRepository.getCurrentUser();
        if (currentUser == null || showId <= 0) {
            return null;
        }
        return watchlistRepository.getStatus(currentUser.getLogin(), showId);
    }
}
