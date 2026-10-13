package ru.mirea.fedorov.cinesense.presentation;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import com.google.android.material.button.MaterialButton;

import ru.mirea.fedorov.cinesense.R;
import ru.mirea.fedorov.cinesense.domain.models.User;

public class MainActivity extends BaseActivity {
    private CatalogViewModel catalogViewModel;
    private AuthViewModel authViewModel;
    private RecyclerView recyclerView;
    private ShowAdapter adapter;
    private TextView textViewSession;
    private TextView textViewEmpty;
    private TextView textViewOfflineBanner;
    private EditText editTextSearch;
    private ProgressBar progressBar;
    private MaterialButton buttonAuthAction;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        setupChrome(false);

        CineSenseViewModelFactory factory = new CineSenseViewModelFactory(getApplication());
        catalogViewModel = new ViewModelProvider(this, factory).get(CatalogViewModel.class);
        authViewModel = new ViewModelProvider(this, factory).get(AuthViewModel.class);

        recyclerView = findViewById(R.id.recyclerViewShows);
        textViewSession = findViewById(R.id.textViewSession);
        textViewEmpty = findViewById(R.id.textViewEmptyCatalog);
        textViewOfflineBanner = findViewById(R.id.textViewOfflineBanner);
        editTextSearch = findViewById(R.id.editTextSearch);
        progressBar = findViewById(R.id.progressBarCatalog);
        buttonAuthAction = findViewById(R.id.buttonAuthAction);

        adapter = new ShowAdapter(show -> {
            Intent intent = new Intent(MainActivity.this, ShowDetailsActivity.class);
            intent.putExtra(ShowDetailsActivity.EXTRA_SHOW_ID, show.getId());
            startActivity(intent);
        });
        recyclerView.setAdapter(adapter);
        applyLayoutManager(0);

        catalogViewModel.getCatalogItems().observe(this, items -> {
            adapter.setItems(items);
            boolean empty = items == null || items.isEmpty();
            boolean loading = Boolean.TRUE.equals(catalogViewModel.getLoading().getValue());
            textViewEmpty.setVisibility(empty && !loading ? View.VISIBLE : View.GONE);
        });

        catalogViewModel.getLoading().observe(this, loading ->
                progressBar.setVisibility(Boolean.TRUE.equals(loading) ? View.VISIBLE : View.GONE)
        );

        catalogViewModel.getOfflineMode().observe(this, offline ->
                textViewOfflineBanner.setVisibility(Boolean.TRUE.equals(offline) ? View.VISIBLE : View.GONE)
        );

        catalogViewModel.getLayoutMode().observe(this, this::applyLayoutManager);

        authViewModel.getCurrentUser().observe(this, user -> renderSession());
        authViewModel.getWatchlistCount().observe(this, count -> renderSession());

        buttonAuthAction.setOnClickListener(v -> {
            if (authViewModel.getCurrentUser().getValue() == null) {
                startActivity(new Intent(this, LoginActivity.class));
            } else {
                authViewModel.logout();
                catalogViewModel.refreshWatchlist();
            }
        });

        findViewById(R.id.buttonSearch).setOnClickListener(v ->
                catalogViewModel.search(editTextSearch.getText().toString())
        );

        editTextSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                catalogViewModel.search(editTextSearch.getText().toString());
                return true;
            }
            return false;
        });

        textViewOfflineBanner.setOnClickListener(v -> catalogViewModel.loadCatalog());
    }

    @Override
    protected void onResume() {
        super.onResume();
        authViewModel.refreshSession();
        catalogViewModel.refreshWatchlist();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.catalog_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_layout_linear) {
            catalogViewModel.setLayoutMode(0);
            return true;
        }
        if (id == R.id.action_layout_grid) {
            catalogViewModel.setLayoutMode(1);
            return true;
        }
        if (id == R.id.action_layout_staggered) {
            catalogViewModel.setLayoutMode(2);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void applyLayoutManager(Integer mode) {
        int value = mode == null ? 0 : mode;
        RecyclerView.LayoutManager manager;
        if (value == 1) {
            manager = new GridLayoutManager(this, 2);
        } else if (value == 2) {
            manager = new StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL);
        } else {
            manager = new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false);
        }
        recyclerView.setLayoutManager(manager);
        while (recyclerView.getItemDecorationCount() > 0) {
            recyclerView.removeItemDecorationAt(0);
        }
        if (value == 0) {
            recyclerView.addItemDecoration(
                    new DividerItemDecoration(this, DividerItemDecoration.VERTICAL)
            );
        }
    }

    private void renderSession() {
        User user = authViewModel.getCurrentUser().getValue();
        Integer count = authViewModel.getWatchlistCount().getValue();
        int safeCount = count == null ? 0 : count;
        if (user == null) {
            textViewSession.setText(R.string.session_guest);
            buttonAuthAction.setText(R.string.btn_login_short);
        } else {
            textViewSession.setText(
                    getString(R.string.session_user, user.getLogin()) + " · Коллекция: " + safeCount
            );
            buttonAuthAction.setText(R.string.btn_logout);
        }
    }
}
