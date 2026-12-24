package com.example.gradebook;

import android.os.Bundle;
import android.widget.TextView;

/** 关于页：版权说明，含开发者姓名与学号 */
public class AboutActivity extends BaseActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);
        setTitle("关于");
        ((TextView) findViewById(R.id.tvAuthor)).setText(
                "版权说明\n\n开发作者：王玺博\n学号：202434071949\n班级：240719\n\n"
                        + "本软件为《移动应用开发技术》课程设计作品，独立完成。");
    }
}
