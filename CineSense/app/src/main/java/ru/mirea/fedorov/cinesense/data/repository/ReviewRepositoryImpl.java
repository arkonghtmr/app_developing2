package ru.mirea.fedorov.cinesense.data.repository;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import ru.mirea.fedorov.cinesense.domain.models.Review;
import ru.mirea.fedorov.cinesense.domain.repository.ReviewRepository;

public class ReviewRepositoryImpl implements ReviewRepository {
    private final List<Review> reviews = new ArrayList<>();
    private final AtomicLong idGenerator = new AtomicLong(1L);

    @Override
    public synchronized List<Review> getReviewsForShow(String ownerLogin, int showId) {
        List<Review> result = new ArrayList<>();
        for (Review review : reviews) {
            if (review.getOwnerLogin().equals(ownerLogin) && review.getShowId() == showId) {
                result.add(review);
            }
        }
        return result;
    }

    @Override
    public synchronized List<Review> getAllUserReviews(String ownerLogin) {
        List<Review> result = new ArrayList<>();
        for (Review review : reviews) {
            if (review.getOwnerLogin().equals(ownerLogin)) {
                result.add(review);
            }
        }
        return result;
    }

    @Override
    public synchronized boolean saveReview(Review review) {
        long assignedId = review.getId() > 0 ? review.getId() : idGenerator.getAndIncrement();
        reviews.add(0, new Review(
                assignedId,
                review.getOwnerLogin(),
                review.getShowId(),
                review.getShowTitle(),
                review.getText(),
                review.getSentimentLabel(),
                review.getConfidence(),
                review.getCreatedAt()
        ));
        return true;
    }

    @Override
    public synchronized boolean deleteReview(long reviewId) {
        Iterator<Review> iterator = reviews.iterator();
        while (iterator.hasNext()) {
            if (iterator.next().getId() == reviewId) {
                iterator.remove();
                return true;
            }
        }
        return false;
    }
}
