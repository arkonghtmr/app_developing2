package ru.mirea.fedorov.cinesense.data.mapper;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import ru.mirea.fedorov.cinesense.data.model.WatchlistShowEntity;
import ru.mirea.fedorov.cinesense.domain.models.Show;
import ru.mirea.fedorov.cinesense.domain.models.WatchStatus;
import ru.mirea.fedorov.cinesense.domain.models.WatchlistEntry;

public final class WatchlistMapper {
    private WatchlistMapper() {
    }

    public static WatchlistShowEntity toEntity(
            String ownerLogin,
            Show show,
            WatchStatus status,
            long addedAt
    ) {
        StringBuilder genres = new StringBuilder();
        List<String> list = show.getGenres();
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) {
                genres.append(',');
            }
            genres.append(list.get(i));
        }
        return new WatchlistShowEntity(
                ownerLogin,
                show.getId(),
                show.getTitle(),
                genres.toString(),
                show.getRating(),
                show.getPremieredYear(),
                show.getStatus(),
                show.getNetworkName(),
                show.getImageUrl(),
                show.getSummary(),
                status.name(),
                addedAt
        );
    }

    public static WatchlistEntry toDomain(WatchlistShowEntity entity) {
        List<String> genres = Collections.emptyList();
        if (entity.getGenresCsv() != null && !entity.getGenresCsv().trim().isEmpty()) {
            genres = new ArrayList<>(Arrays.asList(entity.getGenresCsv().split(",")));
        }
        Show show = new Show(
                entity.getShowId(),
                entity.getTitle(),
                genres,
                entity.getRating(),
                entity.getPremieredYear(),
                entity.getShowStatus(),
                entity.getNetworkName(),
                entity.getImageUrl(),
                entity.getSummary()
        );
        WatchStatus status;
        try {
            status = WatchStatus.valueOf(entity.getWatchStatus());
        } catch (Exception ignored) {
            status = WatchStatus.WANT_TO_WATCH;
        }
        return new WatchlistEntry(show, status, entity.getAddedAt());
    }
}
