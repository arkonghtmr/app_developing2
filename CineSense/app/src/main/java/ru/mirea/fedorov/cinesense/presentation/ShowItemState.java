package ru.mirea.fedorov.cinesense.presentation;

import ru.mirea.fedorov.cinesense.domain.models.Show;
import ru.mirea.fedorov.cinesense.domain.models.WatchStatus;

public class ShowItemState {
    private final Show show;
    private final WatchStatus watchStatus;

    public ShowItemState(Show show, WatchStatus watchStatus) {
        this.show = show;
        this.watchStatus = watchStatus;
    }

    public Show getShow() {
        return show;
    }

    public WatchStatus getWatchStatus() {
        return watchStatus;
    }

    public boolean isInWatchlist() {
        return watchStatus != null;
    }
}
