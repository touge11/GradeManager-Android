package com.example.gradebook;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.example.gradebook.db.CourseDao;
import com.example.gradebook.model.Course;

/** 新增/编辑课程页 */
public class CourseEditActivity extends BaseActivity {

    public static final String EXTRA_COURSE = "course";

    private EditText etCname, etCredit, etTeacher;
    private CourseDao dao;
    private long editId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_course_edit);
        setTitle("编辑课程");
        dao = new CourseDao(this);

        TextView tvTitle = findViewById(R.id.tvTitle);
        etCname = findViewById(R.id.etCname);
        etCredit = findViewById(R.id.etCredit);
        etTeacher = findViewById(R.id.etTeacher);

        Course c = (Course) getIntent().getSerializableExtra(EXTRA_COURSE);
        if (c != null) {
            editId = c.getId();
            tvTitle.setText("编辑课程");
            etCname.setText(c.getCname());
            etCredit.setText(String.valueOf(c.getCredit()));
            etTeacher.setText(c.getTeacher());
        } else {
            tvTitle.setText("新增课程");
        }

        findViewById(R.id.btnSave).setOnClickListener(v -> save());
    }

    private void save() {
        String cname = etCname.getText().toString().trim();
        String creditStr = etCredit.getText().toString().trim();
        String teacher = etTeacher.getText().toString().trim();

        if (cname.isEmpty()) {
            Toast.makeText(this, "课程名不能为空", Toast.LENGTH_SHORT).show();
            return;
        }
        int credit = 0;
        if (!creditStr.isEmpty()) {
            try {
                credit = Integer.parseInt(creditStr);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "学分必须是整数", Toast.LENGTH_SHORT).show();
                return;
            }
            if (credit < 1 || credit > 10) {
                Toast.makeText(this, "学分需在 1~10 之间", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        Course c = new Course(editId == -1 ? 0 : editId, cname, credit, teacher);
        boolean ok = editId == -1 ? dao.insert(c) > 0 : dao.update(c) > 0;
        if (ok) {
            Toast.makeText(this, editId == -1 ? "新增成功" : "修改成功", Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK, new Intent().putExtra("changed", true));
            finish();
        } else {
            Toast.makeText(this, "保存失败", Toast.LENGTH_SHORT).show();
        }
    }
}
