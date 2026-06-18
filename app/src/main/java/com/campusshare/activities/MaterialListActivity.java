package com.campusshare.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.campusshare.R;
import com.campusshare.adapters.MaterialAdapter;
import com.campusshare.models.MaterialItem;
import com.campusshare.utils.FileUtils;
import com.campusshare.utils.SupabaseManager;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class MaterialListActivity extends AppCompatActivity {

    private static final String TAG = "MaterialListActivity";
    private RecyclerView recyclerView;
    private TextView tvEmpty;
    private LinearProgressIndicator progressBar;
    private ChipGroup chipGroupCategory;

    private MaterialAdapter adapter;
    private List<MaterialItem> allMaterials = new ArrayList<>();
    private String branch, semester, subject;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_material_list);

        branch   = getIntent().getStringExtra(BranchActivity.EXTRA_BRANCH);
        semester = getIntent().getStringExtra(SemesterActivity.EXTRA_SEMESTER);
        subject  = getIntent().getStringExtra(SubjectActivity.EXTRA_SUBJECT);

        Log.d(TAG, "onCreate: branch=" + branch + ", semester=" + semester + ", subject=" + subject);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(subject != null ? subject : "Materials");
        }

        initViews();
        loadMaterials();
    }

    private void initViews() {
        recyclerView      = findViewById(R.id.recyclerView);
        tvEmpty           = findViewById(R.id.tvEmpty);
        progressBar       = findViewById(R.id.progressBar);
        chipGroupCategory = findViewById(R.id.chipGroupCategory);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new MaterialAdapter(this, new ArrayList<>(), this::onDownloadClicked);
        recyclerView.setAdapter(adapter);
    }

    private void loadMaterials() {
        if (branch == null || semester == null || subject == null) {
            Log.e(TAG, "loadMaterials: Missing parameters!");
            Toast.makeText(this, "Missing selection parameters", Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);

        SupabaseManager.fetchMaterials(branch, semester, subject, new SupabaseManager.SupabaseCallback<List<MaterialItem>>() {
            @Override
            public void onSuccess(List<MaterialItem> result) {
                progressBar.setVisibility(View.GONE);
                allMaterials.clear();
                allMaterials.addAll(result);
                Log.d(TAG, "onSuccess: Loaded " + allMaterials.size() + " items");
                adapter.updateList(allMaterials);
                showEmpty(allMaterials.isEmpty());
            }

            @Override
            public void onError(Throwable error) {
                progressBar.setVisibility(View.GONE);
                Log.e(TAG, "onError: " + error.getMessage(), error);
                Toast.makeText(MaterialListActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                showEmpty(true);
            }
        });
    }

    private void onDownloadClicked(MaterialItem material) {
        String fileName = FileUtils.generateFileName(material.getCategory(), material.getSubject(), material.getTitle());
        
        // Check if already downloaded
        if (FileUtils.isFileDownloaded(this, fileName)) {
            File localFile = FileUtils.getDownloadFile(this, fileName);
            FileUtils.openPdf(this, localFile.getAbsolutePath());
            return;
        }

        // If not, download first
        progressBar.setVisibility(View.VISIBLE);
        Toast.makeText(this, "Downloading file...", Toast.LENGTH_SHORT).show();

        // Extract filename from public URL (last part)
        String remotePath = material.getFileUrl();
        String remoteFileName = remotePath.substring(remotePath.lastIndexOf("/") + 1);

        SupabaseManager.downloadFile(remoteFileName, new SupabaseManager.SupabaseCallback<byte[]>() {
            @Override
            public void onSuccess(byte[] result) {
                progressBar.setVisibility(View.GONE);
                if (FileUtils.saveFile(MaterialListActivity.this, fileName, result)) {
                    File localFile = FileUtils.getDownloadFile(MaterialListActivity.this, fileName);
                    FileUtils.openPdf(MaterialListActivity.this, localFile.getAbsolutePath());
                } else {
                    Toast.makeText(MaterialListActivity.this, "Failed to save file", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onError(Throwable error) {
                progressBar.setVisibility(View.GONE);
                Log.e(TAG, "Download failed: " + error.getMessage());
                Toast.makeText(MaterialListActivity.this, "Download failed: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                
                // Fallback to browser if download fails
                Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(material.getFileUrl()));
                startActivity(browserIntent);
            }
        });
    }

    private void showEmpty(boolean empty) {
        tvEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        recyclerView.setVisibility(empty ? View.GONE : View.VISIBLE);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}