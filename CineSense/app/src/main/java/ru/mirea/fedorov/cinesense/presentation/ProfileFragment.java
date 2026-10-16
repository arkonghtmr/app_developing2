package ru.mirea.fedorov.cinesense.presentation;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import ru.mirea.fedorov.cinesense.R;
import ru.mirea.fedorov.cinesense.domain.models.User;

public class ProfileFragment extends Fragment {
    private AuthViewModel authViewModel;
    private CatalogViewModel catalogViewModel;

    private View layoutGuest;
    private View layoutUser;
    private TextInputEditText editTextLogin;
    private TextInputEditText editTextPassword;
    private ProgressBar progressBar;
    private MaterialButton buttonLogin;
    private MaterialButton buttonRegister;
    private TextView textViewUserLogin;
    private TextView textViewUserEmail;
    private TextView textViewStatWatchlist;
    private TextView textViewStatReviews;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        CineSenseViewModelFactory factory =
                new CineSenseViewModelFactory(requireActivity().getApplication());
        authViewModel = new ViewModelProvider(requireActivity(), factory).get(AuthViewModel.class);
        catalogViewModel = new ViewModelProvider(requireActivity(), factory).get(CatalogViewModel.class);

        layoutGuest = view.findViewById(R.id.layoutProfileGuest);
        layoutUser = view.findViewById(R.id.layoutProfileUser);
        editTextLogin = view.findViewById(R.id.editTextLogin);
        editTextPassword = view.findViewById(R.id.editTextPassword);
        progressBar = view.findViewById(R.id.progressBarProfileAuth);
        buttonLogin = view.findViewById(R.id.buttonLogin);
        buttonRegister = view.findViewById(R.id.buttonRegister);
        textViewUserLogin = view.findViewById(R.id.textViewUserLogin);
        textViewUserEmail = view.findViewById(R.id.textViewUserEmail);
        textViewStatWatchlist = view.findViewById(R.id.textViewStatWatchlist);
        textViewStatReviews = view.findViewById(R.id.textViewStatReviews);

        authViewModel.getCurrentUser().observe(getViewLifecycleOwner(), this::renderSession);
        authViewModel.getWatchlistCount().observe(getViewLifecycleOwner(), count ->
                textViewStatWatchlist.setText(String.valueOf(count == null ? 0 : count))
        );
        authViewModel.getReviewsCount().observe(getViewLifecycleOwner(), count ->
                textViewStatReviews.setText(String.valueOf(count == null ? 0 : count))
        );
        authViewModel.getLoading().observe(getViewLifecycleOwner(), loading -> {
            boolean busy = Boolean.TRUE.equals(loading);
            progressBar.setVisibility(busy ? View.VISIBLE : View.GONE);
            buttonLogin.setEnabled(!busy);
            buttonRegister.setEnabled(!busy);
        });
        authViewModel.getAuthOutcome().observe(getViewLifecycleOwner(), outcome -> {
            if (outcome == null) {
                return;
            }
            authViewModel.consumeAuthOutcome();
            if (outcome.isSuccess()) {
                editTextPassword.setText("");
                catalogViewModel.refreshWatchlist();
                Toast.makeText(
                        requireContext(),
                        "Добро пожаловать, " + outcome.getUser().getLogin(),
                        Toast.LENGTH_SHORT
                ).show();
            } else {
                Toast.makeText(requireContext(), outcome.getErrorMessage(), Toast.LENGTH_LONG).show();
            }
        });

        buttonLogin.setOnClickListener(v -> authViewModel.login(
                editTextLogin.getText() == null ? "" : editTextLogin.getText().toString(),
                editTextPassword.getText() == null ? "" : editTextPassword.getText().toString()
        ));
        buttonRegister.setOnClickListener(v -> authViewModel.register(
                editTextLogin.getText() == null ? "" : editTextLogin.getText().toString(),
                editTextPassword.getText() == null ? "" : editTextPassword.getText().toString()
        ));
        view.findViewById(R.id.buttonLogout).setOnClickListener(v -> {
            authViewModel.logout();
            catalogViewModel.refreshWatchlist();
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        if (authViewModel != null) {
            authViewModel.refreshSession();
        }
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if (!hidden && authViewModel != null) {
            authViewModel.refreshSession();
        }
    }

    private void renderSession(User user) {
        if (user == null) {
            layoutGuest.setVisibility(View.VISIBLE);
            layoutUser.setVisibility(View.GONE);
            return;
        }
        layoutGuest.setVisibility(View.GONE);
        layoutUser.setVisibility(View.VISIBLE);
        textViewUserLogin.setText(user.getLogin());
        textViewUserEmail.setText(user.getEmail());
    }
}
