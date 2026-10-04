package ru.mirea.fedorov.cinesense.domain.models;

public class Review {
    private final long id;
    private final String ownerLogin;
    private final int showId;
    private final String showTitle;
    private final String text;
    private final String sentimentLabel;
    private final float confidence;
    private final long createdAt;

    public Review(
            long id,
            String ownerLogin,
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
