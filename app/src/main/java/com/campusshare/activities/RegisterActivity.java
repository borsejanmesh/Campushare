package com.campusshare.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.campusshare.R;
import com.campusshare.utils.SessionManager;
import com.campusshare.utils.SupabaseManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import io.github.jan.supabase.auth.user.UserInfo;
import kotlin.Unit;

public class RegisterActivity extends AppCompatActivity {
    private TextInputLayout tilName, tilEmail, tilPassword;
    private TextInputEditText etName, etEmail, etPassword;
    private MaterialButton btnRegister;
    private TextView tvLogin;
    private LinearProgressIndicator progressBar;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        sessionManager = new SessionManager(this);
        initViews();
        setupClickListeners();
    }

    private void initViews() {
        tilName = findViewById(R.id.tilName);
        tilEmail = findViewById(R.id.tilEmail);
        tilPassword = findViewById(R.id.tilPassword);
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnRegister = findViewById(R.id.btnRegister);
        tvLogin = findViewById(R.id.tvLogin);
        progressBar = findViewById(R.id.progressBar);
    }

    private void setupClickListeners() {
        btnRegister.setOnClickListener(v -> attemptRegister());
        tvLogin.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    private void attemptRegister() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(email) || password.length() < 6) {
            Toast.makeText(this, "Please fill all valid details", Toast.LENGTH_SHORT).show();
            return;
        }

        // Check network before calling Supabase
        if (!SupabaseManager.isNetworkAvailable(this)) {
            Toast.makeText(this, "No internet connection. Please check your network.", Toast.LENGTH_LONG).show();
            return;
        }

        setLoading(true);
        SupabaseManager.signUp(email, password, new SupabaseManager.SupabaseCallback<Unit>() {
            @Override
            public void onSuccess(Unit result) {
                // Instantly fetch the user for a smooth transition
                UserInfo user = SupabaseManager.getCurrentUser();
                String userId = (user != null) ? user.getId() : "new_user";

                sessionManager.createLoginSession(userId, name, email);
                setLoading(false);

                Intent intent = new Intent(RegisterActivity.this, HomeActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }

            @Override
            public void onError(Throwable error) {
                setLoading(false);
                String msg = error.getMessage();
                
                if (msg != null && msg.contains("Unable to resolve host")) {
                    msg = "Couldn't reach server. Check your internet connection.";
                } else if (msg != null && msg.contains("signup_disabled")) {
                    msg = "Check Supabase: Allow New Users must be ON";
                }
                
                Toast.makeText(RegisterActivity.this, "Error: " + msg, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void setLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnRegister.setEnabled(!loading);
    }
}