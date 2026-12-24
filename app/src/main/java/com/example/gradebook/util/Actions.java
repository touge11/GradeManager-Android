package com.example.gradebook.util;

/** 全局常量：广播 Action 与设置项 Key，集中管理避免硬编码散落 */
public final class Actions {
    public static final String DATA_CHANGED = "com.example.gradebook.DATA_CHANGED";

    private Actions() {}

    /** 设置页 Prefs 的键名与默认值 */
    public static final class Prefs {
        public static final String NAME = "grade_settings";
        public static final String KEY_PASS_LINE = "pass_line";   // 及格线
        public static final String KEY_DARK_MODE = "dark_mode";   // 深色模式
        public static final int DEFAULT_PASS_LINE = 60;
    }
}
