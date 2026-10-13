package ru.mirea.fedorov.cinesense.presentation;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.squareup.picasso.Picasso;

import java.util.List;
import java.util.Locale;

import ru.mirea.fedorov.cinesense.R;
import ru.mirea.fedorov.cinesense.domain.models.Review;
import ru.mirea.fedorov.cinesense.domain.models.Show;
import ru.mirea.fedorov.cinesense.domain.models.WatchStatus;

public class ShowDetailsActivity extends BaseActivity {
    public static final String EXTRA_SHOW_ID = "extra_show_id";

    private ShowDetailsViewModel viewModel;
    private ImageView imageViewPoster;
    private TextView textViewTitle;
    private TextView textViewRating;
    private TextView textViewMeta;
    private TextView textViewGenres;
    private TextView textViewSummary;
    private TextView textViewReviews;
    private MaterialButton buttonRemove;
    private TextInputEditText editTextReview;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_show_details);
        setupChrome(true);

        int showId = getIntent().getIntExtra(EXTRA_SHOW_ID, -1);
        viewModel = new ViewModelProvider(
                this,
                new CineSenseViewModelFactory(getApplication())
        ).get(ShowDetailsViewModel.class);

        imageViewPoster = findViewById(R.id.imageViewPosterDetail);
        textViewTitle = findViewById(R.id.textViewTitleDetail);
        textViewRating = findViewById(R.id.textViewRatingDetail);
        textViewMeta = findViewById(R.id.textViewMetaDetail);
        textViewGenres = findViewById(R.id.textViewGenresDetail);
        textViewSummary = findViewById(R.id.textViewSummaryDetail);
        textViewReviews = findViewById(R.id.textViewReviewsList);
        buttonRemove = findViewById(R.id.buttonRemoveWatchlist);
        editTextReview = findViewById(R.id.editTextUserReview);

        viewModel.getShow().observe(this, this::bindShow);
        viewModel.getWatchStatus().observe(this, status ->
                buttonRemove.setVisibility(status == null ? View.GONE : View.VISIBLE)
        );
        viewModel.getReviews().observe(this, this::renderReviews);
        viewModel.getMessage().observe(this, msg -> {
            if (msg == null) {
                return;
            }
            viewModel.clearMessage();
            if ("login_required".equals(msg)) {
                Toast.makeText(this, R.string.guest_watchlist_denied, Toast.LENGTH_SHORT).show();
            } else if ("empty_review".equals(msg)) {
                Toast.makeText(this, R.string.empty_review_warning, Toast.LENGTH_SHORT).show();
            } else if ("status_updated".equals(msg)) {
                Toast.makeText(this, "Статус в коллекции обновлён", Toast.LENGTH_SHORT).show();
            } else if ("removed".equals(msg)) {
                Toast.makeText(this, "Удалено из коллекции", Toast.LENGTH_SHORT).show();
            } else if (msg.startsWith("review_saved:")) {
                editTextReview.setText("");
                Toast.makeText(this, "Рецензия сохранена (" + msg.substring(13) + ")", Toast.LENGTH_SHORT).show();
            }
        });

        findViewById(R.id.buttonWantToWatch).setOnClickListener(v ->
                viewModel.setStatus(WatchStatus.WANT_TO_WATCH)
        );
        findViewById(R.id.buttonWatched).setOnClickListener(v ->
                viewModel.setStatus(WatchStatus.WATCHED)
        );
        buttonRemove.setOnClickListener(v -> viewModel.removeFromWatchlist());
        findViewById(R.id.buttonSaveReview).setOnClickListener(v ->
                viewModel.addReview(editTextReview.getText() == null ? "" : editTextReview.getText().toString())
        );

        viewModel.load(showId);
    }

    private void bindShow(Show show) {
        if (show == null) {
            finish();
            return;
        }
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(show.getTitle());
        }
        if (show.getImageUrl() != null && !show.getImageUrl().isEmpty()) {
            Picasso.get()
                    .load(show.getImageUrl())
                    .fit()
                    .centerCrop()
                    .placeholder(R.drawable.ic_show_placeholder)
                    .error(R.drawable.ic_show_error)
                    .into(imageViewPoster);
        } else {
            imageViewPoster.setImageResource(R.drawable.ic_show_placeholder);
        }
        textViewTitle.setText(show.getTitle());
        textViewRating.setText(String.format(Locale.US, "★ %.1f", show.getRating()));

        StringBuilder meta = new StringBuilder();
        if (!show.getPremieredYear().isEmpty()) {
            meta.append(show.getPremieredYear());
        }
        if (!show.getNetworkName().isEmpty()) {
            if (meta.length() > 0) meta.append(" · ");
            meta.append(show.getNetworkName());
        }
        if (!show.getStatus().isEmpty()) {
            if (meta.length() > 0) meta.append(" · ");
            meta.append(show.getStatus());
        }
        textViewMeta.setText(meta.toString());
        textViewGenres.setText(TextUtils.join(" · ", show.getGenres()));
        textViewSummary.setText(show.getSummary());
    }

    private void renderReviews(List<Review> reviews) {
        if (reviews == null || reviews.isEmpty()) {
            textViewReviews.setText(R.string.no_reviews_yet);
            return;
        }
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < reviews.size(); i++) {
            Review review = reviews.get(i);
            if (i > 0) {
                builder.append("\n\n");
            }
            builder.append(String.format(
                    Locale.US,
                    "[%s %.0f%%] %s",
                    review.getSentimentLabel(),
                    review.getConfidence() * 100f,
                    review.getText()
            ));
        }
        textViewReviews.setText(builder.toString());
    }
}
