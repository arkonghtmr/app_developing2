package ru.mirea.fedorov.cinesense.presentation;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.lifecycle.ViewModelProvider;

import java.util.List;
import java.util.Locale;

import ru.mirea.fedorov.cinesense.R;
import ru.mirea.fedorov.cinesense.domain.models.Show;
import ru.mirea.fedorov.cinesense.domain.models.User;

public class MainActivity extends BaseActivity {
    private CatalogViewModel catalogViewModel;
    private AuthViewModel authViewModel;
    private SentimentViewModel sentimentViewModel;

    private TextView textViewSession;
    private TextView textViewCatalogOutput;
    private TextView textViewSentimentOutput;
    private EditText editTextReview;
    private List<ShowItemState> currentCatalog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        setupChrome(false);

        CineSenseViewModelFactory factory = new CineSenseViewModelFactory(getApplication());
        catalogViewModel = new ViewModelProvider(this, factory).get(CatalogViewModel.class);
        authViewModel = new ViewModelProvider(this, factory).get(AuthViewModel.class);
        sentimentViewModel = new ViewModelProvider(this, factory).get(SentimentViewModel.class);

        textViewSession = findViewById(R.id.textViewSession);
        textViewCatalogOutput = findViewById(R.id.textViewCatalogOutput);
        textViewSentimentOutput = findViewById(R.id.textViewSentimentOutput);
        editTextReview = findViewById(R.id.editTextReview);

        authViewModel.getCurrentUser().observe(this, user -> renderSession());
        authViewModel.getWatchlistCount().observe(this, count -> renderSession());

        catalogViewModel.getCatalogItems().observe(this, items -> {
            currentCatalog = items;
            renderCatalog(items);
        });

        catalogViewModel.getActionMessage().observe(this, msg -> {
            if (msg == null) {
                return;
            }
            catalogViewModel.clearActionMessage();
            if ("login_required".equals(msg)) {
                Toast.makeText(this, R.string.guest_watchlist_denied, Toast.LENGTH_SHORT).show();
            } else if (msg.startsWith("saved:")) {
                Toast.makeText(this, "Сохранено в Room: " + msg.substring(6), Toast.LENGTH_SHORT).show();
                authViewModel.refreshSession();
            }
        });

        sentimentViewModel.getResult().observe(this, result -> {
            if (result == null) {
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

        sentimentViewModel.getMessage().observe(this, msg -> {
            if ("empty_text".equals(msg)) {
                sentimentViewModel.clearMessage();
                textViewSentimentOutput.setText("Введите текст отзыва для анализа.");
            }
        });

        findViewById(R.id.buttonLoginTest).setOnClickListener(v ->
                startActivity(new Intent(this, LoginActivity.class))
        );

        findViewById(R.id.buttonLogout).setOnClickListener(v -> {
            authViewModel.logout();
            catalogViewModel.refreshWatchlist();
        });

        findViewById(R.id.buttonLoadCatalog).setOnClickListener(v -> catalogViewModel.loadCatalog());

        findViewById(R.id.buttonAddWatchlist).setOnClickListener(v -> {
            if (currentCatalog == null || currentCatalog.isEmpty()) {
                return;
            }
            catalogViewModel.quickAddToWatchlist(currentCatalog.get(0).getShow());
        });

        findViewById(R.id.buttonAnalyze).setOnClickListener(v ->
                sentimentViewModel.analyze(editTextReview.getText().toString())
        );
    }

    @Override
    protected void onResume() {
        super.onResume();
        authViewModel.refreshSession();
        catalogViewModel.refreshWatchlist();
    }

    private void renderSession() {
        User user = authViewModel.getCurrentUser().getValue();
        Integer count = authViewModel.getWatchlistCount().getValue();
        int safeCount = count == null ? 0 : count;
        if (user == null) {
            textViewSession.setText(R.string.session_guest);
        } else {
            textViewSession.setText(
                    getString(R.string.session_user, user.getLogin())
                            + " | В Room: " + safeCount
            );
        }
    }

    private void renderCatalog(List<ShowItemState> items) {
        if (items == null || items.isEmpty()) {
            textViewCatalogOutput.setText("Каталог пуст.");
            return;
        }
        StringBuilder builder = new StringBuilder("Каталог (MVVM + MediatorLiveData сеть + Room):\n");
        for (ShowItemState item : items) {
            Show show = item.getShow();
            builder.append(item.isInWatchlist() ? "★ " : "• ")
                    .append(show.getTitle())
                    .append(" (")
                    .append(show.getPremieredYear())
                    .append(") — ")
                    .append(show.getRating());
            if (item.isInWatchlist()) {
                builder.append(" [В коллекции]");
            }
            builder.append('\n');
        }
        textViewCatalogOutput.setText(builder.toString().trim());
    }
}
