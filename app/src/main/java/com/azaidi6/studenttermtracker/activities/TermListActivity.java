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
import com.azaidi6.studenttermtracker.adapters.TermAdapter;
import com.azaidi6.studenttermtracker.helper.DatabaseHelper;
import com.azaidi6.studenttermtracker.model.Term;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;
import java.util.Objects;

public class TermListActivity extends AppCompatActivity implements TermAdapter.OnTermClickListener {
    RecyclerView recyclerView;
    private TermAdapter termAdapter;
    private Toolbar toolbar;
    private ImageView homeButton;
    DatabaseHelper databaseHelper;
    List<Term> termList;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.term_list_activity);

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> startActivity(new Intent(getApplicationContext(), MainActivity.class)));
        Objects.requireNonNull(getSupportActionBar()).setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowHomeEnabled(true);
        homeButton = findViewById(R.id.imageViewHome);
        homeButton.setOnClickListener(v -> startActivity(new Intent(getApplicationContext(), MainActivity.class)));

        databaseHelper = new DatabaseHelper(this);
        recyclerView = findViewById(R.id.recyclerViewTerms);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        termList = databaseHelper.getAllTerms();
        termAdapter = new TermAdapter(termList, this);
        recyclerView.setAdapter(termAdapter);

        FloatingActionButton fabAddTerm = findViewById(R.id.fabAddTerm);
        fabAddTerm.setOnClickListener(v -> {
            Intent intent = new Intent(TermListActivity.this, AddEditTermActivity.class);
            startActivity(intent);
        });
    }

    @Override
    public void onTermClick(Term term) {
        Intent intent = new Intent(TermListActivity.this, TermDetailActivity.class);
        intent.putExtra("termId", term.getId());
        startActivity(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();

        // Attempt to load a previously saved list
        termList = databaseHelper.getAllTerms();
        termAdapter = new TermAdapter(termList, this);
        recyclerView.setAdapter(termAdapter);
    }
}