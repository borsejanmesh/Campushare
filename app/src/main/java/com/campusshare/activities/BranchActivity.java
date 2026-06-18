package com.campusshare.activities;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.campusshare.R;
import com.campusshare.adapters.SimpleListAdapter;
import com.campusshare.utils.AcademicData;

import java.util.List;

/**
 * Displays the list of branches for the student to select.
 */
public class BranchActivity extends AppCompatActivity {

    public static final String EXTRA_BRANCH = "extra_branch";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_simple_list);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(getString(R.string.select_branch));
        }

        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        List<String> branches = AcademicData.getBranches();

        SimpleListAdapter adapter = new SimpleListAdapter(branches, (item, position) -> {
            Intent intent = new Intent(BranchActivity.this, SemesterActivity.class);
            intent.putExtra(EXTRA_BRANCH, item);
            startActivity(intent);
        });

        recyclerView.setAdapter(adapter);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
