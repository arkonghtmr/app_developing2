package ru.mirea.fedorov.cinesense.domain;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import ru.mirea.fedorov.cinesense.domain.models.AuthOutcome;
import ru.mirea.fedorov.cinesense.domain.models.Review;
import ru.mirea.fedorov.cinesense.domain.models.SentimentResult;
import ru.mirea.fedorov.cinesense.domain.models.Show;
import ru.mirea.fedorov.cinesense.domain.models.User;
import ru.mirea.fedorov.cinesense.domain.models.WatchStatus;
import ru.mirea.fedorov.cinesense.domain.models.WatchlistEntry;
import ru.mirea.fedorov.cinesense.domain.repository.ReviewRepository;
import ru.mirea.fedorov.cinesense.domain.repository.SentimentRepository;
import ru.mirea.fedorov.cinesense.domain.repository.UserRepository;
import ru.mirea.fedorov.cinesense.domain.repository.WatchlistRepository;
import ru.mirea.fedorov.cinesense.domain.usecases.AnalyzeSentimentUseCase;
import ru.mirea.fedorov.cinesense.domain.usecases.GetWatchlistUseCase;
import ru.mirea.fedorov.cinesense.domain.usecases.LoginUserUseCase;
import ru.mirea.fedorov.cinesense.domain.usecases.RegisterUserUseCase;
import ru.mirea.fedorov.cinesense.domain.usecases.SaveReviewUseCase;
import ru.mirea.fedorov.cinesense.domain.usecases.ToggleWatchlistUseCase;

public class DomainUseCasesTest {

    private static class FakeUserRepo implements UserRepository {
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

    private static class FakeWatchlistRepo implements WatchlistRepository {
        private final Map<Integer, WatchlistEntry> entries = new LinkedHashMap<>();

        @Override
        public List<WatchlistEntry> getWatchlist(String ownerLogin) {
            return new ArrayList<>(entries.values());
        }

        @Override
        public boolean addOrUpdate(String ownerLogin, Show show, WatchStatus status) {
            entries.put(show.getId(), new WatchlistEntry(show, status, System.currentTimeMillis()));
            return true;
        }

        @Override
        public boolean remove(String ownerLogin, int showId) {
            return entries.remove(showId) != null;
        }

        @Override
        public WatchStatus getStatus(String ownerLogin, int showId) {
            WatchlistEntry entry = entries.get(showId);
            return entry == null ? null : entry.getStatus();
        }
    }

    private static class FakeReviewRepo implements ReviewRepository {
        private final List<Review> saved = new ArrayList<>();

        @Override
        public List<Review> getReviewsForShow(String ownerLogin, int showId) {
            return new ArrayList<>(saved);
        }

        @Override
        public List<Review> getAllUserReviews(String ownerLogin) {
            return new ArrayList<>(saved);
        }

        @Override
        public boolean saveReview(Review review) {
            saved.add(review);
            return true;
        }

        @Override
        public boolean deleteReview(long reviewId) {
            return false;
        }
    }

    private static final SentimentRepository FAKE_SENTIMENT = text -> {
        boolean positive = text.toLowerCase().contains("great") || text.toLowerCase().contains("amazing");
        float pos = positive ? 0.91f : 0.12f;
        float neg = 1f - pos;
        return new SentimentResult(positive ? "Positive" : "Negative", pos, neg, Math.max(pos, neg), "fake");
    };

    private Show sampleShow() {
        return new Show(
                169,
                "Breaking Bad",
                Arrays.asList("Drama", "Crime"),
                9.2,
                "2008",
                "Ended",
                "AMC",
                "",
                "Chemistry teacher story"
        );
    }

    @Test
    public void loginAndRegisterValidateCredentials() {
        FakeUserRepo userRepo = new FakeUserRepo();
        assertFalse(new LoginUserUseCase(userRepo).execute("", "123456").isSuccess());
        assertFalse(new LoginUserUseCase(userRepo).execute("student", "123").isSuccess());
        assertFalse(new RegisterUserUseCase(userRepo).execute("ab", "123456").isSuccess());
        assertTrue(new RegisterUserUseCase(userRepo).execute("student", "123456").isSuccess());
    }

    @Test
    public void guestCannotSaveToWatchlistButUserCan() {
        FakeUserRepo userRepo = new FakeUserRepo();
        FakeWatchlistRepo watchlistRepo = new FakeWatchlistRepo();
        ToggleWatchlistUseCase toggle = new ToggleWatchlistUseCase(watchlistRepo, userRepo);

        assertFalse(toggle.saveStatus(sampleShow(), WatchStatus.WANT_TO_WATCH));

        userRepo.login("student", "123456");
        assertTrue(toggle.saveStatus(sampleShow(), WatchStatus.WATCHED));
        assertEquals(1, new GetWatchlistUseCase(watchlistRepo, userRepo).execute().size());
    }

    @Test
    public void saveReviewRunsSentimentAndRejectsGuest() {
        FakeUserRepo userRepo = new FakeUserRepo();
        FakeReviewRepo reviewRepo = new FakeReviewRepo();
        SaveReviewUseCase saveReview = new SaveReviewUseCase(reviewRepo, FAKE_SENTIMENT, userRepo);

        assertNull(saveReview.execute(169, "Breaking Bad", "Amazing series!"));

        userRepo.login("student", "123456");
        Review saved = saveReview.execute(169, "Breaking Bad", "Amazing series!");
        assertNotNull(saved);
        assertEquals("Positive", saved.getSentimentLabel());
    }

    @Test
    public void analyzeSentimentRejectsBlankInput() {
        AnalyzeSentimentUseCase useCase = new AnalyzeSentimentUseCase(FAKE_SENTIMENT);
        assertNull(useCase.execute("   "));
        SentimentResult negative = useCase.execute("Boring plot");
        assertNotNull(negative);
        assertFalse(negative.isPositive());
    }
}
