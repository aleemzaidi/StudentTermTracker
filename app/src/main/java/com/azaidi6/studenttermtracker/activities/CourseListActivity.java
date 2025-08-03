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
import com.azaidi6.studenttermtracker.adapters.TermAdapter;
import com.azaidi6.studenttermtracker.helper.DatabaseHelper;
import com.azaidi6.studenttermtracker.model.Course;
import com.azaidi6.studenttermtracker.model.Term;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;
import java.util.Objects;

public class CourseListActivity extends AppCompatActivity implements CourseAdapter.OnCourseClickListener {
    RecyclerView recyclerView;
    private CourseAdapter courseAdapter;
    private Toolbar toolbar;
    private ImageView homeButton;
    DatabaseHelper databaseHelper;
    List<Course> courseList;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.course_list_activity);

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        setTitle("List of All Courses");
        toolbar.setNavigationOnClickListener(v -> startActivity(new Intent(getApplicationContext(), MainActivity.class)));
        Objects.requireNonNull(getSupportActionBar()).setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowHomeEnabled(true);
        homeButton = findViewById(R.id.imageViewHome);
        homeButton.setOnClickListener(v -> startActivity(new Intent(getApplicationContext(), MainActivity.class)));

        databaseHelper = new DatabaseHelper(this);
        recyclerView = findViewById(R.id.recyclerViewCourses);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        courseList = databaseHelper.getAllCourses();
        courseAdapter = new CourseAdapter(courseList, this);
        recyclerView.setAdapter(courseAdapter);

        FloatingActionButton fabAddCourse = findViewById(R.id.fabAddCourse);
        fabAddCourse.setOnClickListener(v -> {
            Intent intent = new Intent(CourseListActivity.this, AddEditCourseActivity.class);
            startActivity(intent);
        });
    }

    @Override
    public void onCourseClick(Course course) {
        Intent intent = new Intent(CourseListActivity.this, CourseDetailActivity.class);
        intent.putExtra("courseId", course.getId());
        startActivity(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();

        // Attempt to load a previously saved list
        courseList = databaseHelper.getAllCourses();
        courseAdapter = new CourseAdapter(courseList, this);
        recyclerView.setAdapter(courseAdapter);
    }
}