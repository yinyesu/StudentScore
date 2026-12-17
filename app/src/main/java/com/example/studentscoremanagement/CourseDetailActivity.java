package com.example.studentscoremanagement;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studentscoremanagement.adapter.SimpleGradeAdapter;
import com.example.studentscoremanagement.data.ScoreDao;
import com.example.studentscoremanagement.model.Course;
import com.example.studentscoremanagement.model.CourseStats;
import com.example.studentscoremanagement.model.GradeRecord;
import com.example.studentscoremanagement.util.SettingsPrefs;
import com.example.studentscoremanagement.util.Validators;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.List;
import java.util.Locale;

/**
 * 课程详情：展示课程信息与 AVG / MAX / MIN 聚合统计、成绩名单，支持编辑、删除与录入成绩。
 */
public class CourseDetailActivity extends BaseActivity {

    public static final String EXTRA_COURSE_ID = "course_id";

    private ScoreDao dao;
    private long courseId;
    private Course course;

    private TextView tvDetailAvatar;
    private TextView tvDetailName;
    private TextView tvDetailMeta;
    private TextView tvDetailPassLine;
    private TextView tvStatAvg;
    private TextView tvStatMax;
    private TextView tvStatMin;
    private TextView tvStatPassRate;
    private TextView tvDetailGradesEmpty;

    private SimpleGradeAdapter gradeAdapter;

    private final ActivityResultLauncher<Intent> childLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK) {
                    setResult(RESULT_OK);
                    refreshData();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_course_detail);
        applyInsets(R.id.root);

        dao = ScoreDao.getInstance(this);
        courseId = getIntent().getLongExtra(EXTRA_COURSE_ID, -1L);
        if (courseId == -1L) {
            Toast.makeText(this, "缺少课程参数", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        TextView title = findViewById(R.id.tvTopTitle);
        title.setText("课程详情");
        View btnTopAction = findViewById(R.id.btnTopAction);
        btnTopAction.setVisibility(View.VISIBLE);
        ((android.widget.ImageButton) btnTopAction).setImageResource(R.drawable.ic_edit);
        btnTopAction.setOnClickListener(v -> openEdit());

        tvDetailAvatar = findViewById(R.id.tvDetailAvatar);
        tvDetailName = findViewById(R.id.tvDetailName);
        tvDetailMeta = findViewById(R.id.tvDetailMeta);
        tvDetailPassLine = findViewById(R.id.tvDetailPassLine);
        tvStatAvg = findViewById(R.id.tvStatAvg);
        tvStatMax = findViewById(R.id.tvStatMax);
        tvStatMin = findViewById(R.id.tvStatMin);
        tvStatPassRate = findViewById(R.id.tvStatPassRate);
        tvDetailGradesEmpty = findViewById(R.id.tvDetailGradesEmpty);

        RecyclerView rvGrades = findViewById(R.id.rvDetailGrades);
        rvGrades.setLayoutManager(new LinearLayoutManager(this));
        rvGrades.setItemAnimator(null);
        gradeAdapter = new SimpleGradeAdapter(true, grade -> {
            Intent intent = new Intent(this, GradeDetailActivity.class);
            intent.putExtra(GradeDetailActivity.EXTRA_GRADE_ID, grade.id);
            childLauncher.launch(intent);
        });
        rvGrades.setAdapter(gradeAdapter);

        MaterialButton btnAddGrade = findViewById(R.id.btnAddGrade);
        btnAddGrade.setOnClickListener(v -> {
            Intent intent = new Intent(this, GradeEditActivity.class);
            intent.putExtra(GradeEditActivity.EXTRA_GRADE_ID, -1L);
            intent.putExtra(GradeEditActivity.EXTRA_COURSE_ID, courseId);
            childLauncher.launch(intent);
        });

        MaterialButton btnEdit = findViewById(R.id.btnEditCourse);
        btnEdit.setOnClickListener(v -> openEdit());
        MaterialButton btnDelete = findViewById(R.id.btnDeleteCourse);
        btnDelete.setOnClickListener(v -> confirmDelete());
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshData();
    }

    private void refreshData() {
        course = dao.getCourseById(courseId);
        if (course == null) {
            Toast.makeText(this, "课程不存在或已被删除", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        int passLine = SettingsPrefs.getPassLine(this);
        CourseStats stats = dao.getCourseStats(courseId, passLine);

        tvDetailAvatar.setText(initialOf(course.name));
        tvDetailName.setText(course.name);
        tvDetailMeta.setText(course.teacher + " · " + Validators.formatScore(course.credit)
                + " 学分 · " + stats.count + " 条成绩");
        tvDetailPassLine.setText("当前及格线：" + passLine + " 分");

        boolean hasGrades = stats.count > 0;
        tvStatAvg.setText(hasGrades ? Validators.formatAverage(stats.avgScore) : "—");
        tvStatMax.setText(hasGrades ? Validators.formatScore(stats.maxScore) : "—");
        tvStatMin.setText(hasGrades ? Validators.formatScore(stats.minScore) : "—");
        tvStatMax.setTextColor(ContextCompat.getColor(this, hasGrades ? R.color.success : R.color.text_hint));
        tvStatMin.setTextColor(ContextCompat.getColor(this, hasGrades ? R.color.danger : R.color.text_hint));
        tvStatPassRate.setText(hasGrades
                ? String.format(Locale.CHINA, "%.0f%%", stats.passRate)
                : "—");

        List<GradeRecord> grades = dao.getGradesByCourse(courseId);
        gradeAdapter.setData(grades, passLine);
        tvDetailGradesEmpty.setVisibility(grades.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void openEdit() {
        Intent intent = new Intent(this, CourseEditActivity.class);
        intent.putExtra(CourseEditActivity.EXTRA_COURSE_ID, courseId);
        childLauncher.launch(intent);
    }

    private void confirmDelete() {
        if (course == null) {
            return;
        }
        int gradeCount = course.gradeCount;
        String message = "确定要删除课程「" + course.name + "」吗？"
                + (gradeCount > 0
                ? "\n\n该课程下的 " + gradeCount + " 条成绩记录将一并删除，且无法恢复。"
                : "\n\n删除后无法恢复。");
        new MaterialAlertDialogBuilder(this)
                .setTitle("删除课程")
                .setMessage(message)
                .setNegativeButton("取消", null)
                .setPositiveButton("删除", (dialog, which) -> {
                    int rows = dao.deleteCourse(courseId);
                    if (rows > 0) {
                        String msg = "已删除课程「" + course.name + "」";
                        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
                        Intent data = new Intent();
                        data.putExtra(CourseEditActivity.EXTRA_RESULT_MESSAGE, msg);
                        setResult(RESULT_OK, data);
                        finish();
                    } else {
                        Toast.makeText(this, "删除失败，请重试", Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
    }

    private String initialOf(String name) {
        if (name == null || name.trim().isEmpty()) {
            return "课";
        }
        return name.trim().substring(0, 1);
    }
}
