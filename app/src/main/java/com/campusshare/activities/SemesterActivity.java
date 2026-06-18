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
 * Displays semesters for the selected branch.
 */
public class SemesterActivity extends AppCompatActivity {

    public static final String EXTRA_SEMESTER = "extra_semester";

    private String selectedBranch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_simple_list);

        selectedBranch = getIntent().getStringExtra(BranchActivity.EXTRA_BRANCH);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(selectedBranch);
            getSupportActionBar().setSubtitle(getString(R.string.select_semester));
        }

        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        List<String> semesters = AcademicData.getSemesters();

        SimpleListAdapter adapter = new SimpleListAdapter(semesters, (item, position) -> {
            Intent intent = new Intent(SemesterActivity.this, SubjectActivity.class);
            intent.putExtra(BranchActivity.EXTRA_BRANCH, selectedBranch);
            intent.putExtra(EXTRA_SEMESTER, item);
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
