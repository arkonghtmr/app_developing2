package ru.mirea.fedorov.cinesense.data.repository;

import java.util.ArrayList;
import java.util.List;

import ru.mirea.fedorov.cinesense.data.dao.WatchlistDao;
import ru.mirea.fedorov.cinesense.data.mapper.WatchlistMapper;
import ru.mirea.fedorov.cinesense.data.model.WatchlistShowEntity;
import ru.mirea.fedorov.cinesense.domain.models.Show;
import ru.mirea.fedorov.cinesense.domain.models.WatchStatus;
import ru.mirea.fedorov.cinesense.domain.models.WatchlistEntry;
import ru.mirea.fedorov.cinesense.domain.repository.WatchlistRepository;

public class WatchlistRepositoryImpl implements WatchlistRepository {
    private final WatchlistDao watchlistDao;

    public WatchlistRepositoryImpl(WatchlistDao watchlistDao) {
        this.watchlistDao = watchlistDao;
    }

    @Override
    public List<WatchlistEntry> getWatchlist(String ownerLogin) {
        List<WatchlistShowEntity> entities = watchlistDao.getAll(ownerLogin);
        List<WatchlistEntry> result = new ArrayList<>();
        for (WatchlistShowEntity entity : entities) {
            result.add(WatchlistMapper.toDomain(entity));
        }
        return result;
    }

    @Override
    public boolean addOrUpdate(String ownerLogin, Show show, WatchStatus status) {
        WatchlistShowEntity entity = WatchlistMapper.toEntity(
                ownerLogin,
                show,
                status,
                System.currentTimeMillis()
        );
        return watchlistDao.upsert(entity) > 0;
    }

    @Override
    public boolean remove(String ownerLogin, int showId) {
        return watchlistDao.deleteById(ownerLogin, showId) > 0;
    }

    @Override
    public WatchStatus getStatus(String ownerLogin, int showId) {
        String raw = watchlistDao.getStatus(ownerLogin, showId);
        if (raw == null || raw.isEmpty()) {
            return null;
        }
        try {
            return WatchStatus.valueOf(raw);
        } catch (Exception ignored) {
            return null;
        }
    }
}
