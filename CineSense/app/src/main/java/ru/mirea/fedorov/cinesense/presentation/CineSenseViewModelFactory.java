package ru.mirea.fedorov.cinesense.presentation;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import ru.mirea.fedorov.cinesense.CineSenseApp;

public class CineSenseViewModelFactory implements ViewModelProvider.Factory {
    private final CineSenseApp app;

    public CineSenseViewModelFactory(Application application) {
        this.app = (CineSenseApp) application;
    }

    @NonNull
    @Override
    @SuppressWarnings("unchecked")
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        if (modelClass.isAssignableFrom(CatalogViewModel.class)) {
            return (T) new CatalogViewModel(
                    app.getShowRepository(),
                    app.getWatchlistRepository(),
                    app.getUserRepository(),
                    app.getClientStorage()
            );
        }
        if (modelClass.isAssignableFrom(AuthViewModel.class)) {
            return (T) new AuthViewModel(
                    app.getUserRepository(),
                    app.getWatchlistRepository(),
                    app.getReviewRepository()
            );
        }
        if (modelClass.isAssignableFrom(ShowDetailsViewModel.class)) {
            return (T) new ShowDetailsViewModel(
                    app.getShowRepository(),
                    app.getWatchlistRepository(),
                    app.getReviewRepository(),
                    app.getSentimentRepository(),
                    app.getUserRepository()
            );
        }
        if (modelClass.isAssignableFrom(WatchlistViewModel.class)) {
            return (T) new WatchlistViewModel(
                    app.getWatchlistRepository(),
                    app.getUserRepository()
            );
        }
        if (modelClass.isAssignableFrom(SentimentViewModel.class)) {
            return (T) new SentimentViewModel(
                    app.getSentimentRepository(),
                    app.getReviewRepository(),
                    app.getUserRepository()
            );
        }
        throw new IllegalArgumentException("Unknown ViewModel class: " + modelClass.getName());
    }
}
