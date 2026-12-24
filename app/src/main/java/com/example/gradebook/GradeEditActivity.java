package com.example.gradebook;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.example.gradebook.db.CourseDao;
import com.example.gradebook.db.GradeDao;
import com.example.gradebook.db.StudentDao;
import com.example.gradebook.model.Course;
import com.example.gradebook.model.Grade;
import com.example.gradebook.model.Student;

import java.util.List;

/** 录入/编辑成绩页：Spinner 选择学生与课程，分数合法性校验 */
public class GradeEditActivity extends BaseActivity {

    public static final String EXTRA_GRADE = "grade";

    private GradeDao dao;
    private List<Student> students;
    private List<Course> courses;
    private Spinner spStudent, spCourse, spSemester;
    private EditText etScore;
    private long editId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_grade_edit);
        setTitle("录入成绩");
        dao = new GradeDao(this);

        spStudent = findViewById(R.id.spinnerStudent);
        spCourse = findViewById(R.id.spinnerCourse);
        spSemester = findViewById(R.id.spinnerSemester);
        etScore = findViewById(R.id.etScore);

        students = new StudentDao(this).queryAll();
        courses = new CourseDao(this).queryAll();
        spStudent.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, students));
        spCourse.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, courses));

        Grade g = (Grade) getIntent().getSerializableExtra(EXTRA_GRADE);
        if (g != null) {
            editId = g.getId();
            ((TextView) findViewById(R.id.tvTitle)).setText("编辑成绩");
            spStudent.setSelection(indexOfStudent(g.getStudentId()));
            spCourse.setSelection(indexOfCourse(g.getCourseId()));
            etScore.setText(String.valueOf(g.getScore()));
            setSpinnerSelection(spSemester, g.getSemester());
        }

        findViewById(R.id.btnSave).setOnClickListener(v -> save());
    }

    private void save() {
        if (students.isEmpty() || courses.isEmpty()) {
            Toast.makeText(this, "请先添加学生和课程", Toast.LENGTH_SHORT).show();
            return;
        }
        String scoreStr = etScore.getText().toString().trim();
        if (scoreStr.isEmpty()) {
            Toast.makeText(this, "请输入分数", Toast.LENGTH_SHORT).show();
            return;
        }
        double score;
        try {
            score = Double.parseDouble(scoreStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "分数格式不正确", Toast.LENGTH_SHORT).show();
            return;
        }
        if (score < 0 || score > 100) {
            Toast.makeText(this, "分数必须在 0~100 之间", Toast.LENGTH_SHORT).show();
            return;
        }

        Student s = students.get(spStudent.getSelectedItemPosition());
        Course c = courses.get(spCourse.getSelectedItemPosition());
        Grade g = new Grade();
        g.setId(editId == -1 ? 0 : editId);
        g.setStudentId(s.getId());
        g.setCourseId(c.getId());
        g.setScore(score);
        g.setSemester(spSemester.getSelectedItem().toString());

        boolean ok = editId == -1 ? dao.insert(g) > 0 : dao.update(g) > 0;
        if (ok) {
            Toast.makeText(this, editId == -1 ? "录入成功" : "修改成功", Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK, new Intent().putExtra("changed", true));
            finish();
        } else {
            Toast.makeText(this, "保存失败", Toast.LENGTH_SHORT).show();
        }
    }

    private int indexOfStudent(long id) {
        for (int i = 0; i < students.size(); i++) if (students.get(i).getId() == id) return i;
        return 0;
    }
    private int indexOfCourse(long id) {
        for (int i = 0; i < courses.size(); i++) if (courses.get(i).getId() == id) return i;
        return 0;
    }
    private void setSpinnerSelection(Spinner sp, String value) {
        if (value == null) return;
        for (int i = 0; i < sp.getAdapter().getCount(); i++) {
            if (value.equals(sp.getAdapter().getItem(i))) { sp.setSelection(i); return; }
        }
    }
}
