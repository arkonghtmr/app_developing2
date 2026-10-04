package ru.mirea.fedorov.cinesense.domain.usecases;

import ru.mirea.fedorov.cinesense.domain.models.Review;
import ru.mirea.fedorov.cinesense.domain.models.SentimentResult;
import ru.mirea.fedorov.cinesense.domain.models.User;
import ru.mirea.fedorov.cinesense.domain.repository.ReviewRepository;
import ru.mirea.fedorov.cinesense.domain.repository.SentimentRepository;
import ru.mirea.fedorov.cinesense.domain.repository.UserRepository;

public class SaveReviewUseCase {
    private final ReviewRepository reviewRepository;
    private final SentimentRepository sentimentRepository;
    private final UserRepository userRepository;

    public SaveReviewUseCase(
            ReviewRepository reviewRepository,
            SentimentRepository sentimentRepository,
            UserRepository userRepository
    ) {
        this.reviewRepository = reviewRepository;
        this.sentimentRepository = sentimentRepository;
        this.userRepository = userRepository;
    }

    public Review execute(int showId, String showTitle, String text) {
        User currentUser = userRepository.getCurrentUser();
        if (currentUser == null || text == null || text.trim().isEmpty()) {
            return null;
        }
        String trimmed = text.trim();
        SentimentResult sentiment = sentimentRepository.analyze(trimmed);
        String label = sentiment != null ? sentiment.getLabel() : "Neutral";
        float confidence = sentiment != null ? sentiment.getConfidence() : 0.5f;

        Review review = new Review(
                0L,
                currentUser.getLogin(),
                showId,
                showTitle == null ? "" : showTitle,
                trimmed,
                label,
                confidence,
                System.currentTimeMillis()
        );
        boolean saved = reviewRepository.saveReview(review);
        return saved ? review : null;
    }
}
