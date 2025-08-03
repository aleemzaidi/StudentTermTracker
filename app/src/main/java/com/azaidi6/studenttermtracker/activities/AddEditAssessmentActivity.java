package com.azaidi6.studenttermtracker.activities;

import android.annotation.SuppressLint;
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
import com.azaidi6.studenttermtracker.model.Assessment;
import com.azaidi6.studenttermtracker.model.AssessmentType;
import com.azaidi6.studenttermtracker.model.Course;
import com.azaidi6.studenttermtracker.model.CourseStatus;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class AddEditAssessmentActivity extends AppCompatActivity {

    private EditText editTextAssessmentTitle;
    private EditText editTextStartDate;
    private EditText editTextEndDate;
    private CheckBox setAlarms;
    private Spinner assessmentTypeSpinner;
    private Button buttonSave, buttonCancel;
    private Toolbar toolbar;
    private ImageView homeButton;

    private DatabaseHelper databaseHelper;

    private int assessmentId = -1; // Default to -1, means we are adding a new term

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_assessment);

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        homeButton = findViewById(R.id.imageViewHome);
        homeButton.setOnClickListener(v -> startActivity(new Intent(getApplicationContext(), MainActivity.class)));

        // Initialize UI elements
        editTextAssessmentTitle = findViewById(R.id.editTextAssessmentTitle);
        editTextStartDate = findViewById(R.id.editTextStartDate);
        editTextEndDate = findViewById(R.id.editTextEndDate);
        setAlarms = findViewById(R.id.setAlert);
        assessmentTypeSpinner = findViewById(R.id.assessmentTypeSpinner);
        buttonSave = findViewById(R.id.buttonSave);
        buttonCancel = findViewById(R.id.buttonCancel);

        databaseHelper = new DatabaseHelper(this);

        // Check if we are editing an existing term or adding a new one
        Intent intent = getIntent();
        if (intent.hasExtra("assessmentId")) {
            setTitle("Edit Assessment");
            assessmentId = intent.getIntExtra("assessmentId", -1);
            loadAssessmentData(assessmentId); // Load existing term data
        } else {
            setTitle("Add New Assessment");
        }

        // Handle Save button click
        buttonSave.setOnClickListener(v -> saveAssessment());

        // Handle Cancel button click
        buttonCancel.setOnClickListener(v -> {
            finish(); // Close the activity without saving
        });
    }

    // Load term data for editing
    private void loadAssessmentData(int assessmentId) {
        Assessment assessment = databaseHelper.getAssessment(assessmentId);
        if (assessment != null) {
            editTextAssessmentTitle.setText(assessment.getTitle());
            editTextStartDate.setText(assessment.getStartDate());
            editTextEndDate.setText(assessment.getEndDate());
            ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this, R.array.assessmentType, android.R.layout.simple_spinner_item);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            assessmentTypeSpinner.setAdapter(adapter);
            if(assessment.getType() != null) {
                int location = adapter.getPosition(assessment.getType().getType());
                assessmentTypeSpinner.setSelection(location);
            }
        }
    }

    // Save or update term in the database
    private void saveAssessment() {
        String title = editTextAssessmentTitle.getText().toString().trim();
        String startDate = editTextStartDate.getText().toString().trim();
        String endDate = editTextEndDate.getText().toString().trim();
        AssessmentType type = AssessmentType.fromString(assessmentTypeSpinner.getSelectedItem().toString());
        Date sdate = null;
        Date edate = null;

        if (title.isEmpty() || startDate.isEmpty() || type.getType().isEmpty() || endDate.isEmpty()) {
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
        if(intent.hasExtra("courseId")) {
            int courseId = intent.getIntExtra("courseId", -1);
            if (assessmentId == -1) {
                // Add new term
                long result = databaseHelper.addAssessment(title, startDate, endDate, type, courseId);
                if (result != -1) {
                    Toast.makeText(this, "Assessment added successfully", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Error adding assessment", Toast.LENGTH_SHORT).show();
                }
            } else {
                // Update existing course to remove term
                boolean result = databaseHelper.updateAssessment(assessmentId, title, startDate, endDate, type, courseId);
                if (result) {
                    Toast.makeText(this, "Assessment updated successfully", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Error updating assessment", Toast.LENGTH_SHORT).show();
                }
            }
        } else {
            if (assessmentId == -1) {
                // Add new term
                long result = databaseHelper.addAssessment(title, startDate, endDate, type);
                if (result != -1) {
                    Toast.makeText(this, "Assessment added successfully", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Error adding assessment", Toast.LENGTH_SHORT).show();
                }
            } else {
                // Update existing course to remove term
                boolean result = databaseHelper.updateAssessment(assessmentId, title, startDate, endDate, type);
                if (result) {
                    Toast.makeText(this, "Assessment updated successfully", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Error updating assessment", Toast.LENGTH_SHORT).show();
                }
            }
        }

        if(setAlarms.isChecked()) {
            AlarmHelper am = new AlarmHelper();
            am.setAlarm(this,
                    sdate,
                    "Assessment: " + title + " starts today!",
                    Integer.parseInt(String.valueOf(103) + String.valueOf(assessmentId)));
            Log.d("ALARM_MANAGER", "Alarm for " + title + " due set.");

            am.setAlarm(this,
                    edate,
                    "Assessment: " + title + " ends today!",
                    Integer.parseInt(String.valueOf(104) + String.valueOf(assessmentId)));
            Log.d("ALARM_MANAGER", "Alarm for " + title + " due set.");
        }

        finish(); // Close the activity and go back
    }
}
