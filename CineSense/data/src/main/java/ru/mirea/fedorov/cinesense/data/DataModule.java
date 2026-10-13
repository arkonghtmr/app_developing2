package ru.mirea.fedorov.cinesense.data;

import android.content.Context;

import ru.mirea.fedorov.cinesense.data.firebase.FirebaseAuthDataSource;
import ru.mirea.fedorov.cinesense.data.remote.TvMazeNetworkApi;
import ru.mirea.fedorov.cinesense.data.repository.ReviewRepositoryImpl;
import ru.mirea.fedorov.cinesense.data.repository.SentimentRepositoryImpl;
import ru.mirea.fedorov.cinesense.data.repository.ShowRepositoryImpl;
import ru.mirea.fedorov.cinesense.data.repository.UserRepositoryImpl;
import ru.mirea.fedorov.cinesense.data.repository.WatchlistRepositoryImpl;
import ru.mirea.fedorov.cinesense.data.storage.AppDatabase;
import ru.mirea.fedorov.cinesense.data.storage.ClientStorageContract;
import ru.mirea.fedorov.cinesense.data.storage.sharedprefs.ClientStorage;
import ru.mirea.fedorov.cinesense.domain.repository.ReviewRepository;
import ru.mirea.fedorov.cinesense.domain.repository.SentimentRepository;
import ru.mirea.fedorov.cinesense.domain.repository.ShowRepository;
import ru.mirea.fedorov.cinesense.domain.repository.UserRepository;
import ru.mirea.fedorov.cinesense.domain.repository.WatchlistRepository;

public final class DataModule {
    private DataModule() {
    }

    public static ClientStorageContract createClientStorage(Context context) {
        return new ClientStorage(context);
    }

    public static UserRepository createUserRepository(ClientStorageContract clientStorage) {
        return new UserRepositoryImpl(new FirebaseAuthDataSource(), clientStorage);
    }

    public static ShowRepository createShowRepository() {
        return new ShowRepositoryImpl(new TvMazeNetworkApi());
    }

    public static WatchlistRepository createWatchlistRepository(Context context) {
        return new WatchlistRepositoryImpl(AppDatabase.getInstance(context).watchlistDao());
    }

    public static ReviewRepository createReviewRepository(Context context) {
        return new ReviewRepositoryImpl(AppDatabase.getInstance(context).reviewDao());
    }

    public static SentimentRepository createSentimentRepository() {
        return new SentimentRepositoryImpl();
    }
}
