package com.example.gradebook;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.example.gradebook.db.StudentDao;
import com.example.gradebook.model.Student;

/** 新增/编辑学生页：Intent 接收参数，保存后 setResult 回传结果（第4章重点） */
public class StudentEditActivity extends BaseActivity {

    public static final String EXTRA_STUDENT = "student";
    private static final int REQ = 1;

    private EditText etSno, etName, etMajor;
    private StudentDao dao;
    private long editId = -1; // -1 表示新增

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_edit);
        setTitle("编辑学生");
        dao = new StudentDao(this);

        TextView tvTitle = findViewById(R.id.tvTitle);
        etSno = findViewById(R.id.etSno);
        etName = findViewById(R.id.etName);
        etMajor = findViewById(R.id.etMajor);

        Student s = (Student) getIntent().getSerializableExtra(EXTRA_STUDENT);
        if (s != null) { // 编辑模式：回填数据
            editId = s.getId();
            tvTitle.setText("编辑学生");
            etSno.setText(s.getSno());
            etName.setText(s.getName());
            etMajor.setText(s.getMajor());
        } else {
            tvTitle.setText("新增学生");
        }

        findViewById(R.id.btnSave).setOnClickListener(v -> save());
    }

    private void save() {
        String sno = etSno.getText().toString().trim();
        String name = etName.getText().toString().trim();
        String major = etMajor.getText().toString().trim();

        // 录入合法性校验
        if (sno.isEmpty() || name.isEmpty()) {
            Toast.makeText(this, "学号和姓名不能为空", Toast.LENGTH_SHORT).show();
            return;
        }

        Student s = new Student(editId == -1 ? 0 : editId, sno, name, major);
        boolean ok;
        if (editId == -1) {
            ok = dao.insert(s) > 0;
        } else {
            ok = dao.update(s) > 0;
        }

        if (ok) {
            Toast.makeText(this, editId == -1 ? "新增成功" : "修改成功", Toast.LENGTH_SHORT).show();
            // 通过 Intent 回传操作结果，列表页据此刷新
            Intent data = new Intent();
            data.putExtra("changed", true);
            setResult(RESULT_OK, data);
            finish();
        } else {
            Toast.makeText(this, "保存失败，请检查学号是否重复", Toast.LENGTH_SHORT).show();
        }
    }
}
