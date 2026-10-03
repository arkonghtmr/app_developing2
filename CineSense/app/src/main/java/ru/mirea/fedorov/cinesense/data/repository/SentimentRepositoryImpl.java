package ru.mirea.fedorov.cinesense.data.repository;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import ru.mirea.fedorov.cinesense.domain.models.SentimentResult;
import ru.mirea.fedorov.cinesense.domain.repository.SentimentRepository;

public class SentimentRepositoryImpl implements SentimentRepository {
    private static final List<String> POSITIVE_WORDS = Arrays.asList(
            "great", "amazing", "awesome", "love", "loved", "excellent", "brilliant",
            "fantastic", "best", "good", "masterpiece", "compelling", "wonderful", "enjoyed"
    );
    private static final List<String> NEGATIVE_WORDS = Arrays.asList(
            "bad", "boring", "terrible", "awful", "worst", "hate", "hated",
            "waste", "poor", "slow", "disappointing", "weak", "horrible", "dull"
    );

    @Override
    public SentimentResult analyze(String reviewText) {
        String lower = reviewText.toLowerCase(Locale.ROOT);
        int pos = 0;
        int neg = 0;
        for (String word : POSITIVE_WORDS) {
            if (lower.contains(word)) {
                pos++;
            }
        }
        for (String word : NEGATIVE_WORDS) {
            if (lower.contains(word)) {
                neg++;
            }
        }
        float positiveScore;
        if (pos == 0 && neg == 0) {
            positiveScore = 0.55f;
        } else {
            positiveScore = (float) pos / (pos + neg);
            positiveScore = Math.max(0.08f, Math.min(0.94f, positiveScore));
        }
        float negativeScore = 1.0f - positiveScore;
        boolean isPositive = positiveScore >= negativeScore;
        String label = isPositive ? "Positive" : "Negative";
        float confidence = isPositive ? positiveScore : negativeScore;
        String summary = String.format(
                Locale.US,
                "Stub-анализатор (до TFLite): Positive %.0f%% / Negative %.0f%%",
                positiveScore * 100f,
                negativeScore * 100f
        );
        return new SentimentResult(label, positiveScore, negativeScore, confidence, summary);
    }
}
