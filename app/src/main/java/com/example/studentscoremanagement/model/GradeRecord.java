package com.example.studentscoremanagement.model;

public class GradeRecord {
    public long id;
    public long studentId;
    public long courseId;
    public String studentNo;
    public String studentName;
    public String courseName;
    public String teacher;
    public double credit;
    public double score;
    public String semester;

    public boolean isPass(int passLine) {
        return score >= passLine;
    }
}
