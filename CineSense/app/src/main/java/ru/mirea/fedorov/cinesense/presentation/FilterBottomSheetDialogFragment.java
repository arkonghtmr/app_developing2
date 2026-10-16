package ru.mirea.fedorov.cinesense.presentation;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import ru.mirea.fedorov.cinesense.R;

public class FilterBottomSheetDialogFragment extends BottomSheetDialogFragment {
    public static final String REQUEST_KEY = "catalog_filter_request";
    public static final String KEY_GENRE = "key_genre";
    public static final String KEY_MIN_RATING = "key_min_rating";

    private static final String ARG_GENRE = "arg_genre";
    private static final String ARG_MIN_RATING = "arg_min_rating";

    public static FilterBottomSheetDialogFragment newInstance(String genre, double minRating) {
        Bundle args = new Bundle();
        args.putString(ARG_GENRE, genre == null ? "" : genre);
        args.putDouble(ARG_MIN_RATING, minRating);
        FilterBottomSheetDialogFragment fragment = new FilterBottomSheetDialogFragment();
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
        return inflater.inflate(R.layout.fragment_filter_bottom_sheet, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ChipGroup chipGroupGenre = view.findViewById(R.id.chipGroupGenre);
        ChipGroup chipGroupRating = view.findViewById(R.id.chipGroupRating);

        Bundle args = getArguments();
        String currentGenre = args == null ? "" : args.getString(ARG_GENRE, "");
        double currentRating = args == null ? 0.0 : args.getDouble(ARG_MIN_RATING, 0.0);

        preselectGenre(chipGroupGenre, currentGenre);
        preselectRating(chipGroupRating, currentRating);

        view.findViewById(R.id.buttonApplyFilters).setOnClickListener(v -> {
            String chosenGenre = readGenre(chipGroupGenre);
            double chosenRating = readRating(chipGroupRating);
            sendResult(chosenGenre, chosenRating);
            dismiss();
        });

        view.findViewById(R.id.buttonResetFilters).setOnClickListener(v -> {
            sendResult("", 0.0);
            dismiss();
        });
    }

    private void sendResult(String genre, double minRating) {
        Bundle result = new Bundle();
        result.putString(KEY_GENRE, genre);
        result.putDouble(KEY_MIN_RATING, minRating);
        getParentFragmentManager().setFragmentResult(REQUEST_KEY, result);
    }

    private void preselectGenre(ChipGroup group, String genre) {
        if (genre == null || genre.isEmpty()) {
            group.check(R.id.chipGenreAll);
            return;
        }
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child instanceof Chip) {
                CharSequence text = ((Chip) child).getText();
                if (text != null && text.toString().equalsIgnoreCase(genre)) {
                    group.check(child.getId());
                    return;
                }
            }
        }
        group.check(R.id.chipGenreAll);
    }

    private void preselectRating(ChipGroup group, double minRating) {
        if (minRating >= 8.5) {
            group.check(R.id.chipRating85);
        } else if (minRating >= 8.0) {
            group.check(R.id.chipRating80);
        } else if (minRating >= 7.5) {
            group.check(R.id.chipRating75);
        } else {
            group.check(R.id.chipRatingAny);
        }
    }

    private String readGenre(ChipGroup group) {
        int checkedId = group.getCheckedChipId();
        if (checkedId == R.id.chipGenreAll || checkedId == View.NO_ID) {
            return "";
        }
        Chip chip = group.findViewById(checkedId);
        return chip != null && chip.getText() != null ? chip.getText().toString() : "";
    }

    private double readRating(ChipGroup group) {
        int checkedId = group.getCheckedChipId();
        if (checkedId == R.id.chipRating85) {
            return 8.5;
        }
        if (checkedId == R.id.chipRating80) {
            return 8.0;
        }
        if (checkedId == R.id.chipRating75) {
            return 7.5;
        }
        return 0.0;
    }
}
