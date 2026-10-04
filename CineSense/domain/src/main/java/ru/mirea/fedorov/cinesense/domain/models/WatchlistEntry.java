package ru.mirea.fedorov.cinesense.domain.models;

public class WatchlistEntry {
    private final Show show;
    private final WatchStatus status;
    private final long addedAt;

    public WatchlistEntry(Show show, WatchStatus status, long addedAt) {
        this.show = show;
        this.status = status;
        this.addedAt = addedAt;
    }

    public Show getShow() {
        return show;
    }

    public WatchStatus getStatus() {
        return status;
    }

    public long getAddedAt() {
        return addedAt;
    }
}
