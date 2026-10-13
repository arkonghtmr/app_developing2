package ru.mirea.fedorov.cinesense.data.remote;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class TvMazeNetworkApi implements NetworkApi {
    private static final String BASE_URL = "https://api.tvmaze.com/";
    private static final int MAX_CATALOG_ITEMS = 40;

    private final TvMazeService service;

    public TvMazeNetworkApi() {
        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(10, TimeUnit.SECONDS)
                .build();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        this.service = retrofit.create(TvMazeService.class);
    }

    @Override
    public List<ShowDto> fetchShows() throws Exception {
        Response<List<TvMazeShowResponse>> response = service.getShows(0).execute();
        if (!response.isSuccessful() || response.body() == null) {
            throw new IllegalStateException("TVMaze HTTP error: " + response.code());
        }
        List<ShowDto> all = new ArrayList<>();
        for (TvMazeShowResponse item : response.body()) {
            if (item == null) {
                continue;
            }
            ShowDto dto = item.toShowDto();
            if (!dto.getImageUrl().isEmpty() && dto.getRating() > 0) {
                all.add(dto);
            }
        }
        Collections.sort(all, Comparator.comparingDouble(ShowDto::getRating).reversed());
        if (all.size() > MAX_CATALOG_ITEMS) {
            return new ArrayList<>(all.subList(0, MAX_CATALOG_ITEMS));
        }
        return all;
    }

    @Override
    public List<ShowDto> searchShows(String query) throws Exception {
        Response<List<TvMazeSearchItemResponse>> response = service.searchShows(query).execute();
        if (!response.isSuccessful() || response.body() == null) {
            throw new IllegalStateException("TVMaze search HTTP error: " + response.code());
        }
        List<ShowDto> result = new ArrayList<>();
        for (TvMazeSearchItemResponse item : response.body()) {
            if (item != null && item.getShow() != null) {
                result.add(item.getShow().toShowDto());
            }
        }
        return result;
    }

    @Override
    public ShowDto fetchShowById(int id) throws Exception {
        Response<TvMazeShowResponse> response = service.getShowById(id).execute();
        if (!response.isSuccessful() || response.body() == null) {
            throw new IllegalStateException("TVMaze show HTTP error: " + response.code());
        }
        return response.body().toShowDto();
    }
}
