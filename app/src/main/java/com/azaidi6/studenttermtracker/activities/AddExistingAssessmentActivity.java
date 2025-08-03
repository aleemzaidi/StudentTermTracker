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
import com.azaidi6.studenttermtracker.adapters.ExistingAssessmentAdapter;
import com.azaidi6.studenttermtracker.adapters.ExistingCourseAdapter;
import com.azaidi6.studenttermtracker.helper.DatabaseHelper;
import com.azaidi6.studenttermtracker.model.Assessment;
import com.azaidi6.studenttermtracker.model.Course;

import java.util.List;
import java.util.Objects;

public class AddExistingAssessmentActivity extends AppCompatActivity implements ExistingAssessmentAdapter.OnAssessmentClickListener {
    RecyclerView recyclerView;
    private ExistingAssessmentAdapter assessmentAdapter;
    private Toolbar toolbar;
    private ImageView homeButton;
    DatabaseHelper databaseHelper;
    List<Assessment> assessmentList;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.add_existing_assessment_list_activity);

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        setTitle("List of Available Assessments");
        toolbar.setNavigationOnClickListener(v -> {
            Intent intent = new Intent(getApplicationContext(), CourseDetailActivity.class);
            intent.putExtra("courseId", getIntent().getIntExtra("courseId",-1));
            startActivity(intent);
        });
        Objects.requireNonNull(getSupportActionBar()).setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowHomeEnabled(true);
        homeButton = findViewById(R.id.imageViewHome);
        homeButton.setOnClickListener(v -> startActivity(new Intent(getApplicationContext(), MainActivity.class)));

        databaseHelper = new DatabaseHelper(this);
        recyclerView = findViewById(R.id.recyclerViewAssessments);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        assessmentList = databaseHelper.getAllAvailableAssessments();
        assessmentAdapter = new ExistingAssessmentAdapter(assessmentList, this);
        recyclerView.setAdapter(assessmentAdapter);

    }

    @Override
    public void onAssessmentClick(Assessment assessment) {
        Intent intent = getIntent();
        if(intent.hasExtra("courseId")) {
            int courseId = intent.getIntExtra("courseId", -1);
            databaseHelper.updateAssessment(assessment.getId(), assessment.getTitle(), assessment.getStartDate(), assessment.getEndDate(), assessment.getType(), courseId);
            Intent newIntent = new Intent(AddExistingAssessmentActivity.this, CourseDetailActivity.class);
            newIntent.putExtra("courseId", courseId);
            assessmentAdapter.notifyDataSetChanged();
            startActivity(newIntent);
        }
    }

//    @Override
//    protected void onResume() {
//        super.onResume();
//
//        // Attempt to load a previously saved list
//        courseList = databaseHelper.getAllAvailableCourses();
//        courseAdapter = new ExistingCourseAdapter(courseList, this);
//        recyclerView.setAdapter(courseAdapter);
//    }
}