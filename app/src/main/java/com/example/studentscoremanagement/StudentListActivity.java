package com.example.studentscoremanagement;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studentscoremanagement.adapter.StudentExpandableAdapter;
import com.example.studentscoremanagement.data.ScoreDao;
import com.example.studentscoremanagement.model.Student;
import com.example.studentscoremanagement.util.SettingsPrefs;
import com.example.studentscoremanagement.util.UiUtils;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

import java.util.List;

/**
 * 学生列表：RecyclerView 两级列表（学生分组 + 该学生成绩子项），支持搜索、新增、进入详情。
 */
public class StudentListActivity extends BaseActivity {

    private static final int REQ_EDIT = 1001;

    private ScoreDao dao;
    private StudentExpandableAdapter adapter;
    private EditText etSearch;
    private TextView tvSummary;
    private TextView tvEmpty;

    private final ActivityResultLauncher<Intent> editLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    String message = result.getData().getStringExtra(StudentEditActivity.EXTRA_RESULT_MESSAGE);
                    if (message != null && !message.isEmpty()) {
                        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_list);
        applyInsets(R.id.root);

        dao = ScoreDao.getInstance(this);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        TextView title = findViewById(R.id.tvTopTitle);
        TextView subtitle = findViewById(R.id.tvTopSubtitle);
        title.setText("学生管理");
        subtitle.setText("点击箭头展开成绩，点击学生查看详情");
        subtitle.setVisibility(View.VISIBLE);

        etSearch = findViewById(R.id.etSearch);
        tvSummary = findViewById(R.id.tvSummary);
        tvEmpty = findViewById(R.id.tvEmpty);
        RecyclerView rvStudents = findViewById(R.id.rvStudents);
        rvStudents.setLayoutManager(new LinearLayoutManager(this));
        rvStudents.setItemAnimator(null);

        adapter = new StudentExpandableAdapter(new StudentExpandableAdapter.Listener() {
            @Override
            public void onStudentClick(Student student) {
                Intent intent = new Intent(StudentListActivity.this, StudentDetailActivity.class);
                intent.putExtra(StudentDetailActivity.EXTRA_STUDENT_ID, student.id);
                startActivity(intent);
            }

            @Override
            public void onGradeClick(com.example.studentscoremanagement.model.GradeRecord grade) {
                Intent intent = new Intent(StudentListActivity.this, GradeDetailActivity.class);
                intent.putExtra(GradeDetailActivity.EXTRA_GRADE_ID, grade.id);
                startActivity(intent);
            }

            @Override
            public void onToggle(Student student) {
                adapter.toggle(student);
            }
        });
        rvStudents.setAdapter(adapter);

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                refreshData();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        ExtendedFloatingActionButton fabAdd = findViewById(R.id.fabAdd);
        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(this, StudentEditActivity.class);
            intent.putExtra(StudentEditActivity.EXTRA_STUDENT_ID, -1L);
            editLauncher.launch(intent);
        });

        int iconColor = UiUtils.themeColor(this, com.google.android.material.R.attr.colorPrimary);
        etSearch.setCompoundDrawableTintList(android.content.res.ColorStateList.valueOf(iconColor));
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshData();
    }

    private void refreshData() {
        String keyword = etSearch.getText() == null ? "" : etSearch.getText().toString();
        int passLine = SettingsPrefs.getPassLine(this);
        List<Student> students = dao.getStudents(keyword);
        adapter.setData(students, dao.getAllGrades(), passLine);

        boolean searching = keyword != null && !keyword.trim().isEmpty();
        if (students.isEmpty()) {
            tvSummary.setText("共 0 名学生");
            tvEmpty.setText(searching
                    ? "没有找到匹配「" + keyword.trim() + "」的学生\n换个关键词试试"
                    : "还没有学生\n点击右下角按钮新增学生");
            tvEmpty.setVisibility(View.VISIBLE);
        } else {
            tvSummary.setText("共 " + students.size() + " 名学生 · 点击箭头展开成绩");
            tvEmpty.setVisibility(View.GONE);
        }
    }
}
