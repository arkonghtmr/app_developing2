package ru.mirea.fedorov.cinesense.domain.models;

public class SentimentResult {
    private final String label;
    private final float positiveScore;
    private final float negativeScore;
    private final float confidence;
    private final String summary;

    public SentimentResult(
            String label,
            float positiveScore,
            float negativeScore,
            float confidence,
            String summary
    ) {
        this.label = label;
        this.positiveScore = positiveScore;
        this.negativeScore = negativeScore;
        this.confidence = confidence;
        this.summary = summary;
    }

    public String getLabel() {
        return label;
    }

    public float getPositiveScore() {
        return positiveScore;
    }

    public float getNegativeScore() {
        return negativeScore;
    }

    public float getConfidence() {
        return confidence;
    }

    public String getSummary() {
        return summary;
    }

    public boolean isPositive() {
        return "Positive".equalsIgnoreCase(label);
    }
}
