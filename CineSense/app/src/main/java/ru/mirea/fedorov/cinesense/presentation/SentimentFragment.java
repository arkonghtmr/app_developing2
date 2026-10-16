package ru.mirea.fedorov.cinesense.presentation;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import ru.mirea.fedorov.cinesense.R;
import ru.mirea.fedorov.cinesense.domain.models.SentimentResult;
import ru.mirea.fedorov.cinesense.domain.models.Show;

public class SentimentFragment extends Fragment {
    private static final String SAMPLE_POSITIVE =
            "Amazing cinematography and compelling characters. Loved every episode, absolute masterpiece!";
    private static final String SAMPLE_NEGATIVE =
            "Boring plot and terrible pacing. Disappointing ending and a complete waste of time.";
    private static final String SAMPLE_MIXED =
            "Good visuals and great cast, though the middle episodes felt a bit slow.";

    private SentimentViewModel sentimentViewModel;
    private CatalogViewModel catalogViewModel;
    private AuthViewModel authViewModel;

    private TextInputEditText editTextInput;
    private ProgressBar progressBar;
    private View cardResult;
    private TextView textViewLabel;
    private LinearProgressIndicator progressConfidence;
    private TextView textViewDetails;
    private View layoutSaveAnalyzed;
    private Spinner spinnerShows;
    private final List<Show> availableShows = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        return inflater.inflate(R.layout.fragment_sentiment, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        CineSenseViewModelFactory factory =
                new CineSenseViewModelFactory(requireActivity().getApplication());
        sentimentViewModel = new ViewModelProvider(requireActivity(), factory).get(SentimentViewModel.class);
        catalogViewModel = new ViewModelProvider(requireActivity(), factory).get(CatalogViewModel.class);
        authViewModel = new ViewModelProvider(requireActivity(), factory).get(AuthViewModel.class);

        editTextInput = view.findViewById(R.id.editTextSentimentInput);
        progressBar = view.findViewById(R.id.progressBarSentiment);
        cardResult = view.findViewById(R.id.cardSentimentResult);
        textViewLabel = view.findViewById(R.id.textViewSentimentLabel);
        progressConfidence = view.findViewById(R.id.progressConfidence);
        textViewDetails = view.findViewById(R.id.textViewSentimentDetails);
        layoutSaveAnalyzed = view.findViewById(R.id.layoutSaveAnalyzed);
        spinnerShows = view.findViewById(R.id.spinnerShows);

        view.findViewById(R.id.buttonSamplePositive).setOnClickListener(v ->
                editTextInput.setText(SAMPLE_POSITIVE)
        );
        view.findViewById(R.id.buttonSampleNegative).setOnClickListener(v ->
                editTextInput.setText(SAMPLE_NEGATIVE)
        );
        view.findViewById(R.id.buttonSampleMixed).setOnClickListener(v ->
                editTextInput.setText(SAMPLE_MIXED)
        );
        view.findViewById(R.id.buttonRunSentiment).setOnClickListener(v ->
                sentimentViewModel.analyze(
                        editTextInput.getText() == null ? "" : editTextInput.getText().toString()
                )
        );
        view.findViewById(R.id.buttonSaveAnalyzedReview).setOnClickListener(v -> {
            int pos = spinnerShows.getSelectedItemPosition();
            if (pos < 0 || pos >= availableShows.size()) {
                return;
            }
            Show selected = availableShows.get(pos);
            sentimentViewModel.saveAnalyzedReview(selected.getId(), selected.getTitle());
        });

        catalogViewModel.getCatalogItems().observe(getViewLifecycleOwner(), items -> {
            availableShows.clear();
            List<String> titles = new ArrayList<>();
            if (items != null) {
                for (ShowItemState state : items) {
                    availableShows.add(state.getShow());
                    titles.add(state.getShow().getTitle());
                }
            }
            ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                    requireContext(),
                    android.R.layout.simple_spinner_dropdown_item,
                    titles
            );
            spinnerShows.setAdapter(spinnerAdapter);
        });

        sentimentViewModel.getLoading().observe(getViewLifecycleOwner(), loading ->
                progressBar.setVisibility(Boolean.TRUE.equals(loading) ? View.VISIBLE : View.GONE)
        );

        sentimentViewModel.getResult().observe(getViewLifecycleOwner(), this::renderResult);

        sentimentViewModel.getMessage().observe(getViewLifecycleOwner(), msg -> {
            if (msg == null) {
                return;
            }
            sentimentViewModel.clearMessage();
            if ("empty_text".equals(msg)) {
                Toast.makeText(requireContext(), R.string.empty_review_warning, Toast.LENGTH_SHORT).show();
            } else if ("login_required".equals(msg)) {
                Toast.makeText(requireContext(), R.string.guest_watchlist_denied, Toast.LENGTH_SHORT).show();
            } else if (msg.startsWith("saved:")) {
                Toast.makeText(
                        requireContext(),
                        "Рецензия сохранена к «" + msg.substring(6) + "»",
                        Toast.LENGTH_SHORT
                ).show();
                authViewModel.refreshSession();
            }
        });
    }

    private void renderResult(SentimentResult result) {
        if (result == null) {
            cardResult.setVisibility(View.GONE);
            layoutSaveAnalyzed.setVisibility(View.GONE);
            return;
        }
        cardResult.setVisibility(View.VISIBLE);
        layoutSaveAnalyzed.setVisibility(availableShows.isEmpty() ? View.GONE : View.VISIBLE);

        int percent = Math.round(result.getConfidence() * 100f);
        int colorRes = result.isPositive() ? R.color.positive : R.color.negative;
        int color = ContextCompat.getColor(requireContext(), colorRes);

        textViewLabel.setText(String.format(
                Locale.US,
                "%s · %d%%",
                result.isPositive() ? "Positive (Позитивный)" : "Negative (Негативный)",
                percent
        ));
        textViewLabel.setTextColor(color);
        progressConfidence.setIndicatorColor(color);
        progressConfidence.setProgress(percent);
        textViewDetails.setText(result.getSummary());
    }
}
