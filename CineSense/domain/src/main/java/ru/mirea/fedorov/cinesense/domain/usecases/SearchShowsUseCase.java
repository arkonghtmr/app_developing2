package ru.mirea.fedorov.cinesense.domain.usecases;

import java.util.List;

import ru.mirea.fedorov.cinesense.domain.models.Show;
import ru.mirea.fedorov.cinesense.domain.repository.ShowRepository;

public class SearchShowsUseCase {
    private final ShowRepository showRepository;

    public SearchShowsUseCase(ShowRepository showRepository) {
        this.showRepository = showRepository;
    }

    public List<Show> execute(String query) {
        if (query == null || query.trim().isEmpty()) {
            return showRepository.getShows();
        }
        return showRepository.searchShows(query.trim());
    }
}
