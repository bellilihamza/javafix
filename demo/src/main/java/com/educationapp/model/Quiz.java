package com.educationapp.model;

import java.util.ArrayList;
import java.util.List;

public class Quiz {
    private int id;
    private String title;
    private int courseId;
    private String courseTitle; // for display
    private List<Question> questions = new ArrayList<>();

    public Quiz() {}

    public Quiz(int id, String title, int courseId, String courseTitle) {
        this.id = id;
        this.title = title;
        this.courseId = courseId;
        this.courseTitle = courseTitle;
    }

    public Quiz(String title, int courseId) {
        this.title = title;
        this.courseId = courseId;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public int getCourseId() { return courseId; }
    public void setCourseId(int courseId) { this.courseId = courseId; }
    public String getCourseTitle() { return courseTitle; }
    public void setCourseTitle(String courseTitle) { this.courseTitle = courseTitle; }
    public List<Question> getQuestions() { return questions; }
    public void setQuestions(List<Question> questions) { this.questions = questions; }

    @Override
    public String toString() { return title; }
}
