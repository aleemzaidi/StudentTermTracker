package com.azaidi6.studenttermtracker.activities;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.azaidi6.studenttermtracker.MainActivity;
import com.azaidi6.studenttermtracker.R;
import com.azaidi6.studenttermtracker.adapters.TermAdapter;
import com.azaidi6.studenttermtracker.helper.DatabaseHelper;
import com.azaidi6.studenttermtracker.model.Term;

public class AddEditTermActivity extends AppCompatActivity {

    private EditText editTextTermTitle;
    private EditText editTextStartDate;
    private EditText editTextEndDate;
    private Button buttonSave, buttonCancel;
    private Toolbar toolbar;
    private ImageView homeButton;

    private DatabaseHelper databaseHelper;

    private int termId = -1; // Default to -1, means we are adding a new term

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_term);

        // Initialize UI elements
        editTextTermTitle = findViewById(R.id.editTextTermTitle);
        editTextStartDate = findViewById(R.id.editTextStartDate);
        editTextEndDate = findViewById(R.id.editTextEndDate);
        buttonSave = findViewById(R.id.buttonSave);
        buttonCancel = findViewById(R.id.buttonCancel);
        toolbar = findViewById(R.id.toolbar);
        homeButton = findViewById(R.id.imageViewHome);
        homeButton.setOnClickListener(v -> startActivity(new Intent(getApplicationContext(), MainActivity.class)));

        databaseHelper = new DatabaseHelper(this);

        // Check if we are editing an existing term or adding a new one
        Intent intent = getIntent();
        if (intent.hasExtra("termId")) {
            setTitle("Edit Term");
            toolbar.setSubtitle("Edit Term");
            termId = intent.getIntExtra("termId", -1);
            loadTermData(termId); // Load existing term data
        } else {
            setTitle("Add New Term");
            toolbar.setSubtitle("Add New Term");
        }

        // Handle Save button click
        buttonSave.setOnClickListener(v -> saveTerm());

        // Handle Cancel button click
        buttonCancel.setOnClickListener(v -> {
            finish(); // Close the activity without saving
        });
    }

    // Load term data for editing
    private void loadTermData(int termId) {
        Term term = databaseHelper.getTerm(termId);
        if (term != null) {
            editTextTermTitle.setText(term.getTitle());
            editTextStartDate.setText(term.getStart());
            editTextEndDate.setText(term.getEnd());
        }
    }

    // Save or update term in the database
    private void saveTerm() {
        String title = editTextTermTitle.getText().toString().trim();
        String startDate = editTextStartDate.getText().toString().trim();
        String endDate = editTextEndDate.getText().toString().trim();

        if (title.isEmpty() || startDate.isEmpty() || endDate.isEmpty()) {
            Toast.makeText(this, "Please fill out all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (termId == -1) {
            // Add new term
            long result = databaseHelper.addTerm(title, startDate, endDate);
            if (result != -1) {
                Toast.makeText(this, "Term added successfully", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Error adding term", Toast.LENGTH_SHORT).show();
            }
        } else {
            // Update existing term
            boolean result = databaseHelper.updateTerm(termId, title, startDate, endDate);
            if (result) {
                Toast.makeText(this, "Term updated successfully", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Error updating term", Toast.LENGTH_SHORT).show();
            }
        }

        finish(); // Close the activity and go back
    }
}
