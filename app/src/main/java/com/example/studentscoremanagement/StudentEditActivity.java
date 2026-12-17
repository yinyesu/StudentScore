package com.example.studentscoremanagement;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import com.example.studentscoremanagement.data.ScoreDao;
import com.example.studentscoremanagement.model.Student;
import com.example.studentscoremanagement.util.Validators;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * 新增 / 编辑学生。保存成功后通过 setResult 回传提示消息，由列表页消费并弹 Toast。
 */
public class StudentEditActivity extends BaseActivity {

    public static final String EXTRA_STUDENT_ID = "student_id";
    public static final String EXTRA_RESULT_MESSAGE = "result_message";

    private ScoreDao dao;
    private long studentId;
    private boolean isEdit;

    private TextInputLayout tilStudentNo;
    private TextInputLayout tilName;
    private TextInputLayout tilMajor;
    private TextInputEditText etStudentNo;
    private TextInputEditText etName;
    private TextInputEditText etMajor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_edit);
        applyInsets(R.id.root);

        dao = ScoreDao.getInstance(this);
        studentId = getIntent().getLongExtra(EXTRA_STUDENT_ID, -1L);
        isEdit = studentId != -1L;

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        TextView title = findViewById(R.id.tvTopTitle);
        title.setText(isEdit ? "编辑学生" : "新增学生");

        tilStudentNo = findViewById(R.id.tilStudentNo);
        tilName = findViewById(R.id.tilName);
        tilMajor = findViewById(R.id.tilMajor);
        etStudentNo = findViewById(R.id.etStudentNo);
        etName = findViewById(R.id.etName);
        etMajor = findViewById(R.id.etMajor);

        addClearErrorWatcher(etStudentNo, tilStudentNo);
        addClearErrorWatcher(etName, tilName);
        addClearErrorWatcher(etMajor, tilMajor);

        if (isEdit) {
            Student student = dao.getStudentById(studentId);
            if (student == null) {
                Toast.makeText(this, "学生不存在或已被删除", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
            etStudentNo.setText(student.studentNo);
            etName.setText(student.name);
            etMajor.setText(student.major);
        }

        MaterialButton btnSave = findViewById(R.id.btnSaveStudent);
        btnSave.setText(isEdit ? "保存修改" : "保存学生信息");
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
        String no = textOf(etStudentNo);
        String name = textOf(etName);
        String major = textOf(etMajor);

        String error = Validators.validateStudentNo(no);
        if (error != null) {
            tilStudentNo.setError(error);
            etStudentNo.requestFocus();
            return;
        }
        error = Validators.validateStudentName(name);
        if (error != null) {
            tilName.setError(error);
            etName.requestFocus();
            return;
        }
        error = Validators.validateMajor(major);
        if (error != null) {
            tilMajor.setError(error);
            etMajor.requestFocus();
            return;
        }

        no = no.trim();
        name = name.trim();
        major = major.trim();

        if (dao.studentNoExists(no, studentId)) {
            tilStudentNo.setError("该学号已存在，请更换");
            etStudentNo.requestFocus();
            return;
        }

        boolean ok;
        String message;
        if (isEdit) {
            ok = dao.updateStudent(studentId, no, name, major) > 0;
            message = "学生「" + name + "」信息已更新";
        } else {
            ok = dao.insertStudent(no, name, major) != -1L;
            message = "已新增学生「" + name + "」";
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
