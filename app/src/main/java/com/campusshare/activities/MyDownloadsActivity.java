package com.campusshare.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.campusshare.R;
import com.campusshare.adapters.DownloadedFileAdapter;
import com.campusshare.models.DownloadedFile;
import com.campusshare.utils.FileUtils;

import java.util.List;

/**
 * Displays all locally downloaded PDF files.
 * Works fully offline – reads from app-specific local storage.
 */
public class MyDownloadsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TextView tvEmpty;
    private DownloadedFileAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_downloads);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(getString(R.string.my_downloads));
        }

        recyclerView = findViewById(R.id.recyclerView);
        tvEmpty      = findViewById(R.id.tvEmpty);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        loadDownloadedFiles();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh whenever the screen becomes visible (e.g., after a deletion)
        loadDownloadedFiles();
    }

    private void loadDownloadedFiles() {
        List<DownloadedFile> files = FileUtils.getDownloadedFiles(this);

        if (files.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
            return;
        }

        tvEmpty.setVisibility(View.GONE);
        recyclerView.setVisibility(View.VISIBLE);

        adapter = new DownloadedFileAdapter(this, files,
                // Open callback
                file -> FileUtils.openPdf(this, file.getFilePath()),

                // Delete callback
                (file, position) -> {
                    boolean deleted = FileUtils.deleteFile(file.getFilePath());
                    if (deleted) {
                        adapter.removeItem(position);
                        if (adapter.getItemCount() == 0) {
                            tvEmpty.setVisibility(View.VISIBLE);
                            recyclerView.setVisibility(View.GONE);
                        }
                    }
                }
        );

        recyclerView.setAdapter(adapter);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
