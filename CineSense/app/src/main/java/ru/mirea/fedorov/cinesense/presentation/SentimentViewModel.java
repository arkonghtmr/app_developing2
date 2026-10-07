package ru.mirea.fedorov.cinesense.presentation;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import ru.mirea.fedorov.cinesense.domain.models.Review;
import ru.mirea.fedorov.cinesense.domain.models.SentimentResult;
import ru.mirea.fedorov.cinesense.domain.repository.ReviewRepository;
import ru.mirea.fedorov.cinesense.domain.repository.SentimentRepository;
import ru.mirea.fedorov.cinesense.domain.repository.UserRepository;
import ru.mirea.fedorov.cinesense.domain.usecases.AnalyzeSentimentUseCase;
import ru.mirea.fedorov.cinesense.domain.usecases.GetCurrentUserUseCase;
import ru.mirea.fedorov.cinesense.domain.usecases.SaveReviewUseCase;

public class SentimentViewModel extends ViewModel {
    private final AnalyzeSentimentUseCase analyzeSentimentUseCase;
    private final SaveReviewUseCase saveReviewUseCase;
    private final GetCurrentUserUseCase getCurrentUserUseCase;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private final MutableLiveData<SentimentResult> result = new MutableLiveData<>();
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<String> message = new MutableLiveData<>();
    private final MutableLiveData<String> lastAnalyzedText = new MutableLiveData<>("");

    public SentimentViewModel(
            SentimentRepository sentimentRepository,
            ReviewRepository reviewRepository,
            UserRepository userRepository
    ) {
        this.analyzeSentimentUseCase = new AnalyzeSentimentUseCase(sentimentRepository);
        this.saveReviewUseCase = new SaveReviewUseCase(reviewRepository, sentimentRepository, userRepository);
        this.getCurrentUserUseCase = new GetCurrentUserUseCase(userRepository);
    }

    public LiveData<SentimentResult> getResult() {
        return result;
    }

    public LiveData<Boolean> getLoading() {
        return loading;
    }

    public LiveData<String> getMessage() {
        return message;
    }

    public LiveData<String> getLastAnalyzedText() {
        return lastAnalyzedText;
    }

    public void analyze(String text) {
        if (text == null || text.trim().isEmpty()) {
            message.setValue("empty_text");
            return;
        }
        String trimmed = text.trim();
        lastAnalyzedText.setValue(trimmed);
        loading.setValue(true);
        executor.execute(() -> {
            SentimentResult analyzed = analyzeSentimentUseCase.execute(trimmed);
            result.postValue(analyzed);
            loading.postValue(false);
        });
    }

    public void saveAnalyzedReview(int showId, String showTitle) {
        String text = lastAnalyzedText.getValue();
        if (text == null || text.trim().isEmpty()) {
            message.setValue("empty_text");
            return;
        }
        executor.execute(() -> {
            if (getCurrentUserUseCase.execute() == null) {
                message.postValue("login_required");
                return;
            }
            Review saved = saveReviewUseCase.execute(showId, showTitle, text);
            if (saved != null) {
                message.postValue("saved:" + showTitle);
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
