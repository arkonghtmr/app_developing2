package ru.mirea.fedorov.cinesense.data.mapper;

import ru.mirea.fedorov.cinesense.data.model.UserReviewEntity;
import ru.mirea.fedorov.cinesense.domain.models.Review;

public final class ReviewMapper {
    private ReviewMapper() {
    }

    public static UserReviewEntity toEntity(Review review) {
        return new UserReviewEntity(
                review.getId(),
                review.getOwnerLogin(),
                review.getShowId(),
                review.getShowTitle(),
                review.getText(),
                review.getSentimentLabel(),
                review.getConfidence(),
                review.getCreatedAt()
        );
    }

    public static Review toDomain(UserReviewEntity entity) {
        return new Review(
                entity.getId(),
                entity.getOwnerLogin(),
                entity.getShowId(),
                entity.getShowTitle(),
                entity.getText(),
                entity.getSentimentLabel(),
                entity.getConfidence(),
                entity.getCreatedAt()
        );
    }
}
