package com.azaidi6.studenttermtracker.activities;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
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
import com.azaidi6.studenttermtracker.adapters.CourseDetailAssessmentAdapter;
import com.azaidi6.studenttermtracker.adapters.CourseDetailInstructorAdapter;
import com.azaidi6.studenttermtracker.adapters.TermDetailCourseAdapter;
import com.azaidi6.studenttermtracker.helper.DatabaseHelper;
import com.azaidi6.studenttermtracker.model.Assessment;
import com.azaidi6.studenttermtracker.model.Course;
import com.azaidi6.studenttermtracker.model.Instructor;
import com.azaidi6.studenttermtracker.model.Term;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;
import java.util.Objects;

public class CourseDetailActivity extends AppCompatActivity implements CourseDetailAssessmentAdapter.OnAssessmentClickListener, CourseDetailInstructorAdapter.OnInstructorClickListener {
    RecyclerView recyclerViewAssessments;
    RecyclerView recyclerViewInstructors;
    private CourseDetailAssessmentAdapter assessmentAdapter;
    private CourseDetailInstructorAdapter instructorAdapter;
    private TextView courseTitle;
    private TextView courseDates;
    private TextView courseStatus;
    private TextView courseNotes;
    private TextView noAssessments;
    private TextView noInstructors;
    private Toolbar toolbar;
    private ImageView homeButton;
    int courseId;
    DatabaseHelper databaseHelper;
    List<Assessment> assessmentList;
    List<Instructor> instructorList;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.course_detail_activity);

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> startActivity(new Intent(getApplicationContext(),CourseListActivity.class)));
        Objects.requireNonNull(getSupportActionBar()).setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowHomeEnabled(true);
        homeButton = findViewById(R.id.imageViewHome);
        homeButton.setOnClickListener(v -> startActivity(new Intent(getApplicationContext(), MainActivity.class)));

        databaseHelper = new DatabaseHelper(this);
        courseTitle = findViewById(R.id.textViewCourseTitle);
        courseDates = findViewById(R.id.textViewCourseDates);
        courseStatus = findViewById(R.id.textViewCourseStatus);
        courseNotes = findViewById(R.id.textViewNotes);
        noAssessments = findViewById(R.id.textViewNoAssessments);
        noInstructors = findViewById(R.id.textViewNoMentors);
        recyclerViewAssessments = findViewById(R.id.recyclerViewAssessments);
        recyclerViewAssessments.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewInstructors = findViewById(R.id.recyclerViewInstructors);
        recyclerViewInstructors.setLayoutManager(new LinearLayoutManager(this));

        // get details of term selected
        Intent intent = getIntent();
        if (intent.hasExtra("courseId")) {
            setTitle("Course Details");
            courseId = intent.getIntExtra("courseId", -1);
            loadCourseData(courseId); // Load existing term data
        }

        Log.d("INFO", "Course ID is " + courseId);
        assessmentList = databaseHelper.getAllAssessments(courseId);
        instructorList = databaseHelper.getAllInstructors(courseId);
        if(assessmentList.isEmpty()) {
            noAssessments.setVisibility(View.VISIBLE);
            recyclerViewAssessments.setVisibility(View.GONE);
        } else {
            recyclerViewAssessments.setVisibility(View.VISIBLE);
            noAssessments.setVisibility(View.GONE);
            assessmentAdapter = new CourseDetailAssessmentAdapter(assessmentList, this);
            recyclerViewAssessments.setAdapter(assessmentAdapter);
        }
        if(instructorList.isEmpty()) {
            noInstructors.setVisibility(View.VISIBLE);
            recyclerViewInstructors.setVisibility(View.GONE);
        } else {
            recyclerViewInstructors.setVisibility(View.VISIBLE);
            noInstructors.setVisibility(View.GONE);
            instructorAdapter = new CourseDetailInstructorAdapter(instructorList, this);
            recyclerViewInstructors.setAdapter(instructorAdapter);
        }


        ImageButton editButton = findViewById(R.id.editCourseButton);
        editButton.setOnClickListener(v -> {
                Intent editIntent = new Intent(this, AddEditCourseActivity.class);
                editIntent.putExtra("courseId", courseId);
                startActivity(editIntent);
        });

        ImageButton deleteButton = findViewById(R.id.deleteCourseButton);
        deleteButton.setOnClickListener(v -> {
            boolean result = databaseHelper.deleteTerm(courseId);
            if (result) {
                Toast.makeText(this, "Course deleted successfully", Toast.LENGTH_SHORT).show();
                Intent exitIntent = new Intent(this, CourseListActivity.class);
                startActivity(exitIntent);
            } else {
                Toast.makeText(this, "Error deleting course", Toast.LENGTH_SHORT).show();
            }
        });

        FloatingActionButton fabShareNotes = findViewById(R.id.fabShareNotes);
        fabShareNotes.setOnClickListener(v -> { shareTextOnly(courseNotes.getText().toString()); });

        FloatingActionButton fabAddAssessmentMentor = findViewById(R.id.fabAddAssessmentInstructor);
        fabAddAssessmentMentor.setOnClickListener(v -> {
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("Add Assessment or Instructor");
            builder.setMessage("Select assessment or instructor.");
            builder.setPositiveButton("Assessment", (dialogInterface, i) -> {
                AlertDialog.Builder assessmentbuilder = new AlertDialog.Builder(this);
                assessmentbuilder.setTitle("Add New or Existing");
                assessmentbuilder.setMessage("Select a new or existing assessment.");
                assessmentbuilder.setPositiveButton("New", (assessmentDialogInterface, j) -> {
                    Intent newIntent = new Intent(CourseDetailActivity.this, AddEditAssessmentActivity.class);
                    newIntent.putExtra("courseId", courseId);
                    startActivity(newIntent);
                });
                assessmentbuilder.setNegativeButton("Existing", (assessmentDialogInterface, j) -> {
                    Intent newIntent = new Intent(CourseDetailActivity.this, AddExistingAssessmentActivity.class);
                    newIntent.putExtra("courseId", courseId);
                    startActivity(newIntent);
                });
                AlertDialog dialog = assessmentbuilder.create();
                dialog.show();
            });
            builder.setNegativeButton("Instructor", (dialogInterface, i) -> {
                AlertDialog.Builder instructorbuilder = new AlertDialog.Builder(this);
                instructorbuilder.setTitle("Add New or Existing");
                instructorbuilder.setMessage("Select a new or existing assessment.");
                instructorbuilder.setPositiveButton("New", (instructorDialogInterface, j) -> {
                    Intent newIntent = new Intent(CourseDetailActivity.this, AddEditInstructorActivity.class);
                    newIntent.putExtra("courseId", courseId);
                    startActivity(newIntent);
                });
                instructorbuilder.setNegativeButton("Existing", (instructorDialogInterface, j) -> {
                    Intent newIntent = new Intent(CourseDetailActivity.this, AddExistingInstructorActivity.class);
                    newIntent.putExtra("courseId", courseId);
                    startActivity(newIntent);
                });
                AlertDialog dialog = instructorbuilder.create();
                dialog.show();
            });
            AlertDialog dialog = builder.create();
            dialog.show();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        // get details of course selected
        Intent intent = getIntent();
        if (intent.hasExtra("courseId")) {
            setTitle("Course Details");
            courseId = intent.getIntExtra("courseId", -1);
            loadCourseData(courseId); // Load existing term data
        }

        // Attempt to load a previously saved list
        assessmentList = databaseHelper.getAllAssessments(courseId);
        instructorList = databaseHelper.getAllInstructors(courseId);
        if(assessmentList.isEmpty()) {
            noAssessments.setVisibility(View.VISIBLE);
            recyclerViewAssessments.setVisibility(View.GONE);
        } else {
            recyclerViewAssessments.setVisibility(View.VISIBLE);
            noAssessments.setVisibility(View.GONE);
            assessmentAdapter = new CourseDetailAssessmentAdapter(assessmentList, this);
            recyclerViewAssessments.setAdapter(assessmentAdapter);
        }
        if(instructorList.isEmpty()) {
            noInstructors.setVisibility(View.VISIBLE);
            recyclerViewInstructors.setVisibility(View.GONE);
        } else {
            recyclerViewInstructors.setVisibility(View.VISIBLE);
            noInstructors.setVisibility(View.GONE);
            instructorAdapter = new CourseDetailInstructorAdapter(instructorList, this);
            recyclerViewInstructors.setAdapter(instructorAdapter);
        }
    }
    // Load term data for editing
    private void loadCourseData(int courseId) {
        Course course = databaseHelper.getCourse(courseId);
        if (course != null) {
            courseTitle.setText(course.getTitle());
            courseDates.setText(course.getStart() + " - " + course.getEnd());
            courseStatus.setText(course.getStatus().getValue());
            courseNotes.setText(course.getNotes());
        }
    }

    @Override
    public void onAssessmentClick(Assessment assessment) {

    }

    @Override
    public void onInstructorClick(Instructor instructor) {

    }

    private void shareTextOnly(String title) {
        String sharebody = title;

        // The value which we will sending through data via
        // other applications is defined
        // via the Intent.ACTION_SEND
        Intent intent = new Intent(Intent.ACTION_SEND);

        // setting type of data shared as text
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_SUBJECT, "Subject Here");

        // Adding the text to share using putExtra
        intent.putExtra(Intent.EXTRA_TEXT, sharebody);
        startActivity(Intent.createChooser(intent, "Share Via"));
    }

}