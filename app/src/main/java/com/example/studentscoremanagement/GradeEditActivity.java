package com.example.studentscoremanagement;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.example.studentscoremanagement.data.ScoreDao;
import com.example.studentscoremanagement.model.Course;
import com.example.studentscoremanagement.model.GradeRecord;
import com.example.studentscoremanagement.model.Student;
import com.example.studentscoremanagement.util.Validators;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.List;

/**
 * 录入 / 编辑成绩：通过 Intent 传入 grade_id（-1 表示新增）以及可选的 student_id / course_id 预选。
 */
public class GradeEditActivity extends BaseActivity {

    public static final String EXTRA_GRADE_ID = "grade_id";
    public static final String EXTRA_STUDENT_ID = "student_id";
    public static final String EXTRA_COURSE_ID = "course_id";
    public static final String EXTRA_RESULT_MESSAGE = "result_message";

    private ScoreDao dao;
    private long gradeId;
    private boolean isEdit;

    private final List<Student> students = new ArrayList<>();
    private final List<Course> courses = new ArrayList<>();

    private Spinner spinnerStudent;
    private Spinner spinnerCourse;
    private TextInputLayout tilScore;
    private TextInputLayout tilSemester;
    private TextInputEditText etScore;
    private TextInputEditText etSemester;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_grade_edit);
        applyInsets(R.id.root);

        dao = ScoreDao.getInstance(this);
        gradeId = getIntent().getLongExtra(EXTRA_GRADE_ID, -1L);
        isEdit = gradeId != -1L;
        long presetStudentId = getIntent().getLongExtra(EXTRA_STUDENT_ID, -1L);
        long presetCourseId = getIntent().getLongExtra(EXTRA_COURSE_ID, -1L);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        TextView title = findViewById(R.id.tvTopTitle);
        title.setText(isEdit ? "编辑成绩" : "录入成绩");

        spinnerStudent = findViewById(R.id.spinnerStudent);
        spinnerCourse = findViewById(R.id.spinnerCourse);
        tilScore = findViewById(R.id.tilScore);
        tilSemester = findViewById(R.id.tilSemester);
        etScore = findViewById(R.id.etScore);
        etSemester = findViewById(R.id.etSemester);

        students.addAll(dao.getStudents(null));
        courses.addAll(dao.getCourses(null));
        if (students.isEmpty() || courses.isEmpty()) {
            Toast.makeText(this, "请先维护学生与课程信息后再录入成绩", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        List<String> studentLabels = new ArrayList<>();
        studentLabels.add("请选择学生");
        for (Student s : students) {
            studentLabels.add(s.name + " (" + s.studentNo + ")");
        }
        ArrayAdapter<String> studentAdapter =
                new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, studentLabels);
        studentAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerStudent.setAdapter(studentAdapter);

        List<String> courseLabels = new ArrayList<>();
        courseLabels.add("请选择课程");
        for (Course c : courses) {
            courseLabels.add(c.name + " · " + c.teacher);
        }
        ArrayAdapter<String> courseAdapter =
                new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, courseLabels);
        courseAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCourse.setAdapter(courseAdapter);

        if (isEdit) {
            GradeRecord grade = dao.getGradeById(gradeId);
            if (grade == null) {
                Toast.makeText(this, "成绩记录不存在或已被删除", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
            presetStudentId = grade.studentId;
            presetCourseId = grade.courseId;
            etScore.setText(Validators.formatScore(grade.score));
            etSemester.setText(grade.semester);
        } else {
            List<String> semesters = dao.getSemesters();
            etSemester.setText(semesters.isEmpty() ? "2025-2026-2" : semesters.get(0));
        }

        spinnerStudent.setSelection(findStudentIndex(presetStudentId), false);
        spinnerCourse.setSelection(findCourseIndex(presetCourseId), false);

        addClearErrorWatcher(etScore, tilScore);
        addClearErrorWatcher(etSemester, tilSemester);

        MaterialButton btnSave = findViewById(R.id.btnSaveGrade);
        btnSave.setText(isEdit ? "保存修改" : "保存成绩");
        btnSave.setOnClickListener(v -> save());
        findViewById(R.id.btnCancel).setOnClickListener(v -> finish());
    }

    private int findStudentIndex(long studentId) {
        if (studentId == -1L) {
            return 0;
        }
        for (int i = 0; i < students.size(); i++) {
            if (students.get(i).id == studentId) {
                return i + 1;
            }
        }
        return 0;
    }

    private int findCourseIndex(long courseId) {
        if (courseId == -1L) {
            return 0;
        }
        for (int i = 0; i < courses.size(); i++) {
            if (courses.get(i).id == courseId) {
                return i + 1;
            }
        }
        return 0;
    }

    private void addClearErrorWatcher(TextInputEditText editText, TextInputLayout layout) {
        editText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                layout.setError(null);
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void save() {
        int studentPos = spinnerStudent.getSelectedItemPosition();
        if (studentPos <= 0 || studentPos > students.size()) {
            Toast.makeText(this, "请选择学生", Toast.LENGTH_SHORT).show();
            return;
        }
        int coursePos = spinnerCourse.getSelectedItemPosition();
        if (coursePos <= 0 || coursePos > courses.size()) {
            Toast.makeText(this, "请选择课程", Toast.LENGTH_SHORT).show();
            return;
        }

        String scoreText = textOf(etScore);
        String semester = textOf(etSemester);

        String error = Validators.validateScore(scoreText);
        if (error != null) {
            tilScore.setError(error);
            etScore.requestFocus();
            return;
        }
        error = Validators.validateSemester(semester);
        if (error != null) {
            tilSemester.setError(error);
            etSemester.requestFocus();
            return;
        }

        Student student = students.get(studentPos - 1);
        Course course = courses.get(coursePos - 1);
        double score = Double.parseDouble(scoreText.trim());
        semester = semester.trim();

        if (dao.gradeExists(student.id, course.id, semester, gradeId)) {
            String dup = "该学生在 " + semester + " 学期已有「" + course.name + "」成绩";
            tilSemester.setError(dup);
            Toast.makeText(this, dup, Toast.LENGTH_SHORT).show();
            return;
        }

        boolean ok;
        String message;
        if (isEdit) {
            ok = dao.updateGrade(gradeId, student.id, course.id, score, semester) > 0;
            message = "成绩已更新为 " + Validators.formatScore(score) + " 分";
        } else {
            ok = dao.insertGrade(student.id, course.id, score, semester) != -1L;
            message = "已录入「" + student.name + "」的「" + course.name + "」成绩："
                    + Validators.formatScore(score) + " 分";
        }

        if (!ok) {
            Toast.makeText(this, "保存失败，请重试", Toast.LENGTH_SHORT).show();
            return;
        }

        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        Intent data = new Intent();
        data.putExtra(EXTRA_RESULT_MESSAGE, message);
        setResult(RESULT_OK, data);
        finish();
    }

    private String textOf(TextInputEditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString();
    }
}
