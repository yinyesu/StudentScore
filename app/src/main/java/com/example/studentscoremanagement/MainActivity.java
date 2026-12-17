package com.example.studentscoremanagement;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import com.example.studentscoremanagement.data.ScoreDao;
import com.example.studentscoremanagement.util.SettingsPrefs;
import com.example.studentscoremanagement.util.Validators;

public class MainActivity extends BaseActivity {

    private TextView tvOverallAvg;
    private TextView tvPassLineHint;
    private TextView tvStudentCount;
    private TextView tvCourseCount;
    private TextView tvGradeCount;
    private ScoreDao dao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        applyInsets(R.id.root);

        dao = ScoreDao.getInstance(this);
        tvOverallAvg = findViewById(R.id.tvOverallAvg);
        tvPassLineHint = findViewById(R.id.tvPassLineHint);
        tvStudentCount = findViewById(R.id.tvStudentCount);
        tvCourseCount = findViewById(R.id.tvCourseCount);
        tvGradeCount = findViewById(R.id.tvGradeCount);

        View.OnClickListener openStudents = v -> startActivity(new Intent(this, StudentListActivity.class));
        View.OnClickListener openCourses = v -> startActivity(new Intent(this, CourseListActivity.class));
        View.OnClickListener openGrades = v -> startActivity(new Intent(this, GradeListActivity.class));
        View.OnClickListener openSettings = v -> startActivity(new Intent(this, SettingsActivity.class));

        findViewById(R.id.btnSettings).setOnClickListener(openSettings);
        findViewById(R.id.entrySettings).setOnClickListener(openSettings);
        findViewById(R.id.cardStudents).setOnClickListener(openStudents);
        findViewById(R.id.entryStudents).setOnClickListener(openStudents);
        findViewById(R.id.cardCourses).setOnClickListener(openCourses);
        findViewById(R.id.entryCourses).setOnClickListener(openCourses);
        findViewById(R.id.cardGrades).setOnClickListener(openGrades);
        findViewById(R.id.entryGrades).setOnClickListener(openGrades);
        findViewById(R.id.cardOverall).setOnClickListener(openGrades);
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshStats();
    }

    private void refreshStats() {
        int students = dao.getStudentCount();
        int courses = dao.getCourseCount();
        int grades = dao.getGradeCount();
        double average = dao.getOverallAverage();
        int passLine = SettingsPrefs.getPassLine(this);

        tvStudentCount.setText(String.valueOf(students));
        tvCourseCount.setText(String.valueOf(courses));
        tvGradeCount.setText(String.valueOf(grades));
        tvOverallAvg.setText(grades == 0 ? "—" : Validators.formatAverage(average));
        tvPassLineHint.setText("当前及格线 " + passLine + " 分 · 共 " + grades + " 条成绩");
    }
}
