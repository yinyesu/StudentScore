package com.example.studentscoremanagement;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studentscoremanagement.adapter.GradeAdapter;
import com.example.studentscoremanagement.data.ScoreDao;
import com.example.studentscoremanagement.model.Course;
import com.example.studentscoremanagement.model.GradeRecord;
import com.example.studentscoremanagement.model.GradeSummary;
import com.example.studentscoremanagement.model.Student;
import com.example.studentscoremanagement.util.SettingsPrefs;
import com.example.studentscoremanagement.util.Validators;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

import java.util.ArrayList;
import java.util.List;

/**
 * 成绩列表：按学生 / 课程 / 学期 / 分数区间筛选，支持多种排序，结果汇总使用 COUNT + AVG 聚合。
 */
public class GradeListActivity extends BaseActivity {

    private static final String[] SORT_LABELS = {"分数从高到低", "分数从低到高", "学号升序", "学期从新到旧"};
    private static final String[] SORT_VALUES = {"score_desc", "score_asc", "student_asc", "semester_desc"};

    private ScoreDao dao;
    private GradeAdapter adapter;
    private Spinner spinnerStudent;
    private Spinner spinnerCourse;
    private Spinner spinnerSemester;
    private Spinner spinnerSort;
    private EditText etMinScore;
    private EditText etMaxScore;
    private TextView tvSummary;
    private TextView tvEmpty;

    private final List<Student> students = new ArrayList<>();
    private final List<Course> courses = new ArrayList<>();
    private final List<String> semesters = new ArrayList<>();
    private boolean suppressSpinnerEvents;

