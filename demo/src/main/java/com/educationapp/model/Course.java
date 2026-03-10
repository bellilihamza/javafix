package com.educationapp.model;

public class Course {
    private int id;
    private String title;
    private String description;
    private String teacher;

    public Course() {}

    public Course(int id, String title, String description, String teacher) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.teacher = teacher;
    }

    public Course(String title, String description, String teacher) {
        this.title = title;
        this.description = description;
        this.teacher = teacher;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getTeacher() { return teacher; }
    public void setTeacher(String teacher) { this.teacher = teacher; }

    @Override
    public String toString() {
        return "Course{id=" + id + ", title='" + title + "', teacher='" + teacher + "'}";
    }
}
