package ru.mirea.fedorov.cinesense.domain;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.List;

import ru.mirea.fedorov.cinesense.data.repository.ReviewRepositoryImpl;
import ru.mirea.fedorov.cinesense.data.repository.SentimentRepositoryImpl;
import ru.mirea.fedorov.cinesense.data.repository.ShowRepositoryImpl;
import ru.mirea.fedorov.cinesense.data.repository.WatchlistRepositoryImpl;
import ru.mirea.fedorov.cinesense.domain.models.AuthOutcome;
import ru.mirea.fedorov.cinesense.domain.models.Review;
import ru.mirea.fedorov.cinesense.domain.models.SentimentResult;
import ru.mirea.fedorov.cinesense.domain.models.Show;
import ru.mirea.fedorov.cinesense.domain.models.User;
import ru.mirea.fedorov.cinesense.domain.models.WatchStatus;
import ru.mirea.fedorov.cinesense.domain.repository.UserRepository;
import ru.mirea.fedorov.cinesense.domain.usecases.AnalyzeSentimentUseCase;
import ru.mirea.fedorov.cinesense.domain.usecases.GetShowCatalogUseCase;
import ru.mirea.fedorov.cinesense.domain.usecases.GetWatchlistUseCase;
import ru.mirea.fedorov.cinesense.domain.usecases.LoginUserUseCase;
import ru.mirea.fedorov.cinesense.domain.usecases.SaveReviewUseCase;
import ru.mirea.fedorov.cinesense.domain.usecases.ToggleWatchlistUseCase;

public class DomainUseCasesTest {

    private static class InMemoryUserRepo implements UserRepository {
        private User current;

        @Override
        public AuthOutcome login(String login, String password) {
            current = new User(login, login, login + "@cinesense.app");
            return AuthOutcome.success(current);
        }

        @Override
        public AuthOutcome register(String login, String password) {
            current = new User(login, login, login + "@cinesense.app");
            return AuthOutcome.success(current);
        }

        @Override
        public void logout() {
            current = null;
        }

        @Override
        public User getCurrentUser() {
            return current;
        }
    }

    @Test
    public void loginRejectsShortPassword() {
        LoginUserUseCase useCase = new LoginUserUseCase(new InMemoryUserRepo());
        AuthOutcome outcome = useCase.execute("student", "123");
        assertFalse(outcome.isSuccess());
        assertNotNull(outcome.getErrorMessage());
    }

    @Test
    public void guestCannotSaveToWatchlistButUserCan() {
        InMemoryUserRepo userRepo = new InMemoryUserRepo();
        WatchlistRepositoryImpl watchlistRepo = new WatchlistRepositoryImpl();
        List<Show> shows = new GetShowCatalogUseCase(new ShowRepositoryImpl()).execute();
        ToggleWatchlistUseCase toggle = new ToggleWatchlistUseCase(watchlistRepo, userRepo);

        assertFalse(toggle.saveStatus(shows.get(0), WatchStatus.WANT_TO_WATCH));

        userRepo.login("student", "123456");
        assertTrue(toggle.saveStatus(shows.get(0), WatchStatus.WATCHED));
        assertEquals(1, new GetWatchlistUseCase(watchlistRepo, userRepo).execute().size());
    }

    @Test
    public void saveReviewComputesSentimentForUserAndRejectsGuest() {
        InMemoryUserRepo userRepo = new InMemoryUserRepo();
        ReviewRepositoryImpl reviewRepo = new ReviewRepositoryImpl();
        SentimentRepositoryImpl sentimentRepo = new SentimentRepositoryImpl();
        SaveReviewUseCase saveReview = new SaveReviewUseCase(reviewRepo, sentimentRepo, userRepo);

        assertNull(saveReview.execute(169, "Breaking Bad", "Amazing masterpiece!"));

        userRepo.login("student", "123456");
        Review saved = saveReview.execute(169, "Breaking Bad", "Amazing masterpiece!");
        assertNotNull(saved);
        assertEquals("Positive", saved.getSentimentLabel());
    }

    @Test
    public void analyzeSentimentDetectsNegativeReview() {
        AnalyzeSentimentUseCase useCase = new AnalyzeSentimentUseCase(new SentimentRepositoryImpl());
        SentimentResult result = useCase.execute("Boring plot and terrible acting, complete waste of time");
        assertNotNull(result);
        assertFalse(result.isPositive());
    }
}
