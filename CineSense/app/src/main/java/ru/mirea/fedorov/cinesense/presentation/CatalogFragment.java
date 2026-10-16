package ru.mirea.fedorov.cinesense.presentation;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import java.util.Locale;

import ru.mirea.fedorov.cinesense.R;

public class CatalogFragment extends Fragment {
    private CatalogViewModel viewModel;
    private RecyclerView recyclerView;
    private ShowAdapter adapter;
    private TextView textViewEmpty;
    private TextView textViewOfflineBanner;
    private TextView textViewActiveFilter;
    private ProgressBar progressBar;
    private EditText editTextSearch;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        return inflater.inflate(R.layout.fragment_catalog, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(
                requireActivity(),
                new CineSenseViewModelFactory(requireActivity().getApplication())
        ).get(CatalogViewModel.class);

        recyclerView = view.findViewById(R.id.recyclerViewShows);
        textViewEmpty = view.findViewById(R.id.textViewEmptyCatalog);
        textViewOfflineBanner = view.findViewById(R.id.textViewOfflineBanner);
        textViewActiveFilter = view.findViewById(R.id.textViewActiveFilter);
        progressBar = view.findViewById(R.id.progressBarCatalog);
        editTextSearch = view.findViewById(R.id.editTextSearch);

        adapter = new ShowAdapter(show -> {
            if (requireActivity() instanceof ShowNavigator) {
                ((ShowNavigator) requireActivity()).openShowDetails(show.getId());
            }
        });
        recyclerView.setAdapter(adapter);
        applyLayoutManager(0);

        getChildFragmentManager().setFragmentResultListener(
                FilterBottomSheetDialogFragment.REQUEST_KEY,
                getViewLifecycleOwner(),
                (requestKey, bundle) -> {
                    String genre = bundle.getString(FilterBottomSheetDialogFragment.KEY_GENRE, "");
                    double minRating = bundle.getDouble(FilterBottomSheetDialogFragment.KEY_MIN_RATING, 0.0);
                    viewModel.applyFilters(genre, minRating);
                }
        );

        viewModel.getCatalogItems().observe(getViewLifecycleOwner(), items -> {
            adapter.setItems(items);
            boolean empty = items == null || items.isEmpty();
            boolean loading = Boolean.TRUE.equals(viewModel.getLoading().getValue());
            textViewEmpty.setVisibility(empty && !loading ? View.VISIBLE : View.GONE);
        });

        viewModel.getLoading().observe(getViewLifecycleOwner(), loading ->
                progressBar.setVisibility(Boolean.TRUE.equals(loading) ? View.VISIBLE : View.GONE)
        );

        viewModel.getOfflineMode().observe(getViewLifecycleOwner(), offline ->
                textViewOfflineBanner.setVisibility(Boolean.TRUE.equals(offline) ? View.VISIBLE : View.GONE)
        );

        viewModel.getLayoutMode().observe(getViewLifecycleOwner(), this::applyLayoutManager);
        viewModel.getSelectedGenre().observe(getViewLifecycleOwner(), g -> renderFilterBadge());
        viewModel.getMinRating().observe(getViewLifecycleOwner(), r -> renderFilterBadge());

        view.findViewById(R.id.buttonSearch).setOnClickListener(v ->
                viewModel.search(editTextSearch.getText().toString())
        );

        editTextSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                viewModel.search(editTextSearch.getText().toString());
                return true;
            }
            return false;
        });

        view.findViewById(R.id.buttonFilter).setOnClickListener(v -> {
            String genre = viewModel.getSelectedGenre().getValue();
            Double minRating = viewModel.getMinRating().getValue();
            FilterBottomSheetDialogFragment sheet = FilterBottomSheetDialogFragment.newInstance(
                    genre == null ? "" : genre,
                    minRating == null ? 0.0 : minRating
            );
            sheet.show(getChildFragmentManager(), "FilterBottomSheet");
        });

        textViewOfflineBanner.setOnClickListener(v -> viewModel.loadCatalog());
    }

    @Override
    public void onResume() {
        super.onResume();
        if (viewModel != null) {
            viewModel.refreshWatchlist();
        }
    }

    private void applyLayoutManager(Integer mode) {
        int value = mode == null ? 0 : mode;
        RecyclerView.LayoutManager manager;
        if (value == 1) {
            manager = new GridLayoutManager(requireContext(), 2);
        } else if (value == 2) {
            manager = new StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL);
        } else {
            manager = new LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false);
        }
        recyclerView.setLayoutManager(manager);
        adapter.setGridMode(value != 0);
        while (recyclerView.getItemDecorationCount() > 0) {
            recyclerView.removeItemDecorationAt(0);
        }
        if (value == 0) {
            recyclerView.addItemDecoration(
                    new DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL)
            );
        }
    }

    private void renderFilterBadge() {
        String genre = viewModel.getSelectedGenre().getValue();
        Double minRating = viewModel.getMinRating().getValue();
        boolean hasGenre = genre != null && !genre.isEmpty();
        boolean hasRating = minRating != null && minRating > 0.0;
        if (!hasGenre && !hasRating) {
            textViewActiveFilter.setVisibility(View.GONE);
            return;
        }
        StringBuilder sb = new StringBuilder("Фильтр: ");
        if (hasGenre) {
            sb.append(genre);
        }
        if (hasRating) {
            if (hasGenre) sb.append(" · ");
            sb.append(String.format(Locale.US, "★ %.1f+", minRating));
        }
        textViewActiveFilter.setText(sb.toString());
        textViewActiveFilter.setVisibility(View.VISIBLE);
    }
}
