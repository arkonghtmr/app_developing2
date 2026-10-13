package ru.mirea.fedorov.cinesense.data.remote;

import com.google.gson.annotations.SerializedName;

public class TvMazeSearchItemResponse {
    @SerializedName("score")
    private double score;

    @SerializedName("show")
    private TvMazeShowResponse show;

    public double getScore() {
        return score;
    }

    public TvMazeShowResponse getShow() {
        return show;
    }
}
