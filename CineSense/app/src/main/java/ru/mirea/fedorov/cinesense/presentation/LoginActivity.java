package ru.mirea.fedorov.cinesense.presentation;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import ru.mirea.fedorov.cinesense.R;

public class LoginActivity extends BaseActivity {
    private AuthViewModel authViewModel;
    private TextInputEditText editTextLogin;
    private TextInputEditText editTextPassword;
    private ProgressBar progressBar;
    private MaterialButton buttonLogin;
    private MaterialButton buttonRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        setupChrome(true);

        authViewModel = new ViewModelProvider(
                this,
                new CineSenseViewModelFactory(getApplication())
        ).get(AuthViewModel.class);

        editTextLogin = findViewById(R.id.editTextLogin);
        editTextPassword = findViewById(R.id.editTextPassword);
        progressBar = findViewById(R.id.progressBarAuth);
        buttonLogin = findViewById(R.id.buttonLogin);
        buttonRegister = findViewById(R.id.buttonRegister);

        authViewModel.getLoading().observe(this, loading -> {
            boolean busy = Boolean.TRUE.equals(loading);
            progressBar.setVisibility(busy ? View.VISIBLE : View.GONE);
            buttonLogin.setEnabled(!busy);
            buttonRegister.setEnabled(!busy);
        });

        authViewModel.getAuthOutcome().observe(this, outcome -> {
            if (outcome == null) {
                return;
            }
            authViewModel.consumeAuthOutcome();
            if (outcome.isSuccess()) {
                Toast.makeText(
                        this,
                        "Добро пожаловать, " + outcome.getUser().getLogin(),
                        Toast.LENGTH_SHORT
                ).show();
                finish();
            } else {
                Toast.makeText(this, outcome.getErrorMessage(), Toast.LENGTH_LONG).show();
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
    }
}
