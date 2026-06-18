package com.campusshare.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.campusshare.R;
import com.campusshare.utils.SessionManager;
import com.campusshare.utils.SupabaseManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import io.github.jan.supabase.auth.user.UserInfo;
import kotlin.Unit;

public class LoginActivity extends AppCompatActivity {
    private TextInputEditText etEmail, etPassword;
    private MaterialButton btnLogin;
    private TextView tvRegister;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        sessionManager = new SessionManager(this);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvRegister = findViewById(R.id.tvRegister);

        tvRegister.setOnClickListener(v -> startActivity(new Intent(this, RegisterActivity.class)));
        btnLogin.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String pass = etPassword.getText().toString().trim();

            if (email.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Please enter email and password", Toast.LENGTH_SHORT).show();
                return;
            }

            // Check network before calling Supabase
            if (!SupabaseManager.isNetworkAvailable(this)) {
                Toast.makeText(this, "No internet connection. Please check your network.", Toast.LENGTH_LONG).show();
                return;
            }

            SupabaseManager.signIn(email, pass, new SupabaseManager.SupabaseCallback<Unit>() {
                @Override
                public void onSuccess(Unit result) {
                    UserInfo user = SupabaseManager.getCurrentUser();
                    if (user != null) sessionManager.createLoginSession(user.getId(), "Student", email);
                    startActivity(new Intent(LoginActivity.this, HomeActivity.class));
                    finish();
                }

                @Override
                public void onError(Throwable error) {
                    String msg = error.getMessage();
                    if (msg != null && msg.contains("Unable to resolve host")) {
                        msg = "Couldn't reach server. Check your internet.";
                    }
                    Toast.makeText(LoginActivity.this, "Login Failed: " + msg, Toast.LENGTH_LONG).show();
                }
            });
        });
    }
}
