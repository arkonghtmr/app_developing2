package ru.mirea.fedorov.cinesense.data.remote;

import java.util.List;

public interface NetworkApi {
    List<ShowDto> fetchShows() throws Exception;

    List<ShowDto> searchShows(String query) throws Exception;

    ShowDto fetchShowById(int id) throws Exception;
}
