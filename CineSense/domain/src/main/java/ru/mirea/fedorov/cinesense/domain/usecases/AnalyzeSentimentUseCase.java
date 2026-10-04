package ru.mirea.fedorov.cinesense.domain.usecases;

import ru.mirea.fedorov.cinesense.domain.models.SentimentResult;
import ru.mirea.fedorov.cinesense.domain.repository.SentimentRepository;

public class AnalyzeSentimentUseCase {
    private final SentimentRepository sentimentRepository;

    public AnalyzeSentimentUseCase(SentimentRepository sentimentRepository) {
        this.sentimentRepository = sentimentRepository;
    }

    public SentimentResult execute(String reviewText) {
        if (reviewText == null || reviewText.trim().isEmpty()) {
            return null;
        }
        return sentimentRepository.analyze(reviewText.trim());
    }
}
