package com.azaidi6.studenttermtracker.model;

import androidx.databinding.ObservableArrayList;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Course {

    private int id;
    private String title;
    private String start;
    private String end;
    private CourseStatus status;
    private String notes;
    private int termId;

    public Course(int id, String title, String start, String end, CourseStatus status, String notes) {
        this.id = id;
        this.title = title;
        this.start = start;
        this.end = end;
        this.status = status;
        this.notes = notes;
    }

    public Course(int id, String title, String start, String end, CourseStatus status, String notes, int termId) {
        this.id = id;
        this.title = title;
        this.start = start;
        this.end = end;
        this.status = status;
        this.notes = notes;
        this.termId = termId;
    }
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getStart() {
        return start;
    }

    public void setStart(String start) {
        this.start = start;
    }

    public String getEnd() {
        return end;
    }

    public void setEnd(String end) {
        this.end = end;
    }

    public CourseStatus getStatus() {
        return status;
    }

    public void setStatus(CourseStatus status) {
        this.status = status;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public int getTermId() {
        return termId;
    }

    public void setTermId(int termId) {
        this.termId = termId;
    }

}
