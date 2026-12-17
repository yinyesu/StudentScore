package com.example.studentscoremanagement;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studentscoremanagement.adapter.SimpleGradeAdapter;
import com.example.studentscoremanagement.data.ScoreDao;
import com.example.studentscoremanagement.model.GradeRecord;
import com.example.studentscoremanagement.model.Student;
import com.example.studentscoremanagement.model.StudentStats;
import com.example.studentscoremanagement.util.SettingsPrefs;
import com.example.studentscoremanagement.util.Validators;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.List;
import java.util.Locale;

/**
 * 学生详情：展示基本信息、AVG 聚合统计、成绩明细，并可编辑、删除（AlertDialog 确认）、添加成绩。
 */
public class StudentDetailActivity extends BaseActivity {

    public static final String EXTRA_STUDENT_ID = "student_id";

    private ScoreDao dao;
    private long studentId;
    private Student student;

    private TextView tvDetailAvatar;
    private TextView tvDetailName;
    private TextView tvDetailMeta;
    private TextView tvDetailPassLine;
    private TextView tvStatAvg;
    private TextView tvStatCount;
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
        setContentView(R.layout.activity_student_detail);
        applyInsets(R.id.root);

        dao = ScoreDao.getInstance(this);
        studentId = getIntent().getLongExtra(EXTRA_STUDENT_ID, -1L);
        if (studentId == -1L) {
            Toast.makeText(this, "缺少学生参数", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        TextView title = findViewById(R.id.tvTopTitle);
        title.setText("学生详情");
        View btnTopAction = findViewById(R.id.btnTopAction);
        btnTopAction.setVisibility(View.VISIBLE);
        ((android.widget.ImageButton) btnTopAction).setImageResource(R.drawable.ic_edit);
        btnTopAction.setOnClickListener(v -> openEdit());

        tvDetailAvatar = findViewById(R.id.tvDetailAvatar);
        tvDetailName = findViewById(R.id.tvDetailName);
        tvDetailMeta = findViewById(R.id.tvDetailMeta);
        tvDetailPassLine = findViewById(R.id.tvDetailPassLine);
        tvStatAvg = findViewById(R.id.tvStatAvg);
        tvStatCount = findViewById(R.id.tvStatCount);
        tvStatPassRate = findViewById(R.id.tvStatPassRate);
        tvDetailGradesEmpty = findViewById(R.id.tvDetailGradesEmpty);

        RecyclerView rvGrades = findViewById(R.id.rvDetailGrades);
        rvGrades.setLayoutManager(new LinearLayoutManager(this));
        rvGrades.setItemAnimator(null);
        gradeAdapter = new SimpleGradeAdapter(false, grade -> {
            Intent intent = new Intent(this, GradeDetailActivity.class);
            intent.putExtra(GradeDetailActivity.EXTRA_GRADE_ID, grade.id);
            childLauncher.launch(intent);
        });
        rvGrades.setAdapter(gradeAdapter);

        MaterialButton btnAddGrade = findViewById(R.id.btnAddGrade);
        btnAddGrade.setOnClickListener(v -> {
            Intent intent = new Intent(this, GradeEditActivity.class);
            intent.putExtra(GradeEditActivity.EXTRA_GRADE_ID, -1L);
            intent.putExtra(GradeEditActivity.EXTRA_STUDENT_ID, studentId);
            childLauncher.launch(intent);
        });

        MaterialButton btnEdit = findViewById(R.id.btnEditStudent);
        btnEdit.setOnClickListener(v -> openEdit());
        MaterialButton btnDelete = findViewById(R.id.btnDeleteStudent);
        btnDelete.setOnClickListener(v -> confirmDelete());
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshData();
    }

    private void refreshData() {
        student = dao.getStudentById(studentId);
        if (student == null) {
            Toast.makeText(this, "学生不存在或已被删除", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        int passLine = SettingsPrefs.getPassLine(this);
        StudentStats stats = dao.getStudentStats(studentId, passLine);

        tvDetailAvatar.setText(initialOf(student.name));
        tvDetailName.setText(student.name);
        tvDetailMeta.setText(student.studentNo + " · " + student.major);
        tvDetailPassLine.setText("当前及格线：" + passLine + " 分");

        boolean hasGrades = stats.count > 0;
        tvStatAvg.setText(hasGrades ? Validators.formatAverage(stats.avgScore) : "—");
        tvStatCount.setText(String.valueOf(stats.count));
        tvStatPassRate.setText(hasGrades
                ? String.format(Locale.CHINA, "%.0f%%", stats.passRate)
                : "—");

        List<GradeRecord> grades = dao.getGradesByStudent(studentId);
        gradeAdapter.setData(grades, passLine);
        tvDetailGradesEmpty.setVisibility(grades.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void openEdit() {
        Intent intent = new Intent(this, StudentEditActivity.class);
        intent.putExtra(StudentEditActivity.EXTRA_STUDENT_ID, studentId);
        childLauncher.launch(intent);
    }

    private void confirmDelete() {
        if (student == null) {
            return;
        }
        int gradeCount = student.gradeCount;
        String message = "确定要删除学生「" + student.name + "」（" + student.studentNo + "）吗？"
                + (gradeCount > 0
                ? "\n\n该学生名下的 " + gradeCount + " 条成绩记录将一并删除，且无法恢复。"
                : "\n\n删除后无法恢复。");
        new MaterialAlertDialogBuilder(this)
                .setTitle("删除学生")
                .setMessage(message)
                .setNegativeButton("取消", null)
                .setPositiveButton("删除", (dialog, which) -> {
                    int rows = dao.deleteStudent(studentId);
                    if (rows > 0) {
                        String msg = "已删除学生「" + student.name + "」";
                        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
                        Intent data = new Intent();
                        data.putExtra(StudentEditActivity.EXTRA_RESULT_MESSAGE, msg);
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
            return "?";
        }
        return name.trim().substring(0, 1);
    }
}
