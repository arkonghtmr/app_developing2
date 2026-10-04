package ru.mirea.fedorov.cinesense.data.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

import ru.mirea.fedorov.cinesense.data.model.UserReviewEntity;

@Dao
public interface ReviewDao {
    @Query("SELECT * FROM reviews WHERE ownerLogin = :ownerLogin AND showId = :showId ORDER BY createdAt DESC")
    List<UserReviewEntity> getForShow(String ownerLogin, int showId);

    @Query("SELECT * FROM reviews WHERE ownerLogin = :ownerLogin ORDER BY createdAt DESC")
    List<UserReviewEntity> getAllForUser(String ownerLogin);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(UserReviewEntity entity);

    @Query("DELETE FROM reviews WHERE id = :reviewId")
    int deleteById(long reviewId);
}
