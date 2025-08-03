package com.azaidi6.studenttermtracker.activities;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.azaidi6.studenttermtracker.MainActivity;
import com.azaidi6.studenttermtracker.R;
import com.azaidi6.studenttermtracker.adapters.AssessmentAdapter;
import com.azaidi6.studenttermtracker.adapters.CourseAdapter;
import com.azaidi6.studenttermtracker.helper.DatabaseHelper;
import com.azaidi6.studenttermtracker.model.Assessment;
import com.azaidi6.studenttermtracker.model.Course;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;
import java.util.Objects;

public class AssessmentListActivity extends AppCompatActivity implements AssessmentAdapter.OnAssessmentClickListener {
    RecyclerView recyclerView;
    private AssessmentAdapter assessmentAdapter;
    private Toolbar toolbar;
    private ImageView homeButton;
    DatabaseHelper databaseHelper;
    List<Assessment> assessmentList;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.assessment_list_activity);

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        setTitle("List of All Assessments");
        toolbar.setNavigationOnClickListener(v -> startActivity(new Intent(getApplicationContext(), MainActivity.class)));
        Objects.requireNonNull(getSupportActionBar()).setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowHomeEnabled(true);
        homeButton = findViewById(R.id.imageViewHome);
        homeButton.setOnClickListener(v -> startActivity(new Intent(getApplicationContext(), MainActivity.class)));

        databaseHelper = new DatabaseHelper(this);
        recyclerView = findViewById(R.id.recyclerViewAssessments);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        assessmentList = databaseHelper.getAllAssessments();
        assessmentAdapter = new AssessmentAdapter(assessmentList, this);
        recyclerView.setAdapter(assessmentAdapter);

        FloatingActionButton fabAddAssessment = findViewById(R.id.fabAddAssessment);
        fabAddAssessment.setOnClickListener(v -> {
            Intent intent = new Intent(AssessmentListActivity.this, AddEditAssessmentActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        // Attempt to load a previously saved list
        assessmentList = databaseHelper.getAllAssessments();
        assessmentAdapter = new AssessmentAdapter(assessmentList, this);
        recyclerView.setAdapter(assessmentAdapter);
    }

    @Override
    public void onAssessmentClick(Assessment assessment) {
//        Intent intent = new Intent(AssessmentListActivity.this, AddEditCourseActivity.class);
//        intent.putExtra("courseId", course.getId());
//        startActivity(intent);
    }

}