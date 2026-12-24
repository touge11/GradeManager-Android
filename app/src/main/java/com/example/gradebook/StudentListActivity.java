package com.example.gradebook;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gradebook.adapter.StudentAdapter;
import com.example.gradebook.db.StudentDao;
import com.example.gradebook.model.Student;
import com.example.gradebook.util.Actions;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

/** 学生列表页：查看/新增/修改/删除/查询 完整闭环，动态注册广播刷新 */
public class StudentListActivity extends BaseActivity {

    public static final String EXTRA_STUDENT_ID = "student_id";
    private static final int REQ_EDIT = 1;

    private StudentDao dao;
    private StudentAdapter adapter;
    private RecyclerView rv;
    private List<Student> data;
    private BroadcastReceiver receiver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_list);
        setTitle("学生信息管理");
        dao = new StudentDao(this);

        rv = findViewById(R.id.recyclerView);
        rv.setLayoutManager(new LinearLayoutManager(this));
        loadData();

        adapter.setOnItemClick((s, pos) -> {
            Intent i = new Intent(this, StudentDetailActivity.class);
            i.putExtra(EXTRA_STUDENT_ID, s.getId());
            startActivity(i);
        });
        adapter.setOnItemLongClick((s, pos) -> confirmDelete(s));

        ((FloatingActionButton) findViewById(R.id.fabAdd)).setOnClickListener(v -> {
            startActivityForResult(new Intent(this, StudentEditActivity.class), REQ_EDIT);
        });

        EditText etSearch = findViewById(R.id.etSearch);
        ((Button) findViewById(R.id.btnSearch)).setOnClickListener(v -> {
            String kw = etSearch.getText().toString().trim();
            data = kw.isEmpty() ? dao.queryAll() : dao.search(kw);
            adapter = new StudentAdapter(data);
            wireAdapter();
            rv.setAdapter(adapter);
        });

        // 动态注册广播接收者：数据变更后自动刷新
        receiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context c, Intent i) { loadData(); }
        };
        registerReceiver(receiver, new IntentFilter(Actions.DATA_CHANGED));
    }

    private void wireAdapter() {
        adapter.setOnItemClick((s, pos) -> {
            Intent i = new Intent(this, StudentDetailActivity.class);
            i.putExtra(EXTRA_STUDENT_ID, s.getId());
            startActivity(i);
        });
        adapter.setOnItemLongClick((s, pos) -> confirmDelete(s));
    }

    private void loadData() {
        data = dao.queryAll();
        adapter = new StudentAdapter(data);
        wireAdapter();
        rv.setAdapter(adapter);
    }

    private void confirmDelete(Student s) {
        new AlertDialog.Builder(this)
                .setTitle("删除确认")
                .setMessage("确定删除学生「" + s.getName() + "」吗？其成绩记录也会一并删除。")
                .setPositiveButton("确定", (d, w) -> {
                    dao.delete(s.getId());
                    sendBroadcast(new Intent(Actions.DATA_CHANGED).putExtra("msg", "删除学生"));
                    loadData();
                    Toast.makeText(this, "已删除", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("取消", null)
                .show();
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == REQ_EDIT && res == RESULT_OK && data != null && data.getBooleanExtra("changed", false)) {
            sendBroadcast(new Intent(Actions.DATA_CHANGED).putExtra("msg", "学生信息变更"));
            loadData();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (receiver != null) unregisterReceiver(receiver);
    }
}
