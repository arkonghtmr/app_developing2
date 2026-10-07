package ru.mirea.fedorov.cinesense.presentation;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import ru.mirea.fedorov.cinesense.domain.models.AuthOutcome;
import ru.mirea.fedorov.cinesense.domain.models.User;
import ru.mirea.fedorov.cinesense.domain.repository.ReviewRepository;
import ru.mirea.fedorov.cinesense.domain.repository.UserRepository;
import ru.mirea.fedorov.cinesense.domain.repository.WatchlistRepository;
import ru.mirea.fedorov.cinesense.domain.usecases.GetCurrentUserUseCase;
import ru.mirea.fedorov.cinesense.domain.usecases.GetUserReviewsCountUseCase;
import ru.mirea.fedorov.cinesense.domain.usecases.GetWatchlistUseCase;
import ru.mirea.fedorov.cinesense.domain.usecases.LoginUserUseCase;
import ru.mirea.fedorov.cinesense.domain.usecases.LogoutUserUseCase;
import ru.mirea.fedorov.cinesense.domain.usecases.RegisterUserUseCase;

public class AuthViewModel extends ViewModel {
    private final LoginUserUseCase loginUserUseCase;
    private final RegisterUserUseCase registerUserUseCase;
    private final LogoutUserUseCase logoutUserUseCase;
    private final GetCurrentUserUseCase getCurrentUserUseCase;
    private final GetWatchlistUseCase getWatchlistUseCase;
    private final GetUserReviewsCountUseCase getUserReviewsCountUseCase;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private final MutableLiveData<User> currentUser = new MutableLiveData<>();
    private final MutableLiveData<AuthOutcome> authOutcome = new MutableLiveData<>();
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<Integer> watchlistCount = new MutableLiveData<>(0);
    private final MutableLiveData<Integer> reviewsCount = new MutableLiveData<>(0);

    public AuthViewModel(
            UserRepository userRepository,
            WatchlistRepository watchlistRepository,
            ReviewRepository reviewRepository
    ) {
        this.loginUserUseCase = new LoginUserUseCase(userRepository);
        this.registerUserUseCase = new RegisterUserUseCase(userRepository);
        this.logoutUserUseCase = new LogoutUserUseCase(userRepository);
        this.getCurrentUserUseCase = new GetCurrentUserUseCase(userRepository);
        this.getWatchlistUseCase = new GetWatchlistUseCase(watchlistRepository, userRepository);
        this.getUserReviewsCountUseCase = new GetUserReviewsCountUseCase(reviewRepository, userRepository);
        refreshSession();
    }

    public LiveData<User> getCurrentUser() {
        return currentUser;
    }

    public LiveData<AuthOutcome> getAuthOutcome() {
        return authOutcome;
    }

    public LiveData<Boolean> getLoading() {
        return loading;
    }

    public LiveData<Integer> getWatchlistCount() {
        return watchlistCount;
    }

    public LiveData<Integer> getReviewsCount() {
        return reviewsCount;
    }

    public void login(String login, String password) {
        loading.setValue(true);
        executor.execute(() -> {
            AuthOutcome result = loginUserUseCase.execute(login, password);
            authOutcome.postValue(result);
            loading.postValue(false);
            if (result.isSuccess()) {
                refreshSessionInternal();
            }
        });
    }

    public void register(String login, String password) {
        loading.setValue(true);
        executor.execute(() -> {
            AuthOutcome result = registerUserUseCase.execute(login, password);
            authOutcome.postValue(result);
            loading.postValue(false);
            if (result.isSuccess()) {
                refreshSessionInternal();
            }
        });
    }

    public void logout() {
        executor.execute(() -> {
            logoutUserUseCase.execute();
            refreshSessionInternal();
        });
    }

    public void refreshSession() {
        executor.execute(this::refreshSessionInternal);
    }

    public void consumeAuthOutcome() {
        authOutcome.setValue(null);
    }

    private void refreshSessionInternal() {
        User user = getCurrentUserUseCase.execute();
        currentUser.postValue(user);
        if (user == null) {
            watchlistCount.postValue(0);
            reviewsCount.postValue(0);
        } else {
            watchlistCount.postValue(getWatchlistUseCase.execute().size());
            reviewsCount.postValue(getUserReviewsCountUseCase.execute());
        }
    }

    @Override
    protected void onCleared() {
        executor.shutdownNow();
        super.onCleared();
    }
}
