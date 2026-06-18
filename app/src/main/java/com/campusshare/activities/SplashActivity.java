package com.campusshare.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.campusshare.R;
import com.campusshare.utils.SupabaseManager;

import io.github.jan.supabase.auth.user.UserInfo;

public class SplashActivity extends AppCompatActivity {

    private static final long SPLASH_DELAY = 1800L;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            // Check for network before attempting any Supabase calls
            if (!SupabaseManager.isNetworkAvailable(this)) {
                Toast.makeText(this, "No internet connection. Using offline mode if available.", Toast.LENGTH_LONG).show();
                proceedToNextActivity(null);
                return;
            }

            try {
                // Check for existing Supabase session (may trigger a refresh token request)
                UserInfo currentUser = SupabaseManager.getCurrentUser();
                proceedToNextActivity(currentUser);
            } catch (Exception e) {
                // Handle "Unable to resolve host" or other network exceptions gracefully
                proceedToNextActivity(null);
            }
        }, SPLASH_DELAY);
    }

    private void proceedToNextActivity(UserInfo currentUser) {
        Intent intent;
        if (currentUser != null) {
            // User is already logged in -> Go to Home
            intent = new Intent(SplashActivity.this, HomeActivity.class);
        } else {
            // No session or error -> Go to Register/Login
            intent = new Intent(SplashActivity.this, RegisterActivity.class);
        }
        startActivity(intent);
        finish();
    }
}
