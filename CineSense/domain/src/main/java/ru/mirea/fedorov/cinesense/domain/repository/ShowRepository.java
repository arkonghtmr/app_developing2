package ru.mirea.fedorov.cinesense.domain.repository;

import java.util.List;

import ru.mirea.fedorov.cinesense.domain.models.Show;

public interface ShowRepository {
    List<Show> getShows();

    List<Show> searchShows(String query);

    Show getShowById(int id);

    boolean isOfflineFallback();
}
