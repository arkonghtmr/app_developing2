package ru.mirea.fedorov.cinesense.domain.repository;

import java.util.List;

import ru.mirea.fedorov.cinesense.domain.models.Show;
import ru.mirea.fedorov.cinesense.domain.models.WatchStatus;
import ru.mirea.fedorov.cinesense.domain.models.WatchlistEntry;

public interface WatchlistRepository {
    List<WatchlistEntry> getWatchlist(String ownerLogin);

    boolean addOrUpdate(String ownerLogin, Show show, WatchStatus status);

    boolean remove(String ownerLogin, int showId);

    WatchStatus getStatus(String ownerLogin, int showId);
}
