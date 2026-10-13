package ru.mirea.fedorov.cinesense.data.remote;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface TvMazeService {
    @GET("shows")
    Call<List<TvMazeShowResponse>> getShows(@Query("page") int page);

    @GET("search/shows")
    Call<List<TvMazeSearchItemResponse>> searchShows(@Query("q") String query);

    @GET("shows/{id}")
    Call<TvMazeShowResponse> getShowById(@Path("id") int id);
}
