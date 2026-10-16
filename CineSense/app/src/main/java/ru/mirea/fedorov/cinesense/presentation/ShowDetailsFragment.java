package ru.mirea.fedorov.cinesense.presentation;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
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

public class ShowDetailsFragment extends Fragment {
    public static final String ARG_SHOW_ID = "show_id";

    private ShowDetailsViewModel viewModel;
    private CatalogViewModel catalogViewModel;
    private AuthViewModel authViewModel;
    private ImageView imageViewPoster;
    private TextView textViewTitle;
    private TextView textViewRating;
    private TextView textViewMeta;
    private TextView textViewGenres;
    private TextView textViewSummary;
    private TextView textViewReviews;
    private MaterialButton buttonRemove;
    private TextInputEditText editTextReview;

    public static ShowDetailsFragment newInstance(int showId) {
        Bundle args = new Bundle();
        args.putInt(ARG_SHOW_ID, showId);
        ShowDetailsFragment fragment = new ShowDetailsFragment();
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        return inflater.inflate(R.layout.fragment_show_details, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        CineSenseViewModelFactory factory =
                new CineSenseViewModelFactory(requireActivity().getApplication());
        viewModel = new ViewModelProvider(this, factory).get(ShowDetailsViewModel.class);
        catalogViewModel = new ViewModelProvider(requireActivity(), factory).get(CatalogViewModel.class);
        authViewModel = new ViewModelProvider(requireActivity(), factory).get(AuthViewModel.class);

        imageViewPoster = view.findViewById(R.id.imageViewPosterDetail);
        textViewTitle = view.findViewById(R.id.textViewTitleDetail);
        textViewRating = view.findViewById(R.id.textViewRatingDetail);
        textViewMeta = view.findViewById(R.id.textViewMetaDetail);
        textViewGenres = view.findViewById(R.id.textViewGenresDetail);
        textViewSummary = view.findViewById(R.id.textViewSummaryDetail);
        textViewReviews = view.findViewById(R.id.textViewReviewsList);
        buttonRemove = view.findViewById(R.id.buttonRemoveWatchlist);
        editTextReview = view.findViewById(R.id.editTextUserReview);

        viewModel.getShow().observe(getViewLifecycleOwner(), this::bindShow);
        viewModel.getWatchStatus().observe(getViewLifecycleOwner(), status ->
                buttonRemove.setVisibility(status == null ? View.GONE : View.VISIBLE)
        );
        viewModel.getReviews().observe(getViewLifecycleOwner(), this::renderReviews);
        viewModel.getMessage().observe(getViewLifecycleOwner(), msg -> {
            if (msg == null) {
                return;
            }
            viewModel.clearMessage();
            if ("login_required".equals(msg)) {
                Toast.makeText(requireContext(), R.string.guest_watchlist_denied, Toast.LENGTH_SHORT).show();
            } else if ("empty_review".equals(msg)) {
                Toast.makeText(requireContext(), R.string.empty_review_warning, Toast.LENGTH_SHORT).show();
            } else if ("status_updated".equals(msg)) {
                Toast.makeText(requireContext(), "Статус в коллекции обновлён", Toast.LENGTH_SHORT).show();
                catalogViewModel.refreshWatchlist();
                authViewModel.refreshSession();
            } else if ("removed".equals(msg)) {
                Toast.makeText(requireContext(), "Удалено из коллекции", Toast.LENGTH_SHORT).show();
                catalogViewModel.refreshWatchlist();
                authViewModel.refreshSession();
            } else if (msg.startsWith("review_saved:")) {
                editTextReview.setText("");
                Toast.makeText(
                        requireContext(),
                        "Рецензия сохранена (" + msg.substring(13) + ")",
                        Toast.LENGTH_SHORT
                ).show();
                authViewModel.refreshSession();
            }
        });

        view.findViewById(R.id.buttonWantToWatch).setOnClickListener(v ->
                viewModel.setStatus(WatchStatus.WANT_TO_WATCH)
        );
        view.findViewById(R.id.buttonWatched).setOnClickListener(v ->
                viewModel.setStatus(WatchStatus.WATCHED)
        );
        buttonRemove.setOnClickListener(v -> viewModel.removeFromWatchlist());
        view.findViewById(R.id.buttonSaveReview).setOnClickListener(v ->
                viewModel.addReview(editTextReview.getText() == null ? "" : editTextReview.getText().toString())
        );

        int showId = requireArguments().getInt(ARG_SHOW_ID, -1);
        viewModel.load(showId);
    }

    private void bindShow(Show show) {
        if (show == null) {
            return;
        }
        AppCompatActivity activity = (AppCompatActivity) requireActivity();
        if (activity.getSupportActionBar() != null) {
            activity.getSupportActionBar().setTitle(show.getTitle());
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
