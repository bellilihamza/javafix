package com.educationapp.model;

public class QuizResult {
    private int id;
    private int quizId;
    private int studentId;
    private int score;
    private int total;

    public QuizResult() {}

    public QuizResult(int quizId, int studentId, int score, int total) {
        this.quizId = quizId;
        this.studentId = studentId;
        this.score = score;
        this.total = total;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getQuizId() { return quizId; }
    public void setQuizId(int quizId) { this.quizId = quizId; }
    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }
    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }
    public int getTotal() { return total; }
    public void setTotal(int total) { this.total = total; }
}
