package com.example.gradebook;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.example.gradebook.db.CourseDao;
import com.example.gradebook.db.GradeDao;
import com.example.gradebook.db.StudentDao;

/** 主界面：功能导航入口，展示数据概览 */
public class MainActivity extends BaseActivity implements View.OnClickListener {

    private TextView tvOverview;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        setTitle("主界面");

        tvOverview = findViewById(R.id.tvOverview);
        findViewById(R.id.btnStudents).setOnClickListener(this);
        findViewById(R.id.btnCourses).setOnClickListener(this);
        findViewById(R.id.btnGrades).setOnClickListener(this);
        findViewById(R.id.btnStats).setOnClickListener(this);
        findViewById(R.id.btnSettings).setOnClickListener(this);
        findViewById(R.id.btnAbout).setOnClickListener(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshOverview();
    }

    private void refreshOverview() {
        int students = new StudentDao(this).queryAll().size();
        int courses = new CourseDao(this).queryAll().size();
        int grades = new GradeDao(this).queryAll().size();
        tvOverview.setText("数据概览：学生 " + students + " 人  |  课程 " + courses
                + " 门  |  成绩记录 " + grades + " 条");
    }

    @Override
    public void onClick(View v) {
        Class<?> target = null;
        int id = v.getId();
        if (id == R.id.btnStudents) target = StudentListActivity.class;
        else if (id == R.id.btnCourses) target = CourseListActivity.class;
        else if (id == R.id.btnGrades) target = GradeListActivity.class;
        else if (id == R.id.btnStats) target = StatsActivity.class;
        else if (id == R.id.btnSettings) target = SettingsActivity.class;
        else if (id == R.id.btnAbout) target = AboutActivity.class;
        if (target != null) startActivity(new Intent(this, target));
    }
}
