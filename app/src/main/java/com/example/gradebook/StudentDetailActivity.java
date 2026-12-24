package com.example.gradebook;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gradebook.adapter.GradeAdapter;
import com.example.gradebook.db.GradeDao;
import com.example.gradebook.db.StudentDao;
import com.example.gradebook.model.Grade;
import com.example.gradebook.model.Student;
import com.example.gradebook.util.Actions;

import java.util.List;

/** 学生详情页：展示基本信息 + 该生成绩（二级 RecyclerView）+ 编辑/删除入口 */
public class StudentDetailActivity extends BaseActivity {

    private static final int REQ_EDIT = 4;
    private long studentId;
    private StudentDao studentDao;
    private GradeDao gradeDao;
    private RecyclerView rv;
    private TextView tvName, tvInfo, tvAvg;
    private BroadcastReceiver receiver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_detail);
        setTitle("学生详情");
        studentId = getIntent().getLongExtra(StudentListActivity.EXTRA_STUDENT_ID, -1);
        studentDao = new StudentDao(this);
        gradeDao = new GradeDao(this);

        tvName = findViewById(R.id.tvDetailName);
        tvInfo = findViewById(R.id.tvDetailInfo);
        tvAvg = findViewById(R.id.tvDetailAvg);
        rv = findViewById(R.id.recyclerView);
        rv.setLayoutManager(new LinearLayoutManager(this));

        findViewById(R.id.btnEditStudent).setOnClickListener(v -> editStudent());
        findViewById(R.id.btnDeleteStudent).setOnClickListener(v -> confirmDeleteStudent());

        receiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context c, Intent i) { refresh(); }
        };
        registerReceiver(receiver, new IntentFilter(Actions.DATA_CHANGED));
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        Student s = studentDao.findById(studentId);
        if (s == null) { finish(); return; }
        tvName.setText(s.getName());
        tvInfo.setText("学号：" + s.getSno() + "    专业：" + s.getMajor());

        List<Grade> grades = gradeDao.queryByStudent(studentId);
        double sum = 0;
        for (Grade g : grades) sum += g.getScore();
        String avg = grades.isEmpty() ? "—" : String.format("%.2f", sum / grades.size());
        tvAvg.setText("平均分：" + avg + "  (" + grades.size() + " 门)  点击编辑学生资料");

        GradeAdapter adapter = new GradeAdapter(grades, getSharedPreferences(
                Actions.Prefs.NAME, MODE_PRIVATE).getInt(Actions.Prefs.KEY_PASS_LINE,
                Actions.Prefs.DEFAULT_PASS_LINE));
        adapter.setOnItemClick((g, pos) -> {
            Intent i = new Intent(this, GradeEditActivity.class);
            i.putExtra(GradeEditActivity.EXTRA_GRADE, g);
            startActivityForResult(i, REQ_EDIT);
        });
        adapter.setOnItemLongClick((g, pos) -> confirmDeleteGrade(g));
        rv.setAdapter(adapter);
    }

    private void editStudent() {
        Student s = studentDao.findById(studentId);
        Intent i = new Intent(this, StudentEditActivity.class);
        i.putExtra(StudentEditActivity.EXTRA_STUDENT, s);
        startActivityForResult(i, REQ_EDIT);
    }

    private void confirmDeleteStudent() {
        Student s = studentDao.findById(studentId);
        if (s == null) return;
        new AlertDialog.Builder(this)
                .setTitle("删除确认")
                .setMessage("确定删除学生「" + s.getName() + "」及其全部成绩吗？")
                .setPositiveButton("确定", (d, w) -> {
                    studentDao.delete(studentId);
                    sendBroadcast(new Intent(Actions.DATA_CHANGED).putExtra("msg", "删除学生"));
                    Toast.makeText(this, "已删除", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void confirmDeleteGrade(Grade g) {
        new AlertDialog.Builder(this)
                .setTitle("删除确认")
                .setMessage("确定删除成绩：" + g.getCourseName() + " - " + (int) g.getScore() + "？")
                .setPositiveButton("确定", (d, w) -> {
                    gradeDao.delete(g.getId());
                    sendBroadcast(new Intent(Actions.DATA_CHANGED).putExtra("msg", "删除成绩"));
                    refresh();
                    Toast.makeText(this, "已删除", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("取消", null)
                .show();
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == REQ_EDIT && res == RESULT_OK) {
            sendBroadcast(new Intent(Actions.DATA_CHANGED).putExtra("msg", "详情数据变更"));
            refresh();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (receiver != null) unregisterReceiver(receiver);
    }
}
