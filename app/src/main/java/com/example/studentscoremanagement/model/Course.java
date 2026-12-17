package com.example.studentscoremanagement.model;

public class Course {
    public long id;
    public String name;
    public String teacher;
    public double credit;
    public int gradeCount;
    public double avgScore;

    public Course(long id, String name, String teacher, double credit, int gradeCount, double avgScore) {
        this.id = id;
        this.name = name;
        this.teacher = teacher;
        this.credit = credit;
        this.gradeCount = gradeCount;
        this.avgScore = avgScore;
    }
}
