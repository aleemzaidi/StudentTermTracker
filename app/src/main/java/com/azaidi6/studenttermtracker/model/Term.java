package com.azaidi6.studenttermtracker.model;

import androidx.databinding.ObservableArrayList;
import java.time.LocalDateTime;

public class Term {

    private int id;
    private String title;
    private String start;
    private String end;

    public Term(int id, String title, String startDate, String endDate) {
        this.id = id;
        this.title = title;
        this.start = startDate;
        this.end = endDate;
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

}
