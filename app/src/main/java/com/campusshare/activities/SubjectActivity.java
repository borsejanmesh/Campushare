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
 * Displays subjects for the selected branch and semester.
 */
public class SubjectActivity extends AppCompatActivity {

    public static final String EXTRA_SUBJECT = "extra_subject";

    private String selectedBranch;
    private String selectedSemester;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_simple_list);

        selectedBranch   = getIntent().getStringExtra(BranchActivity.EXTRA_BRANCH);
        selectedSemester = getIntent().getStringExtra(SemesterActivity.EXTRA_SEMESTER);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(selectedSemester);
            getSupportActionBar().setSubtitle(getString(R.string.select_subject));
        }

        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        List<String> subjects = AcademicData.getSubjects(selectedBranch, selectedSemester);

        SimpleListAdapter adapter = new SimpleListAdapter(subjects, (item, position) -> {
            Intent intent = new Intent(SubjectActivity.this, MaterialListActivity.class);
            intent.putExtra(BranchActivity.EXTRA_BRANCH, selectedBranch);
            intent.putExtra(SemesterActivity.EXTRA_SEMESTER, selectedSemester);
            intent.putExtra(EXTRA_SUBJECT, item);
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
