package ru.mirea.fedorov.cinesense.presentation;

import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.google.android.material.appbar.MaterialToolbar;

import ru.mirea.fedorov.cinesense.R;

public abstract class BaseActivity extends AppCompatActivity {

    protected void setupChrome(boolean showUp) {
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        WindowInsetsControllerCompat insetsController =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        if (insetsController != null) {
            insetsController.setAppearanceLightStatusBars(false);
        }

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(showUp);
            }
        }

        View appBar = findViewById(R.id.appBarLayout);
        View content = findViewById(R.id.contentContainer);

        if (appBar != null) {
            ViewCompat.setOnApplyWindowInsetsListener(appBar, (view, insets) -> {
                Insets status = insets.getInsets(WindowInsetsCompat.Type.statusBars());
                view.setPadding(0, status.top, 0, 0);
                return insets;
            });
        }

        if (content != null) {
            final int left = content.getPaddingLeft();
            final int top = content.getPaddingTop();
            final int right = content.getPaddingRight();
            final int bottom = content.getPaddingBottom();
            ViewCompat.setOnApplyWindowInsetsListener(content, (view, insets) -> {
                Insets navBars = insets.getInsets(WindowInsetsCompat.Type.navigationBars());
                Insets ime = insets.getInsets(WindowInsetsCompat.Type.ime());
                int extraBottom = Math.max(navBars.bottom, ime.bottom);
                view.setPadding(left, top, right, bottom + extraBottom);
                return insets;
            });
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        getOnBackPressedDispatcher().onBackPressed();
        return true;
    }
}
