package com.example.studentscoremanagement;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.studentscoremanagement.util.SettingsPrefs;
import com.example.studentscoremanagement.util.Validators;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class SettingsActivity extends BaseActivity {

    private TextInputLayout tilPassLine;
    private TextInputEditText etPassLine;
    private TextView tvCurrentPassLine;

    private View themeBlue;
    private View themeGreen;
    private View themeOrange;
    private ImageView ivCheckBlue;
    private ImageView ivCheckGreen;
    private ImageView ivCheckOrange;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        applyInsets(R.id.root);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        TextView title = findViewById(R.id.tvTopTitle);
        TextView subtitle = findViewById(R.id.tvTopSubtitle);
        title.setText("设置");
        subtitle.setText("及格线与主题偏好");
        subtitle.setVisibility(View.VISIBLE);

        tilPassLine = findViewById(R.id.tilPassLine);
        etPassLine = findViewById(R.id.etPassLine);
        tvCurrentPassLine = findViewById(R.id.tvCurrentPassLine);
        MaterialButton btnSavePassLine = findViewById(R.id.btnSavePassLine);

        themeBlue = findViewById(R.id.themeBlue);
        themeGreen = findViewById(R.id.themeGreen);
        themeOrange = findViewById(R.id.themeOrange);
        ivCheckBlue = findViewById(R.id.ivCheckBlue);
        ivCheckGreen = findViewById(R.id.ivCheckGreen);
        ivCheckOrange = findViewById(R.id.ivCheckOrange);

        etPassLine.setText(String.valueOf(SettingsPrefs.getPassLine(this)));
        updatePassLinePreview();
        updateThemeUi();

        etPassLine.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                tilPassLine.setError(null);
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        btnSavePassLine.setOnClickListener(v -> savePassLine());

        themeBlue.setOnClickListener(v -> selectTheme(SettingsPrefs.THEME_BLUE, "已切换为海洋蓝主题"));
        themeGreen.setOnClickListener(v -> selectTheme(SettingsPrefs.THEME_GREEN, "已切换为森林绿主题"));
        themeOrange.setOnClickListener(v -> selectTheme(SettingsPrefs.THEME_ORANGE, "已切换为暖阳橙主题"));
    }

    private void savePassLine() {
        String input = etPassLine.getText() == null ? "" : etPassLine.getText().toString();
        String error = Validators.validatePassLine(input);
        if (error != null) {
            tilPassLine.setError(error);
            return;
        }
        int passLine = Integer.parseInt(input.trim());
        SettingsPrefs.setPassLine(this, passLine);
        updatePassLinePreview();
        Toast.makeText(this, "及格线已保存为 " + passLine + " 分", Toast.LENGTH_SHORT).show();
    }

    private void updatePassLinePreview() {
        int passLine = SettingsPrefs.getPassLine(this);
        tvCurrentPassLine.setText("当前 " + passLine + " 分");
    }

    private void selectTheme(String themeKey, String message) {
        if (themeKey.equals(SettingsPrefs.getThemeKey(this))) {
            return;
        }
        SettingsPrefs.setThemeKey(this, themeKey);
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        recreate();
    }

    private void updateThemeUi() {
        String key = SettingsPrefs.getThemeKey(this);
        boolean blue = SettingsPrefs.THEME_BLUE.equals(key);
        boolean green = SettingsPrefs.THEME_GREEN.equals(key);
        boolean orange = SettingsPrefs.THEME_ORANGE.equals(key);

        ivCheckBlue.setVisibility(blue ? View.VISIBLE : View.GONE);
        ivCheckGreen.setVisibility(green ? View.VISIBLE : View.GONE);
        ivCheckOrange.setVisibility(orange ? View.VISIBLE : View.GONE);

        applyOptionBackground(themeBlue, blue);
        applyOptionBackground(themeGreen, green);
        applyOptionBackground(themeOrange, orange);
    }

    private void applyOptionBackground(View row, boolean selected) {
        if (selected) {
            row.setBackgroundResource(R.drawable.bg_theme_selected);
        } else {
            TypedValue out = new TypedValue();
            getTheme().resolveAttribute(android.R.attr.selectableItemBackground, out, true);
            row.setBackgroundResource(out.resourceId);
        }
    }
}
