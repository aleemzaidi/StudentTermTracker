package com.azaidi6.studenttermtracker.activities;

import android.annotation.SuppressLint;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.azaidi6.studenttermtracker.MainActivity;
import com.azaidi6.studenttermtracker.R;
import com.azaidi6.studenttermtracker.adapters.TermAdapter;
import com.azaidi6.studenttermtracker.adapters.CourseAdapter;
import com.azaidi6.studenttermtracker.adapters.TermDetailCourseAdapter;
import com.azaidi6.studenttermtracker.helper.DatabaseHelper;
import com.azaidi6.studenttermtracker.model.Course;
import com.azaidi6.studenttermtracker.model.Term;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;
import java.util.Objects;
import java.util.logging.Logger;

public class TermDetailActivity extends AppCompatActivity implements TermDetailCourseAdapter.OnCourseClickListener {
    RecyclerView recyclerView;
    private TermDetailCourseAdapter courseAdapter;
    private TextView termTitle;
    private TextView termDates;
    private TextView noCourses;
    private Toolbar toolbar;
    private ImageView homeButton;
    int termId;
    DatabaseHelper databaseHelper;
    List<Course> courseList;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.term_detail_activity);

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> startActivity(new Intent(getApplicationContext(),TermListActivity.class)));
        Objects.requireNonNull(getSupportActionBar()).setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowHomeEnabled(true);
        homeButton = findViewById(R.id.imageViewHome);
        homeButton.setOnClickListener(v -> startActivity(new Intent(getApplicationContext(), MainActivity.class)));

        databaseHelper = new DatabaseHelper(this);
        termTitle = findViewById(R.id.textViewTermTitle);
        termDates = findViewById(R.id.textViewTermDates);
        noCourses = findViewById(R.id.textViewNoCourses);
        recyclerView = findViewById(R.id.recyclerViewCourses);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // get details of term selected
        Intent intent = getIntent();
        if (intent.hasExtra("termId")) {
            setTitle("Term Details");
            termId = intent.getIntExtra("termId", -1);
            loadTermData(termId); // Load existing term data
        }

        Log.d("INFO", "Term ID is " + termId);
        courseList = databaseHelper.getAllCourses(termId);
        if(courseList.isEmpty()) {
            noCourses.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            noCourses.setVisibility(View.GONE);
            courseAdapter = new TermDetailCourseAdapter(courseList, this);
            recyclerView.setAdapter(courseAdapter);
        }


        ImageButton editButton = findViewById(R.id.editTermButton);
        editButton.setOnClickListener(v -> {
                Intent editIntent = new Intent(this, AddEditTermActivity.class);
                editIntent.putExtra("termId", termId);
                startActivity(editIntent);
        });

        ImageButton deleteButton = findViewById(R.id.deleteTermButton);
        deleteButton.setOnClickListener(v -> {
            List<Course> termCourses = databaseHelper.getAllCourses(termId);
            if(termCourses.isEmpty()) {
                boolean result = databaseHelper.deleteTerm(termId);
                if (result) {
                    Toast.makeText(this, "Term deleted successfully", Toast.LENGTH_SHORT).show();
                    Intent exitIntent = new Intent(this, TermListActivity.class);
                    startActivity(exitIntent);
                } else {
                    Toast.makeText(this, "Error deleting term", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Cannot delete term with associated courses", Toast.LENGTH_SHORT).show();
            }
        });

        FloatingActionButton fabAddCourse = findViewById(R.id.fabAddCourse);
        fabAddCourse.setOnClickListener(v -> {
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("Add Course");
            builder.setMessage("Select a new or existing course.");
            builder.setPositiveButton("New", (dialogInterface, i) -> {
                Intent newIntent = new Intent(TermDetailActivity.this, AddEditCourseActivity.class);
                newIntent.putExtra("termId", termId);
                startActivity(newIntent);
            });
            builder.setNegativeButton("Existing", (dialogInterface, i) -> {
                Intent newIntent = new Intent(TermDetailActivity.this, AddExistingCourseActivity.class);
                newIntent.putExtra("termId", termId);
                startActivity(newIntent);
            });
            AlertDialog dialog = builder.create();
            dialog.show();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        Intent intent = getIntent();
        if (intent.hasExtra("termId")) {
            setTitle("Term Details");
            termId = intent.getIntExtra("termId", -1);
            loadTermData(termId); // Load existing term data
        }

        // Attempt to load a previously saved list
        courseList = databaseHelper.getAllCourses(termId);
        if(courseList.isEmpty()) {
            noCourses.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            noCourses.setVisibility(View.GONE);
            courseAdapter = new TermDetailCourseAdapter(courseList, this);
            recyclerView.setAdapter(courseAdapter);
        }
    }
    // Load term data for editing
    private void loadTermData(int termId) {
        Term term = databaseHelper.getTerm(termId);
        if (term != null) {
            termTitle.setText(term.getTitle());
            termDates.setText(term.getStart() + " - " + term.getEnd());
        }
    }

    @Override
    public void onCourseClick(Course course) {

    }
}