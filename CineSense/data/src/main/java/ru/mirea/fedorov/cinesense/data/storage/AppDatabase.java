package ru.mirea.fedorov.cinesense.data.storage;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import ru.mirea.fedorov.cinesense.data.dao.ReviewDao;
import ru.mirea.fedorov.cinesense.data.dao.WatchlistDao;
import ru.mirea.fedorov.cinesense.data.model.UserReviewEntity;
import ru.mirea.fedorov.cinesense.data.model.WatchlistShowEntity;

@Database(
        entities = {WatchlistShowEntity.class, UserReviewEntity.class},
        version = 1,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {
    private static volatile AppDatabase instance;

    public abstract WatchlistDao watchlistDao();

    public abstract ReviewDao reviewDao();

    public static AppDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "cinesense.db"
                            )
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return instance;
    }
}
