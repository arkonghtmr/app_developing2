package ru.mirea.fedorov.cinesense.domain.usecases;

import ru.mirea.fedorov.cinesense.domain.models.User;
import ru.mirea.fedorov.cinesense.domain.repository.ReviewRepository;
import ru.mirea.fedorov.cinesense.domain.repository.UserRepository;

public class GetUserReviewsCountUseCase {
    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;

    public GetUserReviewsCountUseCase(
            ReviewRepository reviewRepository,
            UserRepository userRepository
    ) {
        this.reviewRepository = reviewRepository;
        this.userRepository = userRepository;
    }

    public int execute() {
        User currentUser = userRepository.getCurrentUser();
        if (currentUser == null) {
            return 0;
        }
        return reviewRepository.getAllUserReviews(currentUser.getLogin()).size();
    }
}
