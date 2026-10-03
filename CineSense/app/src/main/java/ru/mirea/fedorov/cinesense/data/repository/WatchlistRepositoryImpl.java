package ru.mirea.fedorov.cinesense.data.repository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import ru.mirea.fedorov.cinesense.domain.models.Show;
import ru.mirea.fedorov.cinesense.domain.models.WatchStatus;
import ru.mirea.fedorov.cinesense.domain.models.WatchlistEntry;
import ru.mirea.fedorov.cinesense.domain.repository.WatchlistRepository;

public class WatchlistRepositoryImpl implements WatchlistRepository {
    private final Map<String, Map<Integer, WatchlistEntry>> storage = new LinkedHashMap<>();

    @Override
    public synchronized List<WatchlistEntry> getWatchlist(String ownerLogin) {
        Map<Integer, WatchlistEntry> userMap = storage.get(ownerLogin);
        if (userMap == null) {
            return new ArrayList<>();
        }
        return new ArrayList<>(userMap.values());
    }

    @Override
    public synchronized boolean addOrUpdate(String ownerLogin, Show show, WatchStatus status) {
        Map<Integer, WatchlistEntry> userMap = storage.computeIfAbsent(
                ownerLogin,
                key -> new LinkedHashMap<>()
        );
        userMap.put(show.getId(), new WatchlistEntry(show, status, System.currentTimeMillis()));
        return true;
    }

    @Override
    public synchronized boolean remove(String ownerLogin, int showId) {
        Map<Integer, WatchlistEntry> userMap = storage.get(ownerLogin);
        if (userMap == null) {
            return false;
        }
        return userMap.remove(showId) != null;
    }

    @Override
    public synchronized WatchStatus getStatus(String ownerLogin, int showId) {
        Map<Integer, WatchlistEntry> userMap = storage.get(ownerLogin);
        if (userMap == null) {
            return null;
        }
        WatchlistEntry entry = userMap.get(showId);
        return entry == null ? null : entry.getStatus();
    }
}
