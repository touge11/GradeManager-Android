package com.example.gradebook;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.SwitchCompat;

import com.example.gradebook.util.Actions;

/** 设置页：SharedPreferences 持久化及格线与深色模式（第5章） */
public class SettingsActivity extends BaseActivity {

    private SharedPreferences sp;
    private EditText etPassLine;
    private SwitchCompat switchDark;
    private TextView tvHint;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        setTitle("设置");
        sp = getSharedPreferences(Actions.Prefs.NAME, MODE_PRIVATE);

        etPassLine = findViewById(R.id.etPassLine);
        switchDark = findViewById(R.id.switchDark);
        tvHint = findViewById(R.id.tvSettingsHint);

        int passLine = sp.getInt(Actions.Prefs.KEY_PASS_LINE, Actions.Prefs.DEFAULT_PASS_LINE);
        etPassLine.setText(String.valueOf(passLine));
        boolean dark = sp.getBoolean(Actions.Prefs.KEY_DARK_MODE, false);
        switchDark.setChecked(dark);
        tvHint.setText("当前及格线：" + passLine + " 分，低于该分数的成绩以红色标记。");

        findViewById(R.id.btnSavePassLine).setOnClickListener(v -> savePassLine());
        switchDark.setOnCheckedChangeListener((btn, checked) -> {
            sp.edit().putBoolean(Actions.Prefs.KEY_DARK_MODE, checked).apply();
            AppCompatDelegate.setDefaultNightMode(checked
                    ? AppCompatDelegate.MODE_NIGHT_YES
                    : AppCompatDelegate.MODE_NIGHT_NO);
            recreate();
        });
    }

    private void savePassLine() {
        String s = etPassLine.getText().toString().trim();
        if (s.isEmpty()) {
            Toast.makeText(this, "请输入及格线", Toast.LENGTH_SHORT).show();
            return;
        }
        int value;
        try {
            value = Integer.parseInt(s);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "及格线必须是整数", Toast.LENGTH_SHORT).show();
            return;
        }
        if (value < 0 || value > 100) {
            Toast.makeText(this, "及格线需在 0~100 之间", Toast.LENGTH_SHORT).show();
            return;
        }
        sp.edit().putInt(Actions.Prefs.KEY_PASS_LINE, value).apply();
        tvHint.setText("当前及格线：" + value + " 分，设置已保存，重启后仍生效。");
        Toast.makeText(this, "保存成功", Toast.LENGTH_SHORT).show();
        sendBroadcast(new Intent(Actions.DATA_CHANGED).putExtra("msg", "及格线变更"));
    }
}
