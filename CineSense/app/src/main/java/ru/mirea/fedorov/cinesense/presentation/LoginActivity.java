package ru.mirea.fedorov.cinesense.presentation;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import ru.mirea.fedorov.cinesense.CineSenseApp;
import ru.mirea.fedorov.cinesense.R;
import ru.mirea.fedorov.cinesense.domain.models.AuthOutcome;
import ru.mirea.fedorov.cinesense.domain.repository.UserRepository;
import ru.mirea.fedorov.cinesense.domain.usecases.LoginUserUseCase;
import ru.mirea.fedorov.cinesense.domain.usecases.RegisterUserUseCase;

public class LoginActivity extends BaseActivity {
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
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

        UserRepository userRepository = ((CineSenseApp) getApplication()).getUserRepository();
        LoginUserUseCase loginUseCase = new LoginUserUseCase(userRepository);
        RegisterUserUseCase registerUseCase = new RegisterUserUseCase(userRepository);

        editTextLogin = findViewById(R.id.editTextLogin);
        editTextPassword = findViewById(R.id.editTextPassword);
        progressBar = findViewById(R.id.progressBarAuth);
        buttonLogin = findViewById(R.id.buttonLogin);
        buttonRegister = findViewById(R.id.buttonRegister);

        buttonLogin.setOnClickListener(v -> performAuth(true, loginUseCase, registerUseCase));
        buttonRegister.setOnClickListener(v -> performAuth(false, loginUseCase, registerUseCase));
    }

    private void performAuth(
            boolean isLogin,
            LoginUserUseCase loginUseCase,
            RegisterUserUseCase registerUseCase
    ) {
        String login = editTextLogin.getText() == null ? "" : editTextLogin.getText().toString();
        String password = editTextPassword.getText() == null ? "" : editTextPassword.getText().toString();
        setLoading(true);
        executor.execute(() -> {
            AuthOutcome outcome = isLogin
                    ? loginUseCase.execute(login, password)
                    : registerUseCase.execute(login, password);
            runOnUiThread(() -> {
                setLoading(false);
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
        });
    }

    private void setLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        buttonLogin.setEnabled(!loading);
        buttonRegister.setEnabled(!loading);
    }

    @Override
    protected void onDestroy() {
        executor.shutdownNow();
        super.onDestroy();
    }
}
