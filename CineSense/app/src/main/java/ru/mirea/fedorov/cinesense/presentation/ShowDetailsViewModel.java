package ru.mirea.fedorov.cinesense.presentation;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import ru.mirea.fedorov.cinesense.domain.models.Review;
import ru.mirea.fedorov.cinesense.domain.models.Show;
import ru.mirea.fedorov.cinesense.domain.models.WatchStatus;
import ru.mirea.fedorov.cinesense.domain.repository.ReviewRepository;
import ru.mirea.fedorov.cinesense.domain.repository.SentimentRepository;
import ru.mirea.fedorov.cinesense.domain.repository.ShowRepository;
import ru.mirea.fedorov.cinesense.domain.repository.UserRepository;
import ru.mirea.fedorov.cinesense.domain.repository.WatchlistRepository;
import ru.mirea.fedorov.cinesense.domain.usecases.GetCurrentUserUseCase;
import ru.mirea.fedorov.cinesense.domain.usecases.GetShowDetailsUseCase;
import ru.mirea.fedorov.cinesense.domain.usecases.GetShowReviewsUseCase;
import ru.mirea.fedorov.cinesense.domain.usecases.GetWatchStatusUseCase;
import ru.mirea.fedorov.cinesense.domain.usecases.SaveReviewUseCase;
import ru.mirea.fedorov.cinesense.domain.usecases.ToggleWatchlistUseCase;

public class ShowDetailsViewModel extends ViewModel {
    private final GetShowDetailsUseCase getShowDetailsUseCase;
    private final GetWatchStatusUseCase getWatchStatusUseCase;
    private final ToggleWatchlistUseCase toggleWatchlistUseCase;
    private final GetShowReviewsUseCase getShowReviewsUseCase;
    private final SaveReviewUseCase saveReviewUseCase;
    private final GetCurrentUserUseCase getCurrentUserUseCase;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private final MutableLiveData<Show> show = new MutableLiveData<>();
    private final MutableLiveData<WatchStatus> watchStatus = new MutableLiveData<>();
    private final MutableLiveData<List<Review>> reviews = new MutableLiveData<>(Collections.emptyList());
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<String> message = new MutableLiveData<>();

    public ShowDetailsViewModel(
            ShowRepository showRepository,
            WatchlistRepository watchlistRepository,
            ReviewRepository reviewRepository,
            SentimentRepository sentimentRepository,
            UserRepository userRepository
    ) {
        this.getShowDetailsUseCase = new GetShowDetailsUseCase(showRepository);
        this.getWatchStatusUseCase = new GetWatchStatusUseCase(watchlistRepository, userRepository);
        this.toggleWatchlistUseCase = new ToggleWatchlistUseCase(watchlistRepository, userRepository);
        this.getShowReviewsUseCase = new GetShowReviewsUseCase(reviewRepository, userRepository);
        this.saveReviewUseCase = new SaveReviewUseCase(reviewRepository, sentimentRepository, userRepository);
        this.getCurrentUserUseCase = new GetCurrentUserUseCase(userRepository);
    }

    public LiveData<Show> getShow() {
        return show;
    }

    public LiveData<WatchStatus> getWatchStatus() {
        return watchStatus;
    }

    public LiveData<List<Review>> getReviews() {
        return reviews;
    }

    public LiveData<Boolean> getLoading() {
        return loading;
    }

    public LiveData<String> getMessage() {
        return message;
    }

    public void load(int showId) {
        loading.setValue(true);
        executor.execute(() -> {
            Show loaded = getShowDetailsUseCase.execute(showId);
            show.postValue(loaded);
            if (loaded != null) {
                watchStatus.postValue(getWatchStatusUseCase.execute(showId));
                reviews.postValue(getShowReviewsUseCase.execute(showId));
            }
            loading.postValue(false);
        });
    }

    public void setStatus(WatchStatus status) {
        Show current = show.getValue();
        if (current == null) {
            return;
        }
        executor.execute(() -> {
            if (getCurrentUserUseCase.execute() == null) {
                message.postValue("login_required");
                return;
            }
            boolean saved = toggleWatchlistUseCase.saveStatus(current, status);
            if (saved) {
                watchStatus.postValue(status);
                message.postValue("status_updated");
            }
        });
    }

    public void removeFromWatchlist() {
        Show current = show.getValue();
        if (current == null) {
            return;
        }
        executor.execute(() -> {
            if (getCurrentUserUseCase.execute() == null) {
                message.postValue("login_required");
                return;
            }
            if (toggleWatchlistUseCase.remove(current.getId())) {
                watchStatus.postValue(null);
                message.postValue("removed");
            }
        });
    }

    public void addReview(String reviewText) {
        Show current = show.getValue();
        if (current == null) {
            return;
        }
        executor.execute(() -> {
            if (getCurrentUserUseCase.execute() == null) {
                message.postValue("login_required");
                return;
            }
            if (reviewText == null || reviewText.trim().isEmpty()) {
                message.postValue("empty_review");
                return;
            }
            Review saved = saveReviewUseCase.execute(current.getId(), current.getTitle(), reviewText);
            if (saved != null) {
                reviews.postValue(getShowReviewsUseCase.execute(current.getId()));
                message.postValue("review_saved:" + saved.getSentimentLabel());
            }
        });
    }

    public void clearMessage() {
        message.setValue(null);
    }

    @Override
    protected void onCleared() {
        executor.shutdownNow();
        super.onCleared();
    }
}
