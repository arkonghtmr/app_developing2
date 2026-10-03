package ru.mirea.fedorov.cinesense.domain.repository;

import java.util.List;

import ru.mirea.fedorov.cinesense.domain.models.Review;

public interface ReviewRepository {
    List<Review> getReviewsForShow(String ownerLogin, int showId);

    List<Review> getAllUserReviews(String ownerLogin);

    boolean saveReview(Review review);

    boolean deleteReview(long reviewId);
}
