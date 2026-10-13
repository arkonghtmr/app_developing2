package ru.mirea.fedorov.cinesense.data.remote;

import com.google.gson.annotations.SerializedName;

import java.util.Collections;
import java.util.List;

public class TvMazeShowResponse {
    @SerializedName("id")
    private int id;

    @SerializedName("name")
    private String name;

    @SerializedName("genres")
    private List<String> genres;

    @SerializedName("status")
    private String status;

    @SerializedName("premiered")
    private String premiered;

    @SerializedName("rating")
    private Rating rating;

    @SerializedName("network")
    private Channel network;

    @SerializedName("webChannel")
    private Channel webChannel;

    @SerializedName("image")
    private Image image;

    @SerializedName("summary")
    private String summary;

    public static class Rating {
        @SerializedName("average")
        private Double average;

        public double getAverageValue() {
            return average == null ? 0.0 : average;
        }
    }

    public static class Channel {
        @SerializedName("name")
        private String name;

        public String getName() {
            return name == null ? "" : name;
        }
    }

    public static class Image {
        @SerializedName("medium")
        private String medium;

        @SerializedName("original")
        private String original;

        public String getBestUrl() {
            if (medium != null && !medium.isEmpty()) {
                return medium;
            }
            return original == null ? "" : original;
        }
    }

    public ShowDto toShowDto() {
        double ratingValue = rating == null ? 0.0 : rating.getAverageValue();
        String channelName = "";
        if (network != null && !network.getName().isEmpty()) {
            channelName = network.getName();
        } else if (webChannel != null && !webChannel.getName().isEmpty()) {
            channelName = webChannel.getName();
        }
        String imageUrl = image == null ? "" : image.getBestUrl();
        return new ShowDto(
                id,
                name == null ? "" : name,
                genres == null ? Collections.emptyList() : genres,
                ratingValue,
                premiered == null ? "" : premiered,
                status == null ? "" : status,
                channelName,
                imageUrl,
                summary == null ? "" : summary
        );
    }
}
