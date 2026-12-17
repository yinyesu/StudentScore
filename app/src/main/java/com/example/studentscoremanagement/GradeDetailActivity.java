package com.example.studentscoremanagement;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.content.ContextCompat;

import com.example.studentscoremanagement.data.ScoreDao;
import com.example.studentscoremanagement.model.GradeRecord;
import com.example.studentscoremanagement.util.SettingsPrefs;
import com.example.studentscoremanagement.util.Validators;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/**
 * 成绩详情：按当前及格线展示及格判定，支持编辑与 AlertDialog 确认删除。
 */
public class GradeDetailActivity extends BaseActivity {

    public static final String EXTRA_GRADE_ID = "grade_id";

    private ScoreDao dao;
    private long gradeId;
    private GradeRecord grade;

    private TextView tvDetailAvatar;
    private TextView tvDetailCourse;
    private TextView tvDetailStudent;
    private TextView tvDetailScore;
    private TextView tvDetailStatus;
    private TextView tvDetailPassLine;
    private TextView tvInfoStudent;
    private TextView tvInfoStudentNo;
    private TextView tvInfoCourse;
    private TextView tvInfoTeacher;
    private TextView tvInfoCredit;
    private TextView tvInfoSemester;
    private TextView tvInfoJudge;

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
        setContentView(R.layout.activity_grade_detail);
        applyInsets(R.id.root);

        dao = ScoreDao.getInstance(this);
        gradeId = getIntent().getLongExtra(EXTRA_GRADE_ID, -1L);
        if (gradeId == -1L) {
            Toast.makeText(this, "缺少成绩参数", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        TextView title = findViewById(R.id.tvTopTitle);
        title.setText("成绩详情");
        View btnTopAction = findViewById(R.id.btnTopAction);
        btnTopAction.setVisibility(View.VISIBLE);
        ((android.widget.ImageButton) btnTopAction).setImageResource(R.drawable.ic_edit);
        btnTopAction.setOnClickListener(v -> openEdit());

        tvDetailAvatar = findViewById(R.id.tvDetailAvatar);
        tvDetailCourse = findViewById(R.id.tvDetailCourse);
        tvDetailStudent = findViewById(R.id.tvDetailStudent);
        tvDetailScore = findViewById(R.id.tvDetailScore);
        tvDetailStatus = findViewById(R.id.tvDetailStatus);
        tvDetailPassLine = findViewById(R.id.tvDetailPassLine);
        tvInfoStudent = findViewById(R.id.tvInfoStudent);
        tvInfoStudentNo = findViewById(R.id.tvInfoStudentNo);
        tvInfoCourse = findViewById(R.id.tvInfoCourse);
        tvInfoTeacher = findViewById(R.id.tvInfoTeacher);
        tvInfoCredit = findViewById(R.id.tvInfoCredit);
        tvInfoSemester = findViewById(R.id.tvInfoSemester);
        tvInfoJudge = findViewById(R.id.tvInfoJudge);

        MaterialButton btnEdit = findViewById(R.id.btnEditGrade);
        btnEdit.setOnClickListener(v -> openEdit());
        MaterialButton btnDelete = findViewById(R.id.btnDeleteGrade);
        btnDelete.setOnClickListener(v -> confirmDelete());
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshData();
    }

    private void refreshData() {
        grade = dao.getGradeById(gradeId);
        if (grade == null) {
            Toast.makeText(this, "成绩记录不存在或已被删除", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        int passLine = SettingsPrefs.getPassLine(this);
        boolean pass = grade.isPass(passLine);
        int color = ContextCompat.getColor(this, pass ? R.color.success : R.color.danger);

        tvDetailAvatar.setText(initialOf(grade.studentName));
        tvDetailCourse.setText(grade.courseName);
        tvDetailStudent.setText(grade.studentName + " · " + grade.studentNo);
        tvDetailScore.setText(Validators.formatScore(grade.score));
        tvDetailScore.setTextColor(color);
        tvDetailStatus.setText(pass ? "及格" : "不及格");
        tvDetailStatus.setTextColor(color);
        tvDetailStatus.setBackgroundResource(pass ? R.drawable.bg_pill_success : R.drawable.bg_pill_danger);
        int hp = com.example.studentscoremanagement.util.UiUtils.dp(this, 14);
        int vp = com.example.studentscoremanagement.util.UiUtils.dp(this, 4);
        tvDetailStatus.setPadding(hp, vp, hp, vp);
        tvDetailPassLine.setText("当前及格线：" + passLine + " 分");

        tvInfoStudent.setText(grade.studentName);
        tvInfoStudentNo.setText(grade.studentNo);
        tvInfoCourse.setText(grade.courseName);
        tvInfoTeacher.setText(grade.teacher);
        tvInfoCredit.setText(Validators.formatScore(grade.credit) + " 学分");
        tvInfoSemester.setText(grade.semester);
        tvInfoJudge.setText(Validators.formatScore(grade.score) + (pass ? " ≥ " : " < ")
                + passLine + "，" + (pass ? "及格" : "不及格"));
        tvInfoJudge.setTextColor(color);
    }

    private void openEdit() {
        Intent intent = new Intent(this, GradeEditActivity.class);
        intent.putExtra(GradeEditActivity.EXTRA_GRADE_ID, gradeId);
        childLauncher.launch(intent);
    }

    private void confirmDelete() {
        if (grade == null) {
            return;
        }
        String message = "确定要删除「" + grade.studentName + "」在 " + grade.semester
                + " 学期的「" + grade.courseName + "」成绩 "
                + Validators.formatScore(grade.score) + " 分吗？\n\n删除后无法恢复。";
        new MaterialAlertDialogBuilder(this)
                .setTitle("删除成绩")
                .setMessage(message)
                .setNegativeButton("取消", null)
                .setPositiveButton("删除", (dialog, which) -> {
                    int rows = dao.deleteGrade(gradeId);
                    if (rows > 0) {
                        Toast.makeText(this, "成绩记录已删除", Toast.LENGTH_SHORT).show();
                        setResult(RESULT_OK);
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
