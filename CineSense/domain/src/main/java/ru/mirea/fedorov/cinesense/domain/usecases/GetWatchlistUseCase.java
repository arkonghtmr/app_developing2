package ru.mirea.fedorov.cinesense.domain.usecases;

import java.util.Collections;
import java.util.List;

import ru.mirea.fedorov.cinesense.domain.models.User;
import ru.mirea.fedorov.cinesense.domain.models.WatchlistEntry;
import ru.mirea.fedorov.cinesense.domain.repository.UserRepository;
import ru.mirea.fedorov.cinesense.domain.repository.WatchlistRepository;

public class GetWatchlistUseCase {
    private final WatchlistRepository watchlistRepository;
    private final UserRepository userRepository;

    public GetWatchlistUseCase(
            WatchlistRepository watchlistRepository,
            UserRepository userRepository
    ) {
        this.watchlistRepository = watchlistRepository;
        this.userRepository = userRepository;
    }

    public List<WatchlistEntry> execute() {
        User currentUser = userRepository.getCurrentUser();
        if (currentUser == null) {
            return Collections.emptyList();
        }
        return watchlistRepository.getWatchlist(currentUser.getLogin());
    }
}
