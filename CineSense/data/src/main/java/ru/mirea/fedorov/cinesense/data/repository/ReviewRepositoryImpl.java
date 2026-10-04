package ru.mirea.fedorov.cinesense.data.repository;

import java.util.ArrayList;
import java.util.List;

import ru.mirea.fedorov.cinesense.data.dao.ReviewDao;
import ru.mirea.fedorov.cinesense.data.mapper.ReviewMapper;
import ru.mirea.fedorov.cinesense.data.model.UserReviewEntity;
import ru.mirea.fedorov.cinesense.domain.models.Review;
import ru.mirea.fedorov.cinesense.domain.repository.ReviewRepository;

public class ReviewRepositoryImpl implements ReviewRepository {
    private final ReviewDao reviewDao;

    public ReviewRepositoryImpl(ReviewDao reviewDao) {
        this.reviewDao = reviewDao;
    }

    @Override
    public List<Review> getReviewsForShow(String ownerLogin, int showId) {
        List<UserReviewEntity> entities = reviewDao.getForShow(ownerLogin, showId);
        List<Review> result = new ArrayList<>();
        for (UserReviewEntity entity : entities) {
            result.add(ReviewMapper.toDomain(entity));
        }
        return result;
    }

    @Override
    public List<Review> getAllUserReviews(String ownerLogin) {
        List<UserReviewEntity> entities = reviewDao.getAllForUser(ownerLogin);
        List<Review> result = new ArrayList<>();
        for (UserReviewEntity entity : entities) {
            result.add(ReviewMapper.toDomain(entity));
        }
        return result;
    }

    @Override
    public boolean saveReview(Review review) {
        return reviewDao.insert(ReviewMapper.toEntity(review)) > 0;
    }

    @Override
    public boolean deleteReview(long reviewId) {
        return reviewDao.deleteById(reviewId) > 0;
    }
}
