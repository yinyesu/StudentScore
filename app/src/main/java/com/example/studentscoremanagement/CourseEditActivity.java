package com.example.studentscoremanagement;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.TextView;
import android.widget.Toast;

import com.example.studentscoremanagement.data.ScoreDao;
import com.example.studentscoremanagement.model.Course;
import com.example.studentscoremanagement.util.Validators;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * 新增 / 编辑课程。保存成功后通过 setResult 回传提示消息。
 */
public class CourseEditActivity extends BaseActivity {

    public static final String EXTRA_COURSE_ID = "course_id";
    public static final String EXTRA_RESULT_MESSAGE = "result_message";

    private ScoreDao dao;
    private long courseId;
    private boolean isEdit;

    private TextInputLayout tilCourseName;
    private TextInputLayout tilCredit;
    private TextInputLayout tilTeacher;
    private TextInputEditText etCourseName;
    private TextInputEditText etCredit;
    private TextInputEditText etTeacher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_course_edit);
        applyInsets(R.id.root);

        dao = ScoreDao.getInstance(this);
        courseId = getIntent().getLongExtra(EXTRA_COURSE_ID, -1L);
        isEdit = courseId != -1L;

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        TextView title = findViewById(R.id.tvTopTitle);
        title.setText(isEdit ? "编辑课程" : "新增课程");

        tilCourseName = findViewById(R.id.tilCourseName);
        tilCredit = findViewById(R.id.tilCredit);
        tilTeacher = findViewById(R.id.tilTeacher);
        etCourseName = findViewById(R.id.etCourseName);
        etCredit = findViewById(R.id.etCredit);
        etTeacher = findViewById(R.id.etTeacher);

        addClearErrorWatcher(etCourseName, tilCourseName);
        addClearErrorWatcher(etCredit, tilCredit);
        addClearErrorWatcher(etTeacher, tilTeacher);

        if (isEdit) {
            Course course = dao.getCourseById(courseId);
            if (course == null) {
                Toast.makeText(this, "课程不存在或已被删除", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
            etCourseName.setText(course.name);
            etCredit.setText(Validators.formatScore(course.credit));
            etTeacher.setText(course.teacher);
        }

        MaterialButton btnSave = findViewById(R.id.btnSaveCourse);
        btnSave.setText(isEdit ? "保存修改" : "保存课程信息");
        btnSave.setOnClickListener(v -> save());
        findViewById(R.id.btnCancel).setOnClickListener(v -> finish());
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
        String name = textOf(etCourseName);
        String creditText = textOf(etCredit);
        String teacher = textOf(etTeacher);

        String error = Validators.validateCourseName(name);
        if (error != null) {
            tilCourseName.setError(error);
            etCourseName.requestFocus();
            return;
        }
        error = Validators.validateCredit(creditText);
        if (error != null) {
            tilCredit.setError(error);
            etCredit.requestFocus();
            return;
        }
        error = Validators.validateTeacher(teacher);
        if (error != null) {
            tilTeacher.setError(error);
            etTeacher.requestFocus();
            return;
        }

        name = name.trim();
        teacher = teacher.trim();
        double credit = Double.parseDouble(creditText.trim());

        if (dao.courseNameExists(name, courseId)) {
            tilCourseName.setError("该课程已存在，请更换课程名");
            etCourseName.requestFocus();
            return;
        }

        boolean ok;
        String message;
        if (isEdit) {
            ok = dao.updateCourse(courseId, name, credit, teacher) > 0;
            message = "课程「" + name + "」信息已更新";
        } else {
            ok = dao.insertCourse(name, credit, teacher) != -1L;
            message = "已新增课程「" + name + "」";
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
