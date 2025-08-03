package com.azaidi6.studenttermtracker.activities;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.azaidi6.studenttermtracker.MainActivity;
import com.azaidi6.studenttermtracker.R;
import com.azaidi6.studenttermtracker.helper.DatabaseHelper;
import com.azaidi6.studenttermtracker.model.Assessment;
import com.azaidi6.studenttermtracker.model.AssessmentType;
import com.azaidi6.studenttermtracker.model.Instructor;

public class AddEditInstructorActivity extends AppCompatActivity {

    private EditText editTextInstructorName;
    private EditText editTextInstructorEmail;
    private EditText editTextInstructorNumber;
    private Button buttonSave, buttonCancel;
    private Toolbar toolbar;
    private ImageView homeButton;

    private DatabaseHelper databaseHelper;

    private int instructorId = -1; // Default to -1, means we are adding a new term

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_instructor);

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        homeButton = findViewById(R.id.imageViewHome);
        homeButton.setOnClickListener(v -> startActivity(new Intent(getApplicationContext(), MainActivity.class)));

        // Initialize UI elements
        editTextInstructorName = findViewById(R.id.editTextInstructorName);
        editTextInstructorEmail = findViewById(R.id.editTextInstructorEmail);
        editTextInstructorNumber = findViewById(R.id.editTextInstructorNumber);
        buttonSave = findViewById(R.id.buttonSave);
        buttonCancel = findViewById(R.id.buttonCancel);

        databaseHelper = new DatabaseHelper(this);

        // Check if we are editing an existing instructor or adding a new one
        Intent intent = getIntent();
        if (intent.hasExtra("instructorId")) {
            setTitle("Edit Instructor");
            instructorId = intent.getIntExtra("instructorId", -1);
            loadInstructorData(instructorId); // Load existing instructor data
        } else {
            setTitle("Add New Instructor");
        }

        // Handle Save button click
        buttonSave.setOnClickListener(v -> saveAssessment());

        // Handle Cancel button click
        buttonCancel.setOnClickListener(v -> {
            finish(); // Close the activity without saving
        });
    }

    // Load term data for editing
    private void loadInstructorData(int instructorId) {
        Instructor instructor = databaseHelper.getInstructor(instructorId);
        if (instructor != null) {
            editTextInstructorName.setText(instructor.getName());
            editTextInstructorEmail.setText(instructor.getEmail());
            editTextInstructorNumber.setText(instructor.getPhone());
        }
    }

    // Save or update term in the database
    private void saveAssessment() {
        String name = editTextInstructorName.getText().toString().trim();
        String email = editTextInstructorEmail.getText().toString().trim();
        String phone = editTextInstructorNumber.getText().toString().trim();

        if (name.isEmpty() || email.isEmpty() || phone.isEmpty()) {
            Toast.makeText(this, "Please fill out all fields", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = getIntent();
        if(intent.hasExtra("courseId")) {
            int courseId = intent.getIntExtra("courseId", -1);
            if (instructorId == -1) {
                // Add new instructor
                long result = databaseHelper.addInstructor(name, email, phone, courseId);
                if (result != -1) {
                    Toast.makeText(this, "Instructor added successfully", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Error adding instructor", Toast.LENGTH_SHORT).show();
                }
            } else {
                // Update existing instructor with course
                boolean result = databaseHelper.updateInstructor(instructorId, name, email, phone, courseId);
                if (result) {
                    Toast.makeText(this, "Instructor updated successfully", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Error updating instructor", Toast.LENGTH_SHORT).show();
                }
            }
        } else {
            if (instructorId == -1) {
                // Add new term
                long result = databaseHelper.addInstructor(name, email, phone);
                if (result != -1) {
                    Toast.makeText(this, "Instructor added successfully", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Error adding instructor", Toast.LENGTH_SHORT).show();
                }
            } else {
                // Update existing instructor
                boolean result = databaseHelper.updateInstructor(instructorId, name, email, phone);
                if (result) {
                    Toast.makeText(this, "Instructor updated successfully", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Error updating instructor", Toast.LENGTH_SHORT).show();
                }
            }
        }

        finish(); // Close the activity and go back
    }
}
