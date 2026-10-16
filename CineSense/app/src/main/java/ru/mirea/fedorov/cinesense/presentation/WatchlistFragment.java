package ru.mirea.fedorov.cinesense.presentation;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.List;

import ru.mirea.fedorov.cinesense.R;
import ru.mirea.fedorov.cinesense.domain.models.WatchStatus;
import ru.mirea.fedorov.cinesense.domain.models.WatchlistEntry;

public class WatchlistFragment extends Fragment {
    private WatchlistViewModel viewModel;
    private ShowAdapter adapter;
    private View layoutGuest;
    private View layoutUser;
    private TextView textViewEmpty;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        return inflater.inflate(R.layout.fragment_watchlist, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(
                requireActivity(),
                new CineSenseViewModelFactory(requireActivity().getApplication())
        ).get(WatchlistViewModel.class);

        layoutGuest = view.findViewById(R.id.layoutGuestWatchlist);
        layoutUser = view.findViewById(R.id.layoutUserWatchlist);
        textViewEmpty = view.findViewById(R.id.textViewEmptyWatchlist);
        RecyclerView recyclerView = view.findViewById(R.id.recyclerViewWatchlist);
        ChipGroup chipGroup = view.findViewById(R.id.chipGroupWatchFilter);

        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new ShowAdapter(show -> {
            if (requireActivity() instanceof ShowNavigator) {
                ((ShowNavigator) requireActivity()).openShowDetails(show.getId());
            }
        });
        recyclerView.setAdapter(adapter);

        view.findViewById(R.id.buttonGoToProfile).setOnClickListener(v -> {
            if (requireActivity() instanceof ShowNavigator) {
                ((ShowNavigator) requireActivity()).openProfileTab();
            }
        });

        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                return;
            }
            int id = checkedIds.get(0);
            if (id == R.id.chipWatchWant) {
                viewModel.setFilter(WatchStatus.WANT_TO_WATCH);
            } else if (id == R.id.chipWatchDone) {
                viewModel.setFilter(WatchStatus.WATCHED);
            } else {
                viewModel.setFilter(null);
            }
        });

        viewModel.getGuestMode().observe(getViewLifecycleOwner(), isGuest -> {
            boolean guest = Boolean.TRUE.equals(isGuest);
            layoutGuest.setVisibility(guest ? View.VISIBLE : View.GONE);
            layoutUser.setVisibility(guest ? View.GONE : View.VISIBLE);
        });

        viewModel.getFilteredEntries().observe(getViewLifecycleOwner(), entries -> {
            List<ShowItemState> states = new ArrayList<>();
            if (entries != null) {
                for (WatchlistEntry entry : entries) {
                    states.add(new ShowItemState(entry.getShow(), entry.getStatus()));
                }
            }
            adapter.setItems(states);
            textViewEmpty.setVisibility(states.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        if (viewModel != null) {
            viewModel.load();
        }
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if (!hidden && viewModel != null) {
            viewModel.load();
        }
    }
}
