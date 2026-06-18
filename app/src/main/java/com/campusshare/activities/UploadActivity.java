package com.campusshare.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.campusshare.R;
import com.campusshare.models.MaterialItem;
import com.campusshare.utils.AcademicData;
import com.campusshare.utils.SupabaseManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.textfield.TextInputEditText;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.List;

import io.github.jan.supabase.auth.user.UserInfo;
import kotlin.Unit;

public class UploadActivity extends AppCompatActivity {

    private static final String TAG = "UploadActivity";
    private AutoCompleteTextView spinnerBranch, spinnerSemester, spinnerSubject, spinnerCategory;
    private TextInputEditText etTitle, etDescription;
    private MaterialButton btnSelectPdf, btnUpload;
    private TextView tvFileName;
    private LinearProgressIndicator progressBar;
    private Uri selectedFileUri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_upload);

        spinnerBranch = findViewById(R.id.spinnerBranch);
        spinnerSemester = findViewById(R.id.spinnerSemester);
        spinnerSubject = findViewById(R.id.spinnerSubject);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        etTitle = findViewById(R.id.etTitle);
        etDescription = findViewById(R.id.etDescription);
        btnSelectPdf = findViewById(R.id.btnSelectPdf);
        btnUpload = findViewById(R.id.btnUpload);
        tvFileName = findViewById(R.id.tvFileName);
        progressBar = findViewById(R.id.progressBar);

        setupDropdowns();

        btnSelectPdf.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("application/pdf");
            startActivityForResult(intent, 101);
        });

        btnUpload.setOnClickListener(v -> startUpload());
    }

    private void setupDropdowns() {
        spinnerBranch.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, AcademicData.getBranches()));
        spinnerSemester.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, AcademicData.getSemesters()));
        spinnerCategory.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, AcademicData.getCategories()));

        spinnerBranch.setOnItemClickListener((parent, view, position, id) -> updateSubjects());
        spinnerSemester.setOnItemClickListener((parent, view, position, id) -> updateSubjects());
    }

    private void updateSubjects() {
        String branch = spinnerBranch.getText().toString();
        String semester = spinnerSemester.getText().toString();
        if (!branch.isEmpty() && !semester.isEmpty()) {
            List<String> subjects = AcademicData.getSubjects(branch, semester);
            spinnerSubject.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, subjects));
            spinnerSubject.setText("", false);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 101 && resultCode == RESULT_OK && data != null) {
            selectedFileUri = data.getData();
            tvFileName.setText("Selected: " + selectedFileUri.getLastPathSegment());
            tvFileName.setVisibility(View.VISIBLE);
        }
    }

    private void startUpload() {
        String title = etTitle.getText().toString().trim();
        String branch = spinnerBranch.getText().toString().trim();
        String semester = spinnerSemester.getText().toString().trim();
        String subject = spinnerSubject.getText().toString().trim();
        String category = spinnerCategory.getText().toString().trim();
        String description = etDescription.getText().toString().trim();

        if (title.isEmpty() || branch.isEmpty() || semester.isEmpty() || subject.isEmpty() || category.isEmpty() || selectedFileUri == null) {
            Toast.makeText(this, "Please fill all required fields and select a file", Toast.LENGTH_SHORT).show();
            return;
        }

        setLoading(true);
        try {
            InputStream is = getContentResolver().openInputStream(selectedFileUri);
            BufferedInputStream bis = new BufferedInputStream(is);
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            byte[] b = new byte[8192];
            int n;
            while ((n = bis.read(b)) != -1) bos.write(b, 0, n);
            byte[] fileData = bos.toByteArray();
            bis.close();

            UserInfo user = SupabaseManager.getCurrentUser();
            String userEmail = user != null ? user.getEmail() : "Anonymous";

            MaterialItem item = new MaterialItem(
                    null, // id
                    title,
                    subject,
                    branch,
                    "", // fileUrl - will be updated in SupabaseManager
                    description,
                    semester,
                    category,
                    userEmail,
                    System.currentTimeMillis()
            );

            Log.d(TAG, "Starting upload for: " + title + " in " + branch + "/" + semester + "/" + subject);

            String fileName = "file_" + System.currentTimeMillis() + ".pdf";
            SupabaseManager.uploadFileAndInsertMetadata(fileName, fileData, item, new SupabaseManager.SupabaseCallback<Unit>() {
                @Override
                public void onSuccess(Unit result) {
                    setLoading(false);
                    Log.d(TAG, "Upload and metadata insertion successful");
                    Toast.makeText(UploadActivity.this, "Upload successful!", Toast.LENGTH_SHORT).show();
                    finish();
                }

                @Override
                public void onError(Throwable error) {
                    setLoading(false);
                    String msg = error.getMessage();
                    Log.e(TAG, "Upload failed: " + msg, error);
                    if ("SESSION_EXPIRED".equals(msg)) {
                        Toast.makeText(UploadActivity.this, "Session expired. Please login again.", Toast.LENGTH_LONG).show();
                    } else if (msg != null && (msg.contains("CORS") || msg.contains("Policy"))) {
                        Toast.makeText(UploadActivity.this, "S3 Storage Error: Access Denied or Policy Failure.", Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(UploadActivity.this, "Upload failed: " + msg, Toast.LENGTH_LONG).show();
                    }
                }
            });
        } catch (Exception e) {
            setLoading(false);
            Log.e(TAG, "Error processing file: " + e.getMessage(), e);
            Toast.makeText(this, "Error processing file: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void setLoading(boolean l) {
        progressBar.setVisibility(l ? View.VISIBLE : View.GONE);
        btnUpload.setEnabled(!l);
        btnUpload.setText(l ? "Uploading..." : "Upload Material");
    }
}
