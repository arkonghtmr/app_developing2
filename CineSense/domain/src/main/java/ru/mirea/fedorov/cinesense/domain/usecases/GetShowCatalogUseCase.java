package ru.mirea.fedorov.cinesense.domain.usecases;

import java.util.List;

import ru.mirea.fedorov.cinesense.domain.models.Show;
import ru.mirea.fedorov.cinesense.domain.repository.ShowRepository;

public class GetShowCatalogUseCase {
    private final ShowRepository showRepository;

    public GetShowCatalogUseCase(ShowRepository showRepository) {
        this.showRepository = showRepository;
    }

    public List<Show> execute() {
        return showRepository.getShows();
    }

    public boolean isOfflineFallback() {
        return showRepository.isOfflineFallback();
    }
}
