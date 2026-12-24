package com.example.gradebook;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import com.example.gradebook.db.GradeDao;
import com.example.gradebook.service.StatService;

import java.util.List;

/** 统计页：调用数据库 AVG 聚合查询；并可启动后台 Service（第8章） */
public class StatsActivity extends BaseActivity {

    private GradeDao dao;
    private TextView tvAvgStudent, tvAvgCourse;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stats);
        setTitle("成绩统计");
        dao = new GradeDao(this);
        tvAvgStudent = findViewById(R.id.tvAvgStudent);
        tvAvgCourse = findViewById(R.id.tvAvgCourse);

        findViewById(R.id.btnRunService).setOnClickListener(v -> {
            startService(new Intent(this, StatService.class));
            Toast.makeText(this, "已启动后台统计服务", Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        List<String> byStudent = dao.avgByStudent();
        List<String> byCourse = dao.avgByCourse();
        tvAvgStudent.setText(join(byStudent));
        tvAvgCourse.setText(join(byCourse));
    }

    private String join(List<String> list) {
        if (list.isEmpty()) return "暂无数据";
        StringBuilder sb = new StringBuilder();
        for (String s : list) sb.append("• ").append(s).append("\n");
        return sb.toString().trim();
    }
}
