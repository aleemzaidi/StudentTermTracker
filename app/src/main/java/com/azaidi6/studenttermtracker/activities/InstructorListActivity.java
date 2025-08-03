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
import com.azaidi6.studenttermtracker.adapters.InstructorAdapter;
import com.azaidi6.studenttermtracker.adapters.TermAdapter;
import com.azaidi6.studenttermtracker.helper.DatabaseHelper;
import com.azaidi6.studenttermtracker.model.Instructor;
import com.azaidi6.studenttermtracker.model.Term;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;
import java.util.Objects;

public class InstructorListActivity extends AppCompatActivity implements InstructorAdapter.OnInstructorClickListener {
    RecyclerView recyclerView;
    private InstructorAdapter instructorAdapter;
    private Toolbar toolbar;
    private ImageView homeButton;
    DatabaseHelper databaseHelper;
    List<Instructor> instructorList;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.instructor_list_activity);

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> startActivity(new Intent(getApplicationContext(), MainActivity.class)));
        Objects.requireNonNull(getSupportActionBar()).setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowHomeEnabled(true);
        homeButton = findViewById(R.id.imageViewHome);
        homeButton.setOnClickListener(v -> startActivity(new Intent(getApplicationContext(), MainActivity.class)));

        databaseHelper = new DatabaseHelper(this);
        recyclerView = findViewById(R.id.recyclerViewInstructors);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        instructorList = databaseHelper.getAllInstructors();
        instructorAdapter = new InstructorAdapter(instructorList, this);
        recyclerView.setAdapter(instructorAdapter);

        FloatingActionButton fabAddTerm = findViewById(R.id.fabAddInstructor);
        fabAddTerm.setOnClickListener(v -> {
            Intent intent = new Intent(InstructorListActivity.this, AddEditInstructorActivity.class);
            startActivity(intent);
        });
    }

    @Override
    public void onInstructorClick(Instructor instructor) {
        Intent intent = new Intent(InstructorListActivity.this, AddEditInstructorActivity.class);
        intent.putExtra("instructorId", instructor.getId());
        startActivity(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();

        // Attempt to load a previously saved list
        instructorList = databaseHelper.getAllInstructors();
        instructorAdapter = new InstructorAdapter(instructorList, this);
        recyclerView.setAdapter(instructorAdapter);
    }
}