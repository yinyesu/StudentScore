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

import com.example.studentscoremanagement.adapter.CourseAdapter;
import com.example.studentscoremanagement.data.ScoreDao;
import com.example.studentscoremanagement.model.Course;
import com.example.studentscoremanagement.util.UiUtils;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

import java.util.List;

/**
 * 课程列表：每门课程展示 AVG(score) 聚合平均分与成绩条数，支持搜索、新增、进入详情。
 */
public class CourseListActivity extends BaseActivity {

    private ScoreDao dao;
    private CourseAdapter adapter;
    private EditText etSearch;
    private TextView tvSummary;
    private TextView tvEmpty;

    private final ActivityResultLauncher<Intent> editLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    String message = result.getData().getStringExtra(CourseEditActivity.EXTRA_RESULT_MESSAGE);
                    if (message != null && !message.isEmpty()) {
                        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_course_list);
        applyInsets(R.id.root);

        dao = ScoreDao.getInstance(this);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        TextView title = findViewById(R.id.tvTopTitle);
        TextView subtitle = findViewById(R.id.tvTopSubtitle);
        title.setText("课程管理");
        subtitle.setText("左侧为课程均分（SQL AVG 聚合）");
        subtitle.setVisibility(View.VISIBLE);

        etSearch = findViewById(R.id.etSearch);
        tvSummary = findViewById(R.id.tvSummary);
        tvEmpty = findViewById(R.id.tvEmpty);
        RecyclerView rvCourses = findViewById(R.id.rvCourses);
        rvCourses.setLayoutManager(new LinearLayoutManager(this));
        rvCourses.setItemAnimator(null);

        adapter = new CourseAdapter(course -> {
            Intent intent = new Intent(this, CourseDetailActivity.class);
            intent.putExtra(CourseDetailActivity.EXTRA_COURSE_ID, course.id);
            startActivity(intent);
        });
        rvCourses.setAdapter(adapter);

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
            Intent intent = new Intent(this, CourseEditActivity.class);
            intent.putExtra(CourseEditActivity.EXTRA_COURSE_ID, -1L);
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
        List<Course> courses = dao.getCourses(keyword);
        adapter.setData(courses);

        boolean searching = keyword != null && !keyword.trim().isEmpty();
        if (courses.isEmpty()) {
            tvSummary.setText("共 0 门课程");
            tvEmpty.setText(searching
                    ? "没有找到匹配「" + keyword.trim() + "」的课程\n换个关键词试试"
                    : "还没有课程\n点击右下角按钮新增课程");
            tvEmpty.setVisibility(View.VISIBLE);
        } else {
            tvSummary.setText("共 " + courses.size() + " 门课程 · 右侧为 AVG 聚合平均分");
            tvEmpty.setVisibility(View.GONE);
        }
    }
}
