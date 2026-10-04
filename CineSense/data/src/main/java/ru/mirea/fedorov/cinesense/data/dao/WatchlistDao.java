package ru.mirea.fedorov.cinesense.data.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

import ru.mirea.fedorov.cinesense.data.model.WatchlistShowEntity;

@Dao
public interface WatchlistDao {
    @Query("SELECT * FROM watchlist WHERE ownerLogin = :ownerLogin ORDER BY addedAt DESC")
    List<WatchlistShowEntity> getAll(String ownerLogin);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long upsert(WatchlistShowEntity entity);

    @Query("DELETE FROM watchlist WHERE ownerLogin = :ownerLogin AND showId = :showId")
    int deleteById(String ownerLogin, int showId);

    @Query("SELECT watchStatus FROM watchlist WHERE ownerLogin = :ownerLogin AND showId = :showId LIMIT 1")
    String getStatus(String ownerLogin, int showId);
}
