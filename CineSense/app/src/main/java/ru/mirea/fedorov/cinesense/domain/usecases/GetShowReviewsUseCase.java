package ru.mirea.fedorov.cinesense.domain.usecases;

import java.util.Collections;
import java.util.List;

import ru.mirea.fedorov.cinesense.domain.models.Review;
import ru.mirea.fedorov.cinesense.domain.models.User;
import ru.mirea.fedorov.cinesense.domain.repository.ReviewRepository;
import ru.mirea.fedorov.cinesense.domain.repository.UserRepository;

public class GetShowReviewsUseCase {
    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;

    public GetShowReviewsUseCase(
            ReviewRepository reviewRepository,
            UserRepository userRepository
    ) {
        this.reviewRepository = reviewRepository;
        this.userRepository = userRepository;
    }

    public List<Review> execute(int showId) {
        User currentUser = userRepository.getCurrentUser();
        if (currentUser == null || showId <= 0) {
            return Collections.emptyList();
        }
        return reviewRepository.getReviewsForShow(currentUser.getLogin(), showId);
    }
}
