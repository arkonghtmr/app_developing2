package ru.mirea.fedorov.cinesense.data.repository;

import android.util.Log;

import java.util.ArrayList;
import java.util.List;

import ru.mirea.fedorov.cinesense.data.mapper.ShowMapper;
import ru.mirea.fedorov.cinesense.data.remote.MockNetworkApi;
import ru.mirea.fedorov.cinesense.data.remote.NetworkApi;
import ru.mirea.fedorov.cinesense.data.remote.ShowDto;
import ru.mirea.fedorov.cinesense.domain.models.Show;
import ru.mirea.fedorov.cinesense.domain.repository.ShowRepository;

public class ShowRepositoryImpl implements ShowRepository {
    private static final String TAG = "ShowRepository";

    private final NetworkApi primaryApi;
    private final NetworkApi mockApi;
    private final List<Show> cache = new ArrayList<>();
    private volatile boolean offlineFallback;

    public ShowRepositoryImpl(NetworkApi primaryApi) {
        this.primaryApi = primaryApi;
        this.mockApi = new MockNetworkApi();
    }

    @Override
    public synchronized List<Show> getShows() {
        if (!cache.isEmpty() && !offlineFallback) {
            return new ArrayList<>(cache);
        }
        try {
            List<Show> loaded = ShowMapper.toDomainList(primaryApi.fetchShows());
            if (!loaded.isEmpty()) {
                cache.clear();
                cache.addAll(loaded);
                offlineFallback = primaryApi instanceof MockNetworkApi;
                return new ArrayList<>(cache);
            }
        } catch (Exception networkError) {
            Log.e(TAG, "Primary API error, switching to mock data", networkError);
        }

        offlineFallback = true;
        if (cache.isEmpty()) {
            try {
                cache.addAll(ShowMapper.toDomainList(mockApi.fetchShows()));
            } catch (Exception mockError) {
                Log.e(TAG, "Mock API error", mockError);
            }
        }
        return new ArrayList<>(cache);
    }

    @Override
    public List<Show> searchShows(String query) {
        try {
            List<Show> result = ShowMapper.toDomainList(primaryApi.searchShows(query));
            offlineFallback = primaryApi instanceof MockNetworkApi;
            return result;
        } catch (Exception networkError) {
            Log.e(TAG, "Search failed on primary API, using mock search", networkError);
            offlineFallback = true;
            try {
                return ShowMapper.toDomainList(mockApi.searchShows(query));
            } catch (Exception mockError) {
                return new ArrayList<>();
            }
        }
    }

    @Override
    public synchronized Show getShowById(int id) {
        for (Show show : getShows()) {
            if (show.getId() == id) {
                return show;
            }
        }
        try {
            ShowDto dto = primaryApi.fetchShowById(id);
            if (dto != null) {
                Show show = ShowMapper.toDomain(dto);
                cache.add(show);
                return show;
            }
        } catch (Exception networkError) {
            Log.e(TAG, "Fetch show by id failed", networkError);
        }
        try {
            ShowDto mockDto = mockApi.fetchShowById(id);
            return mockDto == null ? null : ShowMapper.toDomain(mockDto);
        } catch (Exception ignored) {
            return null;
        }
    }

    @Override
    public boolean isOfflineFallback() {
        return offlineFallback;
    }
}
