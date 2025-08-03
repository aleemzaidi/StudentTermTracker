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
import com.azaidi6.studenttermtracker.adapters.CourseAdapter;
import com.azaidi6.studenttermtracker.adapters.ExistingCourseAdapter;
import com.azaidi6.studenttermtracker.helper.DatabaseHelper;
import com.azaidi6.studenttermtracker.model.Course;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;
import java.util.Objects;

public class AddExistingCourseActivity extends AppCompatActivity implements ExistingCourseAdapter.OnCourseClickListener {
    RecyclerView recyclerView;
    private ExistingCourseAdapter courseAdapter;
    private Toolbar toolbar;
    private ImageView homeButton;
    DatabaseHelper databaseHelper;
    List<Course> courseList;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.add_existing_course_list_activity);

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        setTitle("List of Available Courses");
        toolbar.setNavigationOnClickListener(v -> {
            Intent intent = new Intent(getApplicationContext(), TermDetailActivity.class);
            intent.putExtra("termId", getIntent().getIntExtra("termId",-1));
            startActivity(intent);

        });
        Objects.requireNonNull(getSupportActionBar()).setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowHomeEnabled(true);
        homeButton = findViewById(R.id.imageViewHome);
        homeButton.setOnClickListener(v -> startActivity(new Intent(getApplicationContext(), MainActivity.class)));

        databaseHelper = new DatabaseHelper(this);
        recyclerView = findViewById(R.id.recyclerViewCourses);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        courseList = databaseHelper.getAllAvailableCourses();
        courseAdapter = new ExistingCourseAdapter(courseList, this);
        recyclerView.setAdapter(courseAdapter);

    }

    @Override
    public void onCourseClick(Course course) {
        Intent intent = getIntent();
        if(intent.hasExtra("termId")) {
            int termId = intent.getIntExtra("termId", -1);
            databaseHelper.updateCourse(course.getId(), course.getTitle(), course.getStart(), course.getEnd(), course.getStatus(), course.getNotes(), termId);
            Intent newIntent = new Intent(AddExistingCourseActivity.this, TermDetailActivity.class);
            newIntent.putExtra("termId", termId);
            courseAdapter.notifyDataSetChanged();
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