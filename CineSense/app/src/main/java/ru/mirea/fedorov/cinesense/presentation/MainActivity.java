package ru.mirea.fedorov.cinesense.presentation;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import ru.mirea.fedorov.cinesense.CineSenseApp;
import ru.mirea.fedorov.cinesense.R;
import ru.mirea.fedorov.cinesense.domain.models.SentimentResult;
import ru.mirea.fedorov.cinesense.domain.models.Show;
import ru.mirea.fedorov.cinesense.domain.models.User;
import ru.mirea.fedorov.cinesense.domain.models.WatchStatus;
import ru.mirea.fedorov.cinesense.domain.models.WatchlistEntry;
import ru.mirea.fedorov.cinesense.domain.usecases.AnalyzeSentimentUseCase;
import ru.mirea.fedorov.cinesense.domain.usecases.GetCurrentUserUseCase;
import ru.mirea.fedorov.cinesense.domain.usecases.GetShowCatalogUseCase;
import ru.mirea.fedorov.cinesense.domain.usecases.GetWatchlistUseCase;
import ru.mirea.fedorov.cinesense.domain.usecases.LogoutUserUseCase;
import ru.mirea.fedorov.cinesense.domain.usecases.ToggleWatchlistUseCase;

public class MainActivity extends BaseActivity {
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private CineSenseApp app;

    private TextView textViewSession;
    private TextView textViewCatalogOutput;
    private TextView textViewSentimentOutput;
    private EditText editTextReview;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        setupChrome(false);

        app = (CineSenseApp) getApplication();

        textViewSession = findViewById(R.id.textViewSession);
        textViewCatalogOutput = findViewById(R.id.textViewCatalogOutput);
        textViewSentimentOutput = findViewById(R.id.textViewSentimentOutput);
        editTextReview = findViewById(R.id.editTextReview);

        findViewById(R.id.buttonLoginTest).setOnClickListener(v ->
                startActivity(new Intent(this, LoginActivity.class))
        );

        findViewById(R.id.buttonLogout).setOnClickListener(v -> {
            new LogoutUserUseCase(app.getUserRepository()).execute();
            refreshSession();
        });

        findViewById(R.id.buttonLoadCatalog).setOnClickListener(v -> loadCatalog());

        findViewById(R.id.buttonAddWatchlist).setOnClickListener(v -> executor.execute(() -> {
            List<Show> shows = new GetShowCatalogUseCase(app.getShowRepository()).execute();
            if (shows.isEmpty()) {
                return;
            }
            Show first = shows.get(0);
            boolean saved = new ToggleWatchlistUseCase(
                    app.getWatchlistRepository(),
                    app.getUserRepository()
            ).saveStatus(first, WatchStatus.WANT_TO_WATCH);
            runOnUiThread(() -> {
                if (!saved) {
                    Toast.makeText(this, R.string.guest_watchlist_denied, Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Сохранено в Room: " + first.getTitle(), Toast.LENGTH_SHORT).show();
                    refreshSession();
                }
            });
        }));

        findViewById(R.id.buttonAnalyze).setOnClickListener(v -> {
            String text = editTextReview.getText().toString();
            executor.execute(() -> {
                SentimentResult result = new AnalyzeSentimentUseCase(app.getSentimentRepository())
                        .execute(text);
                runOnUiThread(() -> {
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
            });
        });

        loadCatalog();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshSession();
    }

    private void refreshSession() {
        executor.execute(() -> {
            User user = new GetCurrentUserUseCase(app.getUserRepository()).execute();
            int watchlistSize = user == null
                    ? 0
                    : new GetWatchlistUseCase(app.getWatchlistRepository(), app.getUserRepository())
                    .execute()
                    .size();
            runOnUiThread(() -> {
                if (user == null) {
                    textViewSession.setText(R.string.session_guest);
                } else {
                    textViewSession.setText(
                            getString(R.string.session_user, user.getLogin())
                                    + " | В Room: " + watchlistSize
                    );
                }
            });
        });
    }

    private void loadCatalog() {
        executor.execute(() -> {
            List<Show> shows = new GetShowCatalogUseCase(app.getShowRepository()).execute();
            StringBuilder builder = new StringBuilder("Каталог из MockNetworkApi (3 модуля):\n");
            for (Show show : shows) {
                builder.append("• ")
                        .append(show.getTitle())
                        .append(" (")
                        .append(show.getPremieredYear())
                        .append(") — ★ ")
                        .append(show.getRating())
                        .append('\n');
            }
            String text = builder.toString().trim();
            runOnUiThread(() -> textViewCatalogOutput.setText(text));
        });
    }

    @Override
    protected void onDestroy() {
        executor.shutdownNow();
        super.onDestroy();
    }
}
