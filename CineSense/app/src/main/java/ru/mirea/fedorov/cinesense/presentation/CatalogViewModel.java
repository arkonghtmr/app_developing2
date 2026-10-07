package ru.mirea.fedorov.cinesense.presentation;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import ru.mirea.fedorov.cinesense.data.storage.ClientStorageContract;
import ru.mirea.fedorov.cinesense.domain.models.Show;
import ru.mirea.fedorov.cinesense.domain.models.WatchStatus;
import ru.mirea.fedorov.cinesense.domain.models.WatchlistEntry;
import ru.mirea.fedorov.cinesense.domain.repository.ShowRepository;
import ru.mirea.fedorov.cinesense.domain.repository.UserRepository;
import ru.mirea.fedorov.cinesense.domain.repository.WatchlistRepository;
import ru.mirea.fedorov.cinesense.domain.usecases.GetShowCatalogUseCase;
import ru.mirea.fedorov.cinesense.domain.usecases.GetWatchlistUseCase;
import ru.mirea.fedorov.cinesense.domain.usecases.SearchShowsUseCase;
import ru.mirea.fedorov.cinesense.domain.usecases.ToggleWatchlistUseCase;

public class CatalogViewModel extends ViewModel {
    private final GetShowCatalogUseCase getShowCatalogUseCase;
    private final SearchShowsUseCase searchShowsUseCase;
    private final GetWatchlistUseCase getWatchlistUseCase;
    private final ToggleWatchlistUseCase toggleWatchlistUseCase;
    private final ClientStorageContract clientStorage;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private final MutableLiveData<List<Show>> networkShows = new MutableLiveData<>();
    private final MutableLiveData<List<WatchlistEntry>> databaseWatchlist = new MutableLiveData<>();
    private final MutableLiveData<String> selectedGenre = new MutableLiveData<>("");
    private final MutableLiveData<Double> minRating = new MutableLiveData<>(0.0);
    private final MediatorLiveData<List<ShowItemState>> catalogItems = new MediatorLiveData<>();

    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> offlineMode = new MutableLiveData<>(false);
    private final MutableLiveData<Integer> layoutMode = new MutableLiveData<>(0);
    private final MutableLiveData<String> actionMessage = new MutableLiveData<>();
    private String lastQuery = "";

    public CatalogViewModel(
            ShowRepository showRepository,
            WatchlistRepository watchlistRepository,
            UserRepository userRepository,
            ClientStorageContract clientStorage
    ) {
        this.getShowCatalogUseCase = new GetShowCatalogUseCase(showRepository);
        this.searchShowsUseCase = new SearchShowsUseCase(showRepository);
        this.getWatchlistUseCase = new GetWatchlistUseCase(watchlistRepository, userRepository);
        this.toggleWatchlistUseCase = new ToggleWatchlistUseCase(watchlistRepository, userRepository);
        this.clientStorage = clientStorage;

        layoutMode.setValue(clientStorage.getLayoutMode());
        catalogItems.addSource(networkShows, value -> mergeSources());
        catalogItems.addSource(databaseWatchlist, value -> mergeSources());
        catalogItems.addSource(selectedGenre, value -> mergeSources());
        catalogItems.addSource(minRating, value -> mergeSources());

        loadCatalog();
    }

    public LiveData<List<ShowItemState>> getCatalogItems() {
        return catalogItems;
    }

    public LiveData<Boolean> getLoading() {
        return loading;
    }

    public LiveData<Boolean> getOfflineMode() {
        return offlineMode;
    }

    public LiveData<Integer> getLayoutMode() {
        return layoutMode;
    }

    public LiveData<String> getSelectedGenre() {
        return selectedGenre;
    }

    public LiveData<Double> getMinRating() {
        return minRating;
    }

    public LiveData<String> getActionMessage() {
        return actionMessage;
    }

    public void setLayoutMode(int mode) {
        clientStorage.saveLayoutMode(mode);
        layoutMode.setValue(mode);
    }

    public void applyFilters(String genre, double rating) {
        selectedGenre.setValue(genre == null ? "" : genre);
        minRating.setValue(rating);
    }

    public void loadCatalog() {
        lastQuery = "";
        loading.setValue(true);
        executor.execute(() -> {
            List<Show> shows = getShowCatalogUseCase.execute();
            List<WatchlistEntry> watchlist = getWatchlistUseCase.execute();
            offlineMode.postValue(getShowCatalogUseCase.isOfflineFallback());
            networkShows.postValue(shows);
            databaseWatchlist.postValue(watchlist);
            loading.postValue(false);
        });
    }

    public void search(String query) {
        String normalized = query == null ? "" : query.trim();
        lastQuery = normalized;
        loading.setValue(true);
        executor.execute(() -> {
            List<Show> shows = normalized.isEmpty()
                    ? getShowCatalogUseCase.execute()
                    : searchShowsUseCase.execute(normalized);
            offlineMode.postValue(getShowCatalogUseCase.isOfflineFallback());
            networkShows.postValue(shows);
            loading.postValue(false);
        });
    }

    public void refreshWatchlist() {
        executor.execute(() -> databaseWatchlist.postValue(getWatchlistUseCase.execute()));
    }

    public void quickAddToWatchlist(Show show) {
        if (show == null) {
            return;
        }
        executor.execute(() -> {
            boolean saved = toggleWatchlistUseCase.saveStatus(show, WatchStatus.WANT_TO_WATCH);
            if (!saved) {
                actionMessage.postValue("login_required");
            } else {
                databaseWatchlist.postValue(getWatchlistUseCase.execute());
                actionMessage.postValue("saved:" + show.getTitle());
            }
        });
    }

    public void clearActionMessage() {
        actionMessage.setValue(null);
    }

    private void mergeSources() {
        List<Show> fromNetwork = networkShows.getValue();
        List<WatchlistEntry> fromDatabase = databaseWatchlist.getValue();
        String genreFilter = selectedGenre.getValue();
        double minRatingFilter = minRating.getValue() == null ? 0.0 : minRating.getValue();

        Map<Integer, WatchStatus> statusById = new HashMap<>();
        Map<Integer, Show> mergedShows = new LinkedHashMap<>();

        if (fromNetwork != null) {
            for (Show show : fromNetwork) {
                mergedShows.put(show.getId(), show);
            }
        }
        if (fromDatabase != null) {
            for (WatchlistEntry entry : fromDatabase) {
                statusById.put(entry.getShow().getId(), entry.getStatus());
                if (lastQuery.isEmpty() && !mergedShows.containsKey(entry.getShow().getId())) {
                    mergedShows.put(entry.getShow().getId(), entry.getShow());
                }
            }
        }

        List<ShowItemState> result = new ArrayList<>();
        for (Show show : mergedShows.values()) {
            if (!matchesFilters(show, genreFilter, minRatingFilter)) {
                continue;
            }
            result.add(new ShowItemState(show, statusById.get(show.getId())));
        }
        catalogItems.setValue(result);
    }

    private boolean matchesFilters(Show show, String genreFilter, double minRatingFilter) {
        if (show.getRating() < minRatingFilter) {
            return false;
        }
        if (genreFilter == null || genreFilter.trim().isEmpty()) {
            return true;
        }
        for (String genre : show.getGenres()) {
            if (genre.equalsIgnoreCase(genreFilter.trim())) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected void onCleared() {
        executor.shutdownNow();
        super.onCleared();
    }
}
