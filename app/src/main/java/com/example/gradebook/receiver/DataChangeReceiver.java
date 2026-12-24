package com.example.gradebook.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

import com.example.gradebook.util.Actions;

/**
 * 数据变更广播接收者（第7章）：
 * 在 Manifest 静态注册。增删改数据后发送广播，
 * 各列表页动态注册的接收者收到后刷新；本接收者给出全局提示。
 */
public class DataChangeReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (Actions.DATA_CHANGED.equals(intent.getAction())) {
            String msg = intent.getStringExtra("msg");
            Toast.makeText(context, "数据已更新：" + (msg == null ? "列表已刷新" : msg),
                    Toast.LENGTH_SHORT).show();
        }
    }
}
