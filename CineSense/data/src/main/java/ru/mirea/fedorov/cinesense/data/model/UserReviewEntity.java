package ru.mirea.fedorov.cinesense.data.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "reviews")
public class UserReviewEntity {
    @PrimaryKey(autoGenerate = true)
    private long id;
    @NonNull
    private String ownerLogin;
    private int showId;
    private String showTitle;
    private String text;
    private String sentimentLabel;
    private float confidence;
    private long createdAt;

    public UserReviewEntity(
            long id,
            @NonNull String ownerLogin,
            int showId,
            String showTitle,
            String text,
            String sentimentLabel,
            float confidence,
            long createdAt
    ) {
        this.id = id;
        this.ownerLogin = ownerLogin;
        this.showId = showId;
        this.showTitle = showTitle;
        this.text = text;
        this.sentimentLabel = sentimentLabel;
        this.confidence = confidence;
        this.createdAt = createdAt;
    }

    public long getId() {
        return id;
    }

    @NonNull
    public String getOwnerLogin() {
        return ownerLogin;
    }

    public int getShowId() {
        return showId;
    }

    public String getShowTitle() {
        return showTitle;
    }

    public String getText() {
        return text;
    }

    public String getSentimentLabel() {
        return sentimentLabel;
    }

    public float getConfidence() {
        return confidence;
    }

    public long getCreatedAt() {
        return createdAt;
    }
}
