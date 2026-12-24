package com.example.gradebook;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gradebook.adapter.CourseAdapter;
import com.example.gradebook.db.CourseDao;
import com.example.gradebook.model.Course;
import com.example.gradebook.util.Actions;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

/** 课程列表页：增删改查，点击编辑、长按删除 */
public class CourseListActivity extends BaseActivity {

    private static final int REQ_EDIT = 2;
    private CourseDao dao;
    private RecyclerView rv;
    private BroadcastReceiver receiver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_course_list);
        setTitle("课程信息管理");
        dao = new CourseDao(this);

        rv = findViewById(R.id.recyclerView);
        rv.setLayoutManager(new LinearLayoutManager(this));
        loadData();

        ((FloatingActionButton) findViewById(R.id.fabAdd)).setOnClickListener(v ->
                startActivityForResult(new Intent(this, CourseEditActivity.class), REQ_EDIT));

        receiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context c, Intent i) { loadData(); }
        };
        registerReceiver(receiver, new IntentFilter(Actions.DATA_CHANGED));
    }

    private void loadData() {
        CourseAdapter adapter = new CourseAdapter(dao.queryAll());
        adapter.setOnItemClick((c, pos) -> {
            Intent i = new Intent(this, CourseEditActivity.class);
            i.putExtra(CourseEditActivity.EXTRA_COURSE, c);
            startActivityForResult(i, REQ_EDIT);
        });
        adapter.setOnItemLongClick((c, pos) -> confirmDelete(c));
        rv.setAdapter(adapter);
    }

    private void confirmDelete(Course c) {
        new AlertDialog.Builder(this)
                .setTitle("删除确认")
                .setMessage("确定删除课程「" + c.getCname() + "」吗？相关成绩也会删除。")
                .setPositiveButton("确定", (d, w) -> {
                    dao.delete(c.getId());
                    sendBroadcast(new Intent(Actions.DATA_CHANGED).putExtra("msg", "删除课程"));
                    loadData();
                    Toast.makeText(this, "已删除", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("取消", null)
                .show();
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == REQ_EDIT && res == RESULT_OK) {
            sendBroadcast(new Intent(Actions.DATA_CHANGED).putExtra("msg", "课程信息变更"));
            loadData();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (receiver != null) unregisterReceiver(receiver);
    }
}
