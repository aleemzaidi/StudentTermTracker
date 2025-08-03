package com.azaidi6.studenttermtracker.model;

public class Instructor {

    private int id;
    private String name;
    private String phone;
    private String email;
    private int courseId;

    public Instructor(int id, String name, String email, String phone) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.email = email;
    }

    public Instructor(int id, String name, String email, String phone, int courseId) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.courseId = courseId;
    }

    public int getId() {
        return id;
    }

    public void setTitle(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public int getCourseId() { return courseId; }

    public void setCourseId(int courseId) { this.courseId = courseId; }

}
