package ru.mirea.fedorov.cinesense.domain.repository;

import ru.mirea.fedorov.cinesense.domain.models.SentimentResult;

public interface SentimentRepository {
    SentimentResult analyze(String reviewText);
}
