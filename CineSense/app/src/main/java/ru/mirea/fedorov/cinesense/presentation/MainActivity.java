package ru.mirea.fedorov.cinesense.presentation;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import ru.mirea.fedorov.cinesense.R;

public class MainActivity extends BaseActivity implements ShowNavigator {
    private static final String TAG_CATALOG = "tab_catalog";
    private static final String TAG_WATCHLIST = "tab_watchlist";
    private static final String TAG_SENTIMENT = "tab_sentiment";
    private static final String TAG_PROFILE = "tab_profile";
    private static final String TAG_DETAILS = "show_details";
    private static final String KEY_ACTIVE_TAB = "active_tab_id";

    private CatalogViewModel catalogViewModel;
    private BottomNavigationView bottomNavigation;
    private int activeTabId = R.id.nav_catalog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        setupChrome(false);

        catalogViewModel = new ViewModelProvider(
                this,
                new CineSenseViewModelFactory(getApplication())
        ).get(CatalogViewModel.class);

        bottomNavigation = findViewById(R.id.bottomNavigation);

        FragmentManager fm = getSupportFragmentManager();
        if (savedInstanceState == null) {
            CatalogFragment catalogFragment = new CatalogFragment();
            WatchlistFragment watchlistFragment = new WatchlistFragment();
            SentimentFragment sentimentFragment = new SentimentFragment();
            ProfileFragment profileFragment = new ProfileFragment();
            fm.beginTransaction()
                    .setReorderingAllowed(true)
                    .add(R.id.fragment_container, catalogFragment, TAG_CATALOG)
                    .add(R.id.fragment_container, watchlistFragment, TAG_WATCHLIST)
                    .add(R.id.fragment_container, sentimentFragment, TAG_SENTIMENT)
                    .add(R.id.fragment_container, profileFragment, TAG_PROFILE)
                    .hide(watchlistFragment)
                    .hide(sentimentFragment)
                    .hide(profileFragment)
                    .commit();
        } else {
            activeTabId = savedInstanceState.getInt(KEY_ACTIVE_TAB, R.id.nav_catalog);
        }

        fm.addOnBackStackChangedListener(this::syncChromeForBackStack);

        bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (fm.getBackStackEntryCount() > 0) {
                fm.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);
            }
            switchTab(itemId);
            return true;
        });

        bottomNavigation.setSelectedItemId(activeTabId);
        syncChromeForBackStack();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_ACTIVE_TAB, activeTabId);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.catalog_menu, menu);
        return true;
    }

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        boolean showLayoutMenu = activeTabId == R.id.nav_catalog
                && getSupportFragmentManager().getBackStackEntryCount() == 0;
        menu.findItem(R.id.action_layout_linear).setVisible(showLayoutMenu);
        menu.findItem(R.id.action_layout_grid).setVisible(showLayoutMenu);
        menu.findItem(R.id.action_layout_staggered).setVisible(showLayoutMenu);
        return super.onPrepareOptionsMenu(menu);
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

    @Override
    public void openShowDetails(int showId) {
        FragmentManager fm = getSupportFragmentManager();
        Fragment current = findTabFragment(fm, activeTabId);
        if (current == null) {
            return;
        }
        fm.beginTransaction()
                .setReorderingAllowed(true)
                .hide(current)
                .add(R.id.fragment_container, ShowDetailsFragment.newInstance(showId), TAG_DETAILS)
                .addToBackStack(TAG_DETAILS)
                .commit();
    }

    @Override
    public void openProfileTab() {
        bottomNavigation.setSelectedItemId(R.id.nav_profile);
    }

    private void switchTab(int tabId) {
        activeTabId = tabId;
        FragmentManager fm = getSupportFragmentManager();
        Fragment catalog = fm.findFragmentByTag(TAG_CATALOG);
        Fragment watchlist = fm.findFragmentByTag(TAG_WATCHLIST);
        Fragment sentiment = fm.findFragmentByTag(TAG_SENTIMENT);
        Fragment profile = fm.findFragmentByTag(TAG_PROFILE);
        Fragment target = findTabFragment(fm, tabId);
        if (catalog == null || watchlist == null || sentiment == null || profile == null || target == null) {
            return;
        }
        fm.beginTransaction()
                .setReorderingAllowed(true)
                .hide(catalog)
                .hide(watchlist)
                .hide(sentiment)
                .hide(profile)
                .show(target)
                .commit();
        updateToolbarTitleForTab(tabId);
        invalidateOptionsMenu();
    }

    private void syncChromeForBackStack() {
        boolean hasDetails = getSupportFragmentManager().getBackStackEntryCount() > 0;
        bottomNavigation.setVisibility(hasDetails ? View.GONE : View.VISIBLE);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(hasDetails);
        }
        if (!hasDetails) {
            updateToolbarTitleForTab(activeTabId);
        }
        invalidateOptionsMenu();
        View container = findViewById(R.id.fragment_container);
        if (container != null) {
            container.requestApplyInsets();
        }
    }

    private void updateToolbarTitleForTab(int tabId) {
        if (getSupportActionBar() == null) {
            return;
        }
        if (tabId == R.id.nav_watchlist) {
            getSupportActionBar().setTitle(R.string.nav_watchlist);
        } else if (tabId == R.id.nav_sentiment) {
            getSupportActionBar().setTitle(R.string.nav_sentiment);
        } else if (tabId == R.id.nav_profile) {
            getSupportActionBar().setTitle(R.string.nav_profile);
        } else {
            getSupportActionBar().setTitle(R.string.app_name);
        }
    }

    private Fragment findTabFragment(FragmentManager fm, int tabId) {
        if (tabId == R.id.nav_watchlist) {
            return fm.findFragmentByTag(TAG_WATCHLIST);
        }
        if (tabId == R.id.nav_sentiment) {
            return fm.findFragmentByTag(TAG_SENTIMENT);
        }
        if (tabId == R.id.nav_profile) {
            return fm.findFragmentByTag(TAG_PROFILE);
        }
        return fm.findFragmentByTag(TAG_CATALOG);
    }
}
