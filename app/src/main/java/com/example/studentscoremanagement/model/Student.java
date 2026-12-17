package com.example.studentscoremanagement.model;

public class Student {
    public long id;
    public String studentNo;
    public String name;
    public String major;
    public int gradeCount;
    public double avgScore;

    public Student(long id, String studentNo, String name, String major, int gradeCount, double avgScore) {
        this.id = id;
        this.studentNo = studentNo;
        this.name = name;
        this.major = major;
        this.gradeCount = gradeCount;
        this.avgScore = avgScore;
    }
}
