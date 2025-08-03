package com.azaidi6.studenttermtracker.activities;

import android.annotation.SuppressLint;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.azaidi6.studenttermtracker.MainActivity;
import com.azaidi6.studenttermtracker.R;
import com.azaidi6.studenttermtracker.helper.AlarmHelper;
import com.azaidi6.studenttermtracker.helper.DatabaseHelper;
import com.azaidi6.studenttermtracker.model.Course;
import com.azaidi6.studenttermtracker.model.CourseStatus;
import com.azaidi6.studenttermtracker.model.Term;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Objects;

public class AddEditCourseActivity extends AppCompatActivity {

    private EditText editTextCourseTitle;
    private EditText editTextStartDate;
    private EditText editTextEndDate;
    private Spinner courseStatusSpinner;
    private EditText editNotes;
    private CheckBox setAlarms;
    private Button buttonSave, buttonCancel;
    private Toolbar toolbar;
    private ImageView homeButton;

    private DatabaseHelper databaseHelper;

    private int courseId = -1; // Default to -1, means we are adding a new term

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_course);

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        homeButton = findViewById(R.id.imageViewHome);
        homeButton.setOnClickListener(v -> startActivity(new Intent(getApplicationContext(), MainActivity.class)));

        // Initialize UI elements
        editTextCourseTitle = findViewById(R.id.editTextCourseTitle);
        editTextStartDate = findViewById(R.id.editTextStartDate);
        editTextEndDate = findViewById(R.id.editTextEndDate);
        courseStatusSpinner = findViewById(R.id.courseStatusSpinner);
        editNotes = findViewById(R.id.editTextNotes);
        setAlarms = findViewById(R.id.setAlert);
        buttonSave = findViewById(R.id.buttonSave);
        buttonCancel = findViewById(R.id.buttonCancel);

        databaseHelper = new DatabaseHelper(this);

        // Check if we are editing an existing term or adding a new one
        Intent intent = getIntent();
        if (intent.hasExtra("courseId")) {
            setTitle("Edit Course");
            courseId = intent.getIntExtra("courseId", -1);
            loadCourseData(courseId); // Load existing term data
        } else {
            setTitle("Add New Course");
        }

        // Handle Save button click
        buttonSave.setOnClickListener(v -> saveCourse());

        // Handle Cancel button click
        buttonCancel.setOnClickListener(v -> {
            finish(); // Close the activity without saving
        });
    }

    // Load term data for editing
    private void loadCourseData(int courseId) {
        Course course = databaseHelper.getCourse(courseId);
        if (course != null) {
            editTextCourseTitle.setText(course.getTitle());
            editTextStartDate.setText(course.getStart());
            editTextEndDate.setText(course.getEnd());
            ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this, R.array.courseStatus, android.R.layout.simple_spinner_item);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            editNotes.setText(course.getNotes());
            courseStatusSpinner.setAdapter(adapter);
            if(course.getStatus() != null) {
                int location = adapter.getPosition(course.getStatus().getValue());
                courseStatusSpinner.setSelection(location);
            }
        }
    }

    // Save or update term in the database
    private void saveCourse() {
        String title = editTextCourseTitle.getText().toString().trim();
        String startDate = editTextStartDate.getText().toString().trim();
        String endDate = editTextEndDate.getText().toString().trim();
        CourseStatus status = CourseStatus.fromString(courseStatusSpinner.getSelectedItem().toString());
        String notes = editNotes.getText().toString();
        Date sdate = null;
        Date edate = null;

        if (title.isEmpty() || startDate.isEmpty() || endDate.isEmpty() || status.getValue().isEmpty()) {
            Toast.makeText(this, "Please fill out all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        SimpleDateFormat dateFormat = new SimpleDateFormat("MM/dd/yyyy");

        try {
            sdate = dateFormat.parse(startDate);
        } catch (ParseException e) {
            Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            edate = dateFormat.parse(endDate);
        } catch (ParseException e) {
            Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent = getIntent();
        if(intent.hasExtra("termId")) {
            int termId = intent.getIntExtra("termId", -1);

            if (courseId == -1) {
                // Add new term
                long result = databaseHelper.addCourse(title, startDate, endDate, status, notes, termId);
                if (result != -1) {
                    Toast.makeText(this, "Course added successfully", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Error adding course", Toast.LENGTH_SHORT).show();
                }
            } else {
                // Update existing course to remove term
                boolean result = databaseHelper.updateCourse(courseId, title, startDate, endDate, status, notes, termId);
                if (result) {
                    Toast.makeText(this, "Course updated successfully", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Error updating course", Toast.LENGTH_SHORT).show();
                }
            }
        } else {
            if (courseId == -1) {
                // Add new term
                long result = databaseHelper.addCourse(title, startDate, endDate, status, notes);
                if (result != -1) {
                    Toast.makeText(this, "Course added successfully", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Error adding course", Toast.LENGTH_SHORT).show();
                }
            } else {
                // Update existing term
                boolean result = databaseHelper.updateCourse(courseId, title, startDate, endDate, status, notes);
                if (result) {
                    Toast.makeText(this, "Course updated successfully", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Error updating course", Toast.LENGTH_SHORT).show();
                }
            }
        }

        if(setAlarms.isChecked()) {
            AlarmHelper am = new AlarmHelper();

            am.setAlarm(this,
                    sdate,
                    "Course " + title + " starts today!",
                    Integer.parseInt(String.valueOf(101) + String.valueOf(courseId)));
            Log.d("ALARM_MANAGER", "Alarm for " + title + " start set for " + sdate.toString());

            am.setAlarm(this,
                    edate,
                    "Course " + title + " ends today!",
                    Integer.parseInt(String.valueOf(102) + String.valueOf(courseId)));
            Log.d("ALARM_MANAGER", "Alarm for " + title + " end set for " + edate.toString());
        }
        finish(); // Close the activity and go back
    }
}
