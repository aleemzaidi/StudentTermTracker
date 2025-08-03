package com.azaidi6.studenttermtracker;

import android.annotation.SuppressLint;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import com.azaidi6.studenttermtracker.activities.AssessmentListActivity;
import com.azaidi6.studenttermtracker.activities.CourseListActivity;
import com.azaidi6.studenttermtracker.activities.InstructorListActivity;
import com.azaidi6.studenttermtracker.activities.TermListActivity;
import com.azaidi6.studenttermtracker.adapters.MenuAdapter;
import com.azaidi6.studenttermtracker.helper.AlarmHelper;
import com.azaidi6.studenttermtracker.helper.BroadcastReceiver;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

public class MainActivity extends AppCompatActivity implements MenuAdapter.OnMenuItemClickListener {
    RecyclerView recyclerView;
    private MenuAdapter menuAdapter;
    private Toolbar toolbar;
    private Button alarmTest;
    String[] items = new String[] {"Terms", "Courses", "Assessments", "Instructors"};
    List<String> menuItems = new ArrayList<>();


    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        Collections.addAll(menuItems, items);

        toolbar = findViewById(R.id.toolbar);
        alarmTest = findViewById(R.id.alarmTestButton);
        setSupportActionBar(toolbar);
        setTitle("Main Menu");

        recyclerView = findViewById(R.id.recyclerViewMenu);
        recyclerView.setLayoutManager(new StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL));

        menuAdapter = new MenuAdapter(menuItems,this, this);
        recyclerView.setAdapter(menuAdapter);

        alarmTest.setOnClickListener(v -> {
            Toast.makeText(this, "Test Alarm clicked. Notification will display in 5 seconds", Toast.LENGTH_SHORT).show();
            testAlarm();
        });

    }

    private void testAlarm() {
        AlarmHelper ah = new AlarmHelper();
        ah.setAlarm(this, new Date(System.currentTimeMillis() + (5*1000)), "Testing Alarm", 13);

//        Intent intent = new Intent(this, AlarmHelper.class);
//        intent.putExtra("msg", "Testing Alarm");
//        intent.putExtra("id", 13);
//        PendingIntent pendingIntent = PendingIntent.getBroadcast(
//                this,
//                123,
//                intent,
//                PendingIntent.FLAG_IMMUTABLE
//        );
//
//        AlarmManager alarmManager = (AlarmManager) getSystemService(ALARM_SERVICE);
//        alarmManager.setExactAndAllowWhileIdle(
//                AlarmManager.RTC_WAKEUP,
//                System.currentTimeMillis() + (5*1000),
//                pendingIntent
//
//        );
    }

    @Override
    public void onMenuItemClicked(String menuItem) {
        Intent intent = null;
        switch(menuItem) {
            case "Terms": intent = new Intent(MainActivity.this, TermListActivity.class);
                break;
            case "Courses": intent = new Intent(MainActivity.this, CourseListActivity.class);
                break;
            case "Assessments": intent = new Intent(MainActivity.this, AssessmentListActivity.class);
                break;
            case "Instructors": intent = new Intent(MainActivity.this, InstructorListActivity.class);
                break;
        }

        startActivity(intent);
    }

}