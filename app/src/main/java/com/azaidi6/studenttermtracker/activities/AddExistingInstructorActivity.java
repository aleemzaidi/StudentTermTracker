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
import com.azaidi6.studenttermtracker.adapters.ExistingInstructorAdapter;
import com.azaidi6.studenttermtracker.helper.DatabaseHelper;
import com.azaidi6.studenttermtracker.model.Assessment;
import com.azaidi6.studenttermtracker.model.Instructor;

import java.util.List;
import java.util.Objects;

public class AddExistingInstructorActivity extends AppCompatActivity implements ExistingInstructorAdapter.OnInstructorClickListener {
    RecyclerView recyclerView;
    private ExistingInstructorAdapter instructorAdapter;
    private Toolbar toolbar;
    private ImageView homeButton;
    DatabaseHelper databaseHelper;
    List<Instructor> instructorList;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.add_existing_instructor_list_activity);

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        setTitle("List of Available Instructors");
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
        recyclerView = findViewById(R.id.recyclerViewInstructors);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        instructorList = databaseHelper.getAllAvailableInstructors();
        instructorAdapter = new ExistingInstructorAdapter(instructorList, this);
        recyclerView.setAdapter(instructorAdapter);

    }

    @Override
    public void onInstructorClick(Instructor instructor) {
        Intent intent = getIntent();
        if(intent.hasExtra("courseId")) {
            int courseId = intent.getIntExtra("courseId", -1);
            databaseHelper.updateInstructor(instructor.getId(), instructor.getName(), instructor.getEmail(), instructor.getPhone(), courseId);
            Intent newIntent = new Intent(AddExistingInstructorActivity.this, CourseDetailActivity.class);
            newIntent.putExtra("courseId", courseId);
            instructorAdapter.notifyDataSetChanged();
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