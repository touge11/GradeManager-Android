package com.example.gradebook.db;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.gradebook.model.Student;

import java.util.ArrayList;
import java.util.List;

/** 学生表数据访问对象：封装增删改查与关键字搜索 */
public class StudentDao {
    private final DBHelper helper;

    public StudentDao(Context context) {
        helper = new DBHelper(context);
    }

    public long insert(Student s) {
        SQLiteDatabase db = helper.getWritableDatabase();
        return db.insert("student", null, CV(s));
    }

    public int update(Student s) {
        SQLiteDatabase db = helper.getWritableDatabase();
        return db.update("student", CV(s), "id=?", new String[]{String.valueOf(s.getId())});
    }

    /** 删除学生：先手动删其成绩，再删学生（保证无孤儿记录） */
    public int delete(long id) {
        SQLiteDatabase db = helper.getWritableDatabase();
        db.delete("grade", "student_id=?", new String[]{String.valueOf(id)});
        return db.delete("student", "id=?", new String[]{String.valueOf(id)});
    }

    public Student findById(long id) {
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = db.query("student", null, "id=?", new String[]{String.valueOf(id)}, null, null, null);
        Student s = null;
        if (c.moveToFirst()) s = fromCursor(c);
        c.close();
        return s;
    }

    public List<Student> queryAll() {
        return query("1=1", null);
    }

    /** 按学号或姓名模糊搜索（第4章 Intent 传值给列表页后执行） */
    public List<Student> search(String keyword) {
        return query("name LIKE ? OR sno LIKE ?", new String[]{"%" + keyword + "%", "%" + keyword + "%"});
    }

    private List<Student> query(String where, String[] args) {
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = db.query("student", null, where, args, null, null, "id DESC");
        List<Student> list = new ArrayList<>();
        while (c.moveToNext()) list.add(fromCursor(c));
        c.close();
        return list;
    }

    private android.content.ContentValues CV(Student s) {
        android.content.ContentValues cv = new android.content.ContentValues();
        cv.put("sno", s.getSno());
        cv.put("name", s.getName());
        cv.put("major", s.getMajor());
        return cv;
    }

    private Student fromCursor(Cursor c) {
        return new Student(
                c.getLong(c.getColumnIndexOrThrow("id")),
                c.getString(c.getColumnIndexOrThrow("sno")),
                c.getString(c.getColumnIndexOrThrow("name")),
                c.getString(c.getColumnIndexOrThrow("major")));
    }
}
