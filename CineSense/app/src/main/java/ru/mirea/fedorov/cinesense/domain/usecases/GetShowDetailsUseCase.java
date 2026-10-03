package ru.mirea.fedorov.cinesense.domain.usecases;

import ru.mirea.fedorov.cinesense.domain.models.Show;
import ru.mirea.fedorov.cinesense.domain.repository.ShowRepository;

public class GetShowDetailsUseCase {
    private final ShowRepository showRepository;

    public GetShowDetailsUseCase(ShowRepository showRepository) {
        this.showRepository = showRepository;
    }

    public Show execute(int showId) {
        if (showId <= 0) {
            return null;
        }
        return showRepository.getShowById(showId);
    }
}
