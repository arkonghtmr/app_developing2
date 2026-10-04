package ru.mirea.fedorov.cinesense.data.mapper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import ru.mirea.fedorov.cinesense.data.remote.ShowDto;
import ru.mirea.fedorov.cinesense.domain.models.Show;

public final class ShowMapper {
    private ShowMapper() {
    }

    public static Show toDomain(ShowDto dto) {
        String year = "";
        if (dto.getPremiered() != null && dto.getPremiered().length() >= 4) {
            year = dto.getPremiered().substring(0, 4);
        }
        String cleanSummary = stripHtml(dto.getRawSummary());
        return new Show(
                dto.getId(),
                dto.getName() == null ? "Без названия" : dto.getName(),
                dto.getGenres() == null ? Collections.emptyList() : dto.getGenres(),
                dto.getRating(),
                year,
                dto.getStatus() == null ? "" : dto.getStatus(),
                dto.getNetworkName() == null ? "" : dto.getNetworkName(),
                dto.getImageUrl() == null ? "" : dto.getImageUrl(),
                cleanSummary
        );
    }

    public static List<Show> toDomainList(List<ShowDto> dtos) {
        List<Show> result = new ArrayList<>();
        if (dtos == null) {
            return result;
        }
        for (ShowDto dto : dtos) {
            result.add(toDomain(dto));
        }
        return result;
    }

    public static String stripHtml(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return "Описание отсутствует.";
        }
        return raw.replaceAll("<[^>]*>", " ")
                .replace("&amp;", "&")
                .replace("&quot;", "\"")
                .replace("&#39;", "'")
                .replace("&nbsp;", " ")
                .replaceAll("\\s+", " ")
                .trim();
    }
}
