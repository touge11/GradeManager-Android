package com.example.gradebook.service;

import android.app.Service;
import android.content.Intent;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

import com.example.gradebook.db.GradeDao;
import com.example.gradebook.util.Actions;

/**
 * 后台统计服务（第8章 Started Service）：
 * 启动后延迟执行一次"不及格人数统计"并通过 Toast 报告，
 * 演示 Service 的 onCreate/onStartCommand/onDestroy 生命周期。
 */
public class StatService extends Service {
    private static final String TAG = "StatService";
    private Handler handler;

    @Override
    public void onCreate() {
        super.onCreate();
        Log.d(TAG, "onCreate: 服务创建");
        handler = new Handler(Looper.getMainLooper());
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.d(TAG, "onStartCommand: 开始一次后台统计");
        // 模拟异步后台任务：1.5 秒后统计不及格人数
        handler.postDelayed(() -> {
            GradeDao dao = new GradeDao(this);
            int fail = 0;
            for (com.example.gradebook.model.Grade g : dao.queryAll()) {
                int passLine = getSharedPreferences(Actions.Prefs.NAME, MODE_PRIVATE)
                        .getInt(Actions.Prefs.KEY_PASS_LINE, Actions.Prefs.DEFAULT_PASS_LINE);
                if (g.getScore() < passLine) fail++;
            }
            Toast.makeText(this, "后台统计完成：不及格 " + fail + " 人次", Toast.LENGTH_LONG).show();
            stopSelf(); // 任务完成后自我停止，避免常驻耗电
        }, 1500);
        return START_NOT_STICKY;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy: 服务销毁");
        if (handler != null) handler.removeCallbacksAndMessages(null);
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null; // 纯 Started Service，不提供绑定
    }
}
