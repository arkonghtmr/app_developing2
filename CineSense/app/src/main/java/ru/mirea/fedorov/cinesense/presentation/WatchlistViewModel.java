package ru.mirea.fedorov.cinesense.presentation;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import ru.mirea.fedorov.cinesense.domain.models.WatchStatus;
import ru.mirea.fedorov.cinesense.domain.models.WatchlistEntry;
import ru.mirea.fedorov.cinesense.domain.repository.UserRepository;
import ru.mirea.fedorov.cinesense.domain.repository.WatchlistRepository;
import ru.mirea.fedorov.cinesense.domain.usecases.GetCurrentUserUseCase;
import ru.mirea.fedorov.cinesense.domain.usecases.GetWatchlistUseCase;
import ru.mirea.fedorov.cinesense.domain.usecases.ToggleWatchlistUseCase;

public class WatchlistViewModel extends ViewModel {
    private final GetWatchlistUseCase getWatchlistUseCase;
    private final ToggleWatchlistUseCase toggleWatchlistUseCase;
    private final GetCurrentUserUseCase getCurrentUserUseCase;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private final MutableLiveData<List<WatchlistEntry>> allEntries =
            new MutableLiveData<>(Collections.emptyList());
    private final MutableLiveData<WatchStatus> filterStatus = new MutableLiveData<>(null);
    private final MediatorLiveData<List<WatchlistEntry>> filteredEntries = new MediatorLiveData<>();
    private final MutableLiveData<Boolean> guestMode = new MutableLiveData<>(true);

    public WatchlistViewModel(
            WatchlistRepository watchlistRepository,
            UserRepository userRepository
    ) {
        this.getWatchlistUseCase = new GetWatchlistUseCase(watchlistRepository, userRepository);
        this.toggleWatchlistUseCase = new ToggleWatchlistUseCase(watchlistRepository, userRepository);
        this.getCurrentUserUseCase = new GetCurrentUserUseCase(userRepository);

        filteredEntries.addSource(allEntries, value -> applyFilter());
        filteredEntries.addSource(filterStatus, value -> applyFilter());
        load();
    }

    public LiveData<List<WatchlistEntry>> getFilteredEntries() {
        return filteredEntries;
    }

    public LiveData<WatchStatus> getFilterStatus() {
        return filterStatus;
    }

    public LiveData<Boolean> getGuestMode() {
        return guestMode;
    }

    public void setFilter(WatchStatus status) {
        filterStatus.setValue(status);
    }

    public void load() {
        executor.execute(() -> {
            boolean isGuest = getCurrentUserUseCase.execute() == null;
            guestMode.postValue(isGuest);
            allEntries.postValue(isGuest ? Collections.emptyList() : getWatchlistUseCase.execute());
        });
    }

    public void remove(int showId) {
        executor.execute(() -> {
            if (toggleWatchlistUseCase.remove(showId)) {
                allEntries.postValue(getWatchlistUseCase.execute());
            }
        });
    }

    private void applyFilter() {
        List<WatchlistEntry> entries = allEntries.getValue();
        WatchStatus filter = filterStatus.getValue();
        if (entries == null) {
            filteredEntries.setValue(Collections.emptyList());
            return;
        }
        if (filter == null) {
            filteredEntries.setValue(new ArrayList<>(entries));
            return;
        }
        List<WatchlistEntry> result = new ArrayList<>();
        for (WatchlistEntry entry : entries) {
            if (entry.getStatus() == filter) {
                result.add(entry);
            }
        }
        filteredEntries.setValue(result);
    }

    @Override
    protected void onCleared() {
        executor.shutdownNow();
        super.onCleared();
    }
}
