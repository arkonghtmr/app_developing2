package ru.mirea.fedorov.cinesense;

import android.app.Application;

import ru.mirea.fedorov.cinesense.data.DataModule;
import ru.mirea.fedorov.cinesense.data.storage.ClientStorageContract;
import ru.mirea.fedorov.cinesense.domain.repository.ReviewRepository;
import ru.mirea.fedorov.cinesense.domain.repository.SentimentRepository;
import ru.mirea.fedorov.cinesense.domain.repository.ShowRepository;
import ru.mirea.fedorov.cinesense.domain.repository.UserRepository;
import ru.mirea.fedorov.cinesense.domain.repository.WatchlistRepository;

public class CineSenseApp extends Application {
    private ClientStorageContract clientStorage;
    private UserRepository userRepository;
    private ShowRepository showRepository;
    private WatchlistRepository watchlistRepository;
    private ReviewRepository reviewRepository;
    private SentimentRepository sentimentRepository;

    @Override
    public void onCreate() {
        super.onCreate();
        clientStorage = DataModule.createClientStorage(this);
        userRepository = DataModule.createUserRepository(clientStorage);
        showRepository = DataModule.createShowRepository();
        watchlistRepository = DataModule.createWatchlistRepository(this);
        reviewRepository = DataModule.createReviewRepository(this);
        sentimentRepository = DataModule.createSentimentRepository();
    }

    public ClientStorageContract getClientStorage() {
        return clientStorage;
    }

    public UserRepository getUserRepository() {
        return userRepository;
    }

    public ShowRepository getShowRepository() {
        return showRepository;
    }

    public WatchlistRepository getWatchlistRepository() {
        return watchlistRepository;
    }

    public ReviewRepository getReviewRepository() {
        return reviewRepository;
    }

    public SentimentRepository getSentimentRepository() {
        return sentimentRepository;
    }
}