    private final ActivityResultLauncher<Intent> editLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    String message = result.getData().getStringExtra(GradeEditActivity.EXTRA_RESULT_MESSAGE);
                    if (message != null && !message.isEmpty()) {
                        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
                    }
                }
            });

    private final AdapterView.OnItemSelectedListener filterListener = new AdapterView.OnItemSelectedListener() {
        @Override
        public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
            if (!suppressSpinnerEvents) {
                applyFilter();
            }
        }

        @Override
        public void onNothingSelected(AdapterView<?> parent) {
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_grade_list);
        applyInsets(R.id.root);

        dao = ScoreDao.getInstance(this);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        TextView title = findViewById(R.id.tvTopTitle);
        TextView subtitle = findViewById(R.id.tvTopSubtitle);
        title.setText("成绩管理");
        subtitle.setText("条件筛选 · 分数区间 · 排序");
        subtitle.setVisibility(View.VISIBLE);

        spinnerStudent = findViewById(R.id.spinnerStudent);
        spinnerCourse = findViewById(R.id.spinnerCourse);
        spinnerSemester = findViewById(R.id.spinnerSemester);
        spinnerSort = findViewById(R.id.spinnerSort);
        etMinScore = findViewById(R.id.etMinScore);
        etMaxScore = findViewById(R.id.etMaxScore);
        tvSummary = findViewById(R.id.tvSummary);
        tvEmpty = findViewById(R.id.tvEmpty);

        RecyclerView rvGrades = findViewById(R.id.rvGrades);
        rvGrades.setLayoutManager(new LinearLayoutManager(this));
        rvGrades.setItemAnimator(null);
        adapter = new GradeAdapter(grade -> {
            Intent intent = new Intent(this, GradeDetailActivity.class);
            intent.putExtra(GradeDetailActivity.EXTRA_GRADE_ID, grade.id);
            startActivity(intent);
        });
        rvGrades.setAdapter(adapter);

        spinnerSort.setAdapter(buildAdapter(SORT_LABELS, 0));
        spinnerStudent.setOnItemSelectedListener(filterListener);
        spinnerCourse.setOnItemSelectedListener(filterListener);
        spinnerSemester.setOnItemSelectedListener(filterListener);
        spinnerSort.setOnItemSelectedListener(filterListener);

        findViewById(R.id.btnQuery).setOnClickListener(v -> {
            hideSoftInput();
            applyFilter();
        });
        findViewById(R.id.btnReset).setOnClickListener(v -> resetFilter());

        ExtendedFloatingActionButton fabAdd = findViewById(R.id.fabAdd);
        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(this, GradeEditActivity.class);
            intent.putExtra(GradeEditActivity.EXTRA_GRADE_ID, -1L);
            editLauncher.launch(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadFilterOptions();
        applyFilter();
    }

    private ArrayAdapter<String> buildAdapter(List<String> labels, int selectedIndex) {
        ArrayAdapter<String> ad = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, labels);
        ad.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        return ad;
    }

    private ArrayAdapter<String> buildAdapter(String[] labels, int selectedIndex) {
        List<String> list = new ArrayList<>();
        for (String label : labels) {
            list.add(label);
        }
        ArrayAdapter<String> ad = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, list);
        ad.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        return ad;
    }

    /**
     * 重新加载下拉选项（学生、课程、学期），并尽量保留用户此前的选择。
     */
    private void loadFilterOptions() {
        Long selectedStudentId = selectedStudentId();
        Long selectedCourseId = selectedCourseId();
        String selectedSemester = selectedSemester();

        students.clear();
        students.addAll(dao.getStudents(null));
        courses.clear();
        courses.addAll(dao.getCourses(null));
        semesters.clear();
        semesters.addAll(dao.getSemesters());

        List<String> studentLabels = new ArrayList<>();
        studentLabels.add("全部学生");
        int studentIndex = 0;
        for (int i = 0; i < students.size(); i++) {
            Student s = students.get(i);
            studentLabels.add(s.name + " (" + s.studentNo + ")");
            if (selectedStudentId != null && s.id == selectedStudentId) {
                studentIndex = i + 1;
            }
        }

        List<String> courseLabels = new ArrayList<>();
        courseLabels.add("全部课程");
        int courseIndex = 0;
        for (int i = 0; i < courses.size(); i++) {
            Course c = courses.get(i);
            courseLabels.add(c.name);
            if (selectedCourseId != null && c.id == selectedCourseId) {
                courseIndex = i + 1;
            }
        }

        List<String> semesterLabels = new ArrayList<>();
        semesterLabels.add("全部学期");
        int semesterIndex = 0;
        for (int i = 0; i < semesters.size(); i++) {
            semesterLabels.add(semesters.get(i));
            if (selectedSemester != null && selectedSemester.equals(semesters.get(i))) {
                semesterIndex = i + 1;
            }
        }

        suppressSpinnerEvents = true;
        spinnerStudent.setAdapter(buildAdapter(studentLabels, studentIndex));
        spinnerStudent.setSelection(studentIndex, false);
        spinnerCourse.setAdapter(buildAdapter(courseLabels, courseIndex));
        spinnerCourse.setSelection(courseIndex, false);
        spinnerSemester.setAdapter(buildAdapter(semesterLabels, semesterIndex));
        spinnerSemester.setSelection(semesterIndex, false);
        suppressSpinnerEvents = false;
    }

    private void resetFilter() {
        suppressSpinnerEvents = true;
        spinnerStudent.setSelection(0, false);
        spinnerCourse.setSelection(0, false);
        spinnerSemester.setSelection(0, false);
        spinnerSort.setSelection(0, false);
        etMinScore.setText("");
        etMaxScore.setText("");
        suppressSpinnerEvents = false;
        hideSoftInput();
        applyFilter();
    }

    private void applyFilter() {
        etMinScore.setError(null);
        etMaxScore.setError(null);

        String minText = textOf(etMinScore);
        String maxText = textOf(etMaxScore);
        String rangeError = Validators.validateScoreRange(minText, maxText);
        if (rangeError != null) {
            if (rangeError.contains("最高分")) {
                etMaxScore.setError(rangeError);
                etMaxScore.requestFocus();
            } else {
                etMinScore.setError(rangeError);
                etMinScore.requestFocus();
            }
            Toast.makeText(this, rangeError, Toast.LENGTH_SHORT).show();
            return;
        }

        Long studentId = selectedStudentId();
        Long courseId = selectedCourseId();
        String semester = selectedSemester();
        Double min = parseOptionalScore(minText);
        Double max = parseOptionalScore(maxText);
        int sortIndex = spinnerSort.getSelectedItemPosition();
        String sort = SORT_VALUES[sortIndex < 0 || sortIndex >= SORT_VALUES.length ? 0 : sortIndex];

        List<GradeRecord> list = dao.queryGrades(studentId, courseId, semester, min, max, sort);
        GradeSummary summary = dao.getFilteredSummary(studentId, courseId, semester, min, max);
        int passLine = SettingsPrefs.getPassLine(this);
        adapter.setData(list, passLine);

        if (summary.count == 0) {
            tvSummary.setText("共 0 条成绩");
            tvEmpty.setVisibility(View.VISIBLE);
        } else {
            tvSummary.setText("共 " + summary.count + " 条成绩 · 平均分 "
                    + Validators.formatAverage(summary.avgScore) + " 分");
            tvEmpty.setVisibility(View.GONE);
        }
    }

    private Long selectedStudentId() {
        int pos = spinnerStudent.getSelectedItemPosition();
        if (pos <= 0 || pos - 1 >= students.size()) {
            return null;
        }
        return students.get(pos - 1).id;
    }

    private Long selectedCourseId() {
        int pos = spinnerCourse.getSelectedItemPosition();
        if (pos <= 0 || pos - 1 >= courses.size()) {
            return null;
        }
        return courses.get(pos - 1).id;
    }

    private String selectedSemester() {
        int pos = spinnerSemester.getSelectedItemPosition();
        if (pos <= 0 || pos - 1 >= semesters.size()) {
            return null;
        }
        return semesters.get(pos - 1);
    }

    private Double parseOptionalScore(String text) {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String textOf(EditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString();
    }

    private void hideSoftInput() {
        View focus = getCurrentFocus();
        if (focus != null) {
            android.view.inputmethod.InputMethodManager imm =
                    (android.view.inputmethod.InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.hideSoftInputFromWindow(focus.getWindowToken(), 0);
            }
            focus.clearFocus();
        }
    }
}
