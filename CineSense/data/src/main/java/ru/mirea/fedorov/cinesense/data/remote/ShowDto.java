package ru.mirea.fedorov.cinesense.data.remote;

import java.util.List;

public class ShowDto {
    private final int id;
    private final String name;
    private final List<String> genres;
    private final double rating;
    private final String premiered;
    private final String status;
    private final String networkName;
    private final String imageUrl;
    private final String rawSummary;

    public ShowDto(
            int id,
            String name,
            List<String> genres,
            double rating,
            String premiered,
            String status,
            String networkName,
            String imageUrl,
            String rawSummary
    ) {
        this.id = id;
        this.name = name;
        this.genres = genres;
        this.rating = rating;
        this.premiered = premiered;
        this.status = status;
        this.networkName = networkName;
        this.imageUrl = imageUrl;
        this.rawSummary = rawSummary;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public List<String> getGenres() {
        return genres;
    }

    public double getRating() {
        return rating;
    }

    public String getPremiered() {
        return premiered;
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

    public String getRawSummary() {
        return rawSummary;
    }
}
