package com.campusshare.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.campusshare.R;
import com.campusshare.utils.SessionManager;
import com.campusshare.utils.SupabaseManager;

import io.github.jan.supabase.auth.user.UserInfo;
import kotlin.Unit;

public class HomeActivity extends AppCompatActivity {

    private SessionManager sessionManager;
    private TextView tvWelcome;
    private CardView cardLearn, cardUpload, cardDownloads;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        sessionManager = new SessionManager(this);

        initViews();
        setupUser();
        setupClickListeners();
    }

    private void initViews() {
        tvWelcome = findViewById(R.id.tvWelcome);
        cardLearn = findViewById(R.id.cardLearn);
        cardUpload = findViewById(R.id.cardUpload);
        cardDownloads = findViewById(R.id.cardDownloads);
    }

    private void setupUser() {
        UserInfo user = SupabaseManager.getCurrentUser();
        if (user != null) {
            String email = user.getEmail();
            if (email != null) {
                tvWelcome.setText("Welcome, " + email.split("@")[0] + " 👋");
            }
        } else {
            // If session is lost, go to login
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        }
    }

    private void setupClickListeners() {
        cardLearn.setOnClickListener(v -> {
            // Navigates to the flow to select branch -> semester -> subject
            startActivity(new Intent(HomeActivity.this, BranchActivity.class));
        });

        cardUpload.setOnClickListener(v -> {
            startActivity(new Intent(HomeActivity.this, UploadActivity.class));
        });

        cardDownloads.setOnClickListener(v -> {
            startActivity(new Intent(HomeActivity.this, MyDownloadsActivity.class));
        });
    }

    private void performLogout() {
        SupabaseManager.signOut(new SupabaseManager.SupabaseCallback<Unit>() {
            @Override
            public void onSuccess(Unit result) {
                sessionManager.logoutUser();
                Intent intent = new Intent(HomeActivity.this, LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }

            @Override
            public void onError(Throwable error) {
                Toast.makeText(HomeActivity.this, "Logout Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
