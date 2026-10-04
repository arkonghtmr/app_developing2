package ru.mirea.fedorov.cinesense.data.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;

@Entity(tableName = "watchlist", primaryKeys = {"ownerLogin", "showId"})
public class WatchlistShowEntity {
    @NonNull
    private String ownerLogin;
    private int showId;
    private String title;
    private String genresCsv;
    private double rating;
    private String premieredYear;
    private String showStatus;
    private String networkName;
    private String imageUrl;
    private String summary;
    private String watchStatus;
    private long addedAt;

    public WatchlistShowEntity(
            @NonNull String ownerLogin,
            int showId,
            String title,
            String genresCsv,
            double rating,
            String premieredYear,
            String showStatus,
            String networkName,
            String imageUrl,
            String summary,
            String watchStatus,
            long addedAt
    ) {
        this.ownerLogin = ownerLogin;
        this.showId = showId;
        this.title = title;
        this.genresCsv = genresCsv;
        this.rating = rating;
        this.premieredYear = premieredYear;
        this.showStatus = showStatus;
        this.networkName = networkName;
        this.imageUrl = imageUrl;
        this.summary = summary;
        this.watchStatus = watchStatus;
        this.addedAt = addedAt;
    }

    @NonNull
    public String getOwnerLogin() {
        return ownerLogin;
    }

    public int getShowId() {
        return showId;
    }

    public String getTitle() {
        return title;
    }

    public String getGenresCsv() {
        return genresCsv;
    }

    public double getRating() {
        return rating;
    }

    public String getPremieredYear() {
        return premieredYear;
    }

    public String getShowStatus() {
        return showStatus;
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

    public String getWatchStatus() {
        return watchStatus;
    }

    public long getAddedAt() {
        return addedAt;
    }
}
