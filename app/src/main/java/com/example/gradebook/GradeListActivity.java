package com.example.gradebook;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gradebook.adapter.GradeAdapter;
import com.example.gradebook.db.GradeDao;
import com.example.gradebook.model.Grade;
import com.example.gradebook.util.Actions;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

/** 成绩列表页：区间查询与排序、增删改、广播刷新 */
public class GradeListActivity extends BaseActivity {

    private static final int REQ_EDIT = 3;
    private GradeDao dao;
    private RecyclerView rv;
    private EditText etMin, etMax;
    private BroadcastReceiver receiver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_grade_list);
        setTitle("成绩信息管理");
        dao = new GradeDao(this);
        etMin = findViewById(R.id.etMin);
        etMax = findViewById(R.id.etMax);

        rv = findViewById(R.id.recyclerView);
        rv.setLayoutManager(new LinearLayoutManager(this));
        loadData(dao.queryAll());

        ((FloatingActionButton) findViewById(R.id.fabAdd)).setOnClickListener(v ->
                startActivityForResult(new Intent(this, GradeEditActivity.class), REQ_EDIT));

        ((Button) findViewById(R.id.btnFilter)).setOnClickListener(v -> {
            String minS = etMin.getText().toString().trim();
            String maxS = etMax.getText().toString().trim();
            double min = minS.isEmpty() ? 0 : Double.parseDouble(minS);
            double max = maxS.isEmpty() ? 100 : Double.parseDouble(maxS);
            if (min > max) {
                Toast.makeText(this, "最低分不能大于最高分", Toast.LENGTH_SHORT).show();
                return;
            }
            // 按分数降序展示区间结果
            loadData(dao.queryByRange(min, max, false));
            Toast.makeText(this, "查询 " + min + "~" + max + " 分，共 " + dao.queryByRange(min, max, false).size() + " 条",
                    Toast.LENGTH_SHORT).show();
        });

        receiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context c, Intent i) { loadData(dao.queryAll()); }
        };
        registerReceiver(receiver, new IntentFilter(Actions.DATA_CHANGED));
    }

    private void loadData(List<Grade> list) {
        SharedPreferences sp = getSharedPreferences(Actions.Prefs.NAME, MODE_PRIVATE);
        int passLine = sp.getInt(Actions.Prefs.KEY_PASS_LINE, Actions.Prefs.DEFAULT_PASS_LINE);
        GradeAdapter adapter = new GradeAdapter(list, passLine);
        adapter.setOnItemClick((g, pos) -> {
            Intent i = new Intent(this, GradeEditActivity.class);
            i.putExtra(GradeEditActivity.EXTRA_GRADE, g);
            startActivityForResult(i, REQ_EDIT);
        });
        adapter.setOnItemLongClick((g, pos) -> confirmDelete(g));
        rv.setAdapter(adapter);
    }

    private void confirmDelete(Grade g) {
        new AlertDialog.Builder(this)
                .setTitle("删除确认")
                .setMessage("确定删除这条成绩记录吗？\n" + g.getStudentName() + " - "
                        + g.getCourseName() + " - " + (int) g.getScore() + "分")
                .setPositiveButton("确定", (d, w) -> {
                    dao.delete(g.getId());
                    sendBroadcast(new Intent(Actions.DATA_CHANGED).putExtra("msg", "删除成绩"));
                    loadData(dao.queryAll());
                    Toast.makeText(this, "已删除", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("取消", null)
                .show();
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == REQ_EDIT && res == RESULT_OK) {
            sendBroadcast(new Intent(Actions.DATA_CHANGED).putExtra("msg", "成绩变更"));
            loadData(dao.queryAll());
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (receiver != null) unregisterReceiver(receiver);
    }
}
