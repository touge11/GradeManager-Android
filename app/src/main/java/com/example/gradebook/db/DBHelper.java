package com.example.gradebook.db;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * 数据库帮助类：负责建库、建表、版本升级与初始数据。
 * 对应第5章 SQLite 数据库知识点，是整应用数据层的基础。
 */
public class DBHelper extends SQLiteOpenHelper {

    public static final String DB_NAME = "gradebook.db";
    public static final int DB_VERSION = 1;

    // 建表语句：三张表，grade 通过外键关联 student 与 course
    private static final String CREATE_STUDENT =
            "CREATE TABLE student (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "sno TEXT NOT NULL UNIQUE, " +
            "name TEXT NOT NULL, " +
            "major TEXT)";

    private static final String CREATE_COURSE =
            "CREATE TABLE course (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "cname TEXT NOT NULL, " +
            "credit INTEGER DEFAULT 0, " +
            "teacher TEXT)";

    private static final String CREATE_GRADE =
            "CREATE TABLE grade (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "student_id INTEGER NOT NULL, " +
            "course_id INTEGER NOT NULL, " +
            "score REAL NOT NULL, " +
            "semester TEXT, " +
            "FOREIGN KEY(student_id) REFERENCES student(id) ON DELETE CASCADE, " +
            "FOREIGN KEY(course_id) REFERENCES course(id) ON DELETE CASCADE)";

    public DBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_STUDENT);
        db.execSQL(CREATE_COURSE);
        db.execSQL(CREATE_GRADE);
        // 打开外键约束（SQLite 默认关闭），保证主外键关系真正生效
        db.execSQL("PRAGMA foreign_keys = ON");
        insertSeedData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS grade");
        db.execSQL("DROP TABLE IF EXISTS course");
        db.execSQL("DROP TABLE IF EXISTS student");
        onCreate(db);
    }

    /** 插入初始演示数据，便于首次启动即可看到列表与统计效果 */
    private void insertSeedData(SQLiteDatabase db) {
        db.execSQL("INSERT INTO student(sno,name,major) VALUES('202434071949','王玺博','计算机科学与技术')");
        db.execSQL("INSERT INTO student(sno,name,major) VALUES('202434071001','张明','软件工程')");
        db.execSQL("INSERT INTO student(sno,name,major) VALUES('202434071002','李娜','数据科学与大数据技术')");

        db.execSQL("INSERT INTO course(cname,credit,teacher) VALUES('Android移动应用开发',4,'李会娟')");
        db.execSQL("INSERT INTO course(cname,credit,teacher) VALUES('数据结构',4,'王强')");
        db.execSQL("INSERT INTO course(cname,credit,teacher) VALUES('数据库原理',3,'赵敏')");

        db.execSQL("INSERT INTO grade(student_id,course_id,score,semester) VALUES(1,1,92,'2025-2026-1')");
        db.execSQL("INSERT INTO grade(student_id,course_id,score,semester) VALUES(1,2,86,'2025-2026-1')");
        db.execSQL("INSERT INTO grade(student_id,course_id,score,semester) VALUES(1,3,78,'2025-2026-1')");
        db.execSQL("INSERT INTO grade(student_id,course_id,score,semester) VALUES(2,1,88,'2025-2026-1')");
        db.execSQL("INSERT INTO grade(student_id,course_id,score,semester) VALUES(2,2,95,'2025-2026-1')");
        db.execSQL("INSERT INTO grade(student_id,course_id,score,semester) VALUES(3,3,56,'2025-2026-1')");
    }

    @Override
    public void onOpen(SQLiteDatabase db) {
        super.onOpen(db);
        // 每次打开都确保外键开启
        db.execSQL("PRAGMA foreign_keys = ON");
    }
}
