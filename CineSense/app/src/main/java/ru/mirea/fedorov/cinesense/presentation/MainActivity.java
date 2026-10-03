package ru.mirea.fedorov.cinesense.presentation;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;
import java.util.Locale;

import ru.mirea.fedorov.cinesense.R;
import ru.mirea.fedorov.cinesense.data.repository.ReviewRepositoryImpl;
import ru.mirea.fedorov.cinesense.data.repository.SentimentRepositoryImpl;
import ru.mirea.fedorov.cinesense.data.repository.ShowRepositoryImpl;
import ru.mirea.fedorov.cinesense.data.repository.UserRepositoryImpl;
import ru.mirea.fedorov.cinesense.data.repository.WatchlistRepositoryImpl;
import ru.mirea.fedorov.cinesense.data.storage.ClientStorage;
import ru.mirea.fedorov.cinesense.domain.models.AuthOutcome;
import ru.mirea.fedorov.cinesense.domain.models.SentimentResult;
import ru.mirea.fedorov.cinesense.domain.models.Show;
import ru.mirea.fedorov.cinesense.domain.models.User;
import ru.mirea.fedorov.cinesense.domain.models.WatchStatus;
import ru.mirea.fedorov.cinesense.domain.models.WatchlistEntry;
import ru.mirea.fedorov.cinesense.domain.repository.ReviewRepository;
import ru.mirea.fedorov.cinesense.domain.repository.SentimentRepository;
import ru.mirea.fedorov.cinesense.domain.repository.ShowRepository;
import ru.mirea.fedorov.cinesense.domain.repository.UserRepository;
import ru.mirea.fedorov.cinesense.domain.repository.WatchlistRepository;
import ru.mirea.fedorov.cinesense.domain.usecases.AnalyzeSentimentUseCase;
import ru.mirea.fedorov.cinesense.domain.usecases.GetCurrentUserUseCase;
import ru.mirea.fedorov.cinesense.domain.usecases.GetShowCatalogUseCase;
import ru.mirea.fedorov.cinesense.domain.usecases.GetWatchlistUseCase;
import ru.mirea.fedorov.cinesense.domain.usecases.LoginUserUseCase;
import ru.mirea.fedorov.cinesense.domain.usecases.LogoutUserUseCase;
import ru.mirea.fedorov.cinesense.domain.usecases.ToggleWatchlistUseCase;

public class MainActivity extends BaseActivity {
    private ShowRepository showRepository;
    private UserRepository userRepository;
    private WatchlistRepository watchlistRepository;
    private ReviewRepository reviewRepository;
    private SentimentRepository sentimentRepository;

    private TextView textViewSession;
    private TextView textViewCatalogOutput;
    private TextView textViewSentimentOutput;
    private EditText editTextReview;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        setupChrome(false);

        ClientStorage clientStorage = new ClientStorage(this);
        showRepository = new ShowRepositoryImpl();
        userRepository = new UserRepositoryImpl(clientStorage);
        watchlistRepository = new WatchlistRepositoryImpl();
        reviewRepository = new ReviewRepositoryImpl();
        sentimentRepository = new SentimentRepositoryImpl();

        textViewSession = findViewById(R.id.textViewSession);
        textViewCatalogOutput = findViewById(R.id.textViewCatalogOutput);
        textViewSentimentOutput = findViewById(R.id.textViewSentimentOutput);
        editTextReview = findViewById(R.id.editTextReview);

        findViewById(R.id.buttonLoginTest).setOnClickListener(v -> {
            AuthOutcome outcome = new LoginUserUseCase(userRepository).execute("student", "123456");
            if (outcome.isSuccess()) {
                Toast.makeText(this, "Вход выполнен: " + outcome.getUser().getLogin(), Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, outcome.getErrorMessage(), Toast.LENGTH_SHORT).show();
            }
            renderSession();
        });

        findViewById(R.id.buttonLogout).setOnClickListener(v -> {
            new LogoutUserUseCase(userRepository).execute();
            renderSession();
        });

        findViewById(R.id.buttonLoadCatalog).setOnClickListener(v -> renderCatalog());

        findViewById(R.id.buttonAddWatchlist).setOnClickListener(v -> {
            List<Show> shows = new GetShowCatalogUseCase(showRepository).execute();
            if (shows.isEmpty()) {
                return;
            }
            boolean saved = new ToggleWatchlistUseCase(watchlistRepository, userRepository)
                    .saveStatus(shows.get(0), WatchStatus.WANT_TO_WATCH);
            if (!saved) {
                Toast.makeText(this, R.string.guest_watchlist_denied, Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Добавлено в коллекцию: " + shows.get(0).getTitle(), Toast.LENGTH_SHORT).show();
                renderSession();
            }
        });

        findViewById(R.id.buttonAnalyze).setOnClickListener(v -> {
            String text = editTextReview.getText().toString();
            SentimentResult result = new AnalyzeSentimentUseCase(sentimentRepository).execute(text);
            if (result == null) {
                textViewSentimentOutput.setText("Введите текст отзыва для анализа.");
                return;
            }
            textViewSentimentOutput.setText(String.format(
                    Locale.US,
                    "Тональность: %s (%.0f%%)\n%s",
                    result.getLabel(),
                    result.getConfidence() * 100f,
                    result.getSummary()
            ));
        });

        renderSession();
        renderCatalog();
    }

    private void renderSession() {
        User user = new GetCurrentUserUseCase(userRepository).execute();
        if (user == null) {
            textViewSession.setText(R.string.session_guest);
        } else {
            List<WatchlistEntry> watchlist = new GetWatchlistUseCase(watchlistRepository, userRepository).execute();
            textViewSession.setText(
                    getString(R.string.session_user, user.getLogin())
                            + " | В коллекции: " + watchlist.size()
            );
        }
    }

    private void renderCatalog() {
        List<Show> shows = new GetShowCatalogUseCase(showRepository).execute();
        StringBuilder builder = new StringBuilder("Тестовый каталог (Clean Architecture):\n");
        for (Show show : shows) {
            builder.append("• ")
                    .append(show.getTitle())
                    .append(" (")
                    .append(show.getPremieredYear())
                    .append(") — ★ ")
                    .append(show.getRating())
                    .append('\n');
        }
        textViewCatalogOutput.setText(builder.toString().trim());
    }
}
