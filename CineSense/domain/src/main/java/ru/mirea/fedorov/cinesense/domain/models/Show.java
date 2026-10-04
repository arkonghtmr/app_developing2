package ru.mirea.fedorov.cinesense.domain.models;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Show {
    private final int id;
    private final String title;
    private final List<String> genres;
    private final double rating;
    private final String premieredYear;
    private final String status;
    private final String networkName;
    private final String imageUrl;
    private final String summary;

    public Show(
            int id,
            String title,
            List<String> genres,
            double rating,
            String premieredYear,
            String status,
            String networkName,
            String imageUrl,
            String summary
    ) {
        this.id = id;
        this.title = title;
        this.genres = genres == null
                ? Collections.emptyList()
                : Collections.unmodifiableList(new ArrayList<>(genres));
        this.rating = rating;
        this.premieredYear = premieredYear == null ? "" : premieredYear;
        this.status = status == null ? "" : status;
        this.networkName = networkName == null ? "" : networkName;
        this.imageUrl = imageUrl == null ? "" : imageUrl;
        this.summary = summary == null ? "" : summary;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public List<String> getGenres() {
        return genres;
    }

    public double getRating() {
        return rating;
    }

    public String getPremieredYear() {
        return premieredYear;
    }

    public String getStatus() {
        return status;
    }

    public String getNetworkName() {
        return networkName;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public String getSummary() {
        return summary;
    }
}
