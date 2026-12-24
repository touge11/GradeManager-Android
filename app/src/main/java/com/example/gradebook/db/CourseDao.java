package com.example.gradebook.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.gradebook.model.Course;

import java.util.ArrayList;
import java.util.List;

/** 课程表数据访问对象 */
public class CourseDao {
    private final DBHelper helper;

    public CourseDao(Context context) {
        helper = new DBHelper(context);
    }

    public long insert(Course c) {
        SQLiteDatabase db = helper.getWritableDatabase();
        return db.insert("course", null, cv(c));
    }

    public int update(Course c) {
        SQLiteDatabase db = helper.getWritableDatabase();
        return db.update("course", cv(c), "id=?", new String[]{String.valueOf(c.getId())});
    }

    /** 删除课程：先删关联成绩 */
    public int delete(long id) {
        SQLiteDatabase db = helper.getWritableDatabase();
        db.delete("grade", "course_id=?", new String[]{String.valueOf(id)});
        return db.delete("course", "id=?", new String[]{String.valueOf(id)});
    }

    public Course findById(long id) {
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = db.query("course", null, "id=?", new String[]{String.valueOf(id)}, null, null, null);
        Course course = null;
        if (c.moveToFirst()) course = fromCursor(c);
        c.close();
        return course;
    }

    public List<Course> queryAll() {
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = db.query("course", null, null, null, null, null, "id DESC");
        List<Course> list = new ArrayList<>();
        while (c.moveToNext()) list.add(fromCursor(c));
        c.close();
        return list;
    }

    private ContentValues cv(Course c) {
        ContentValues v = new ContentValues();
        v.put("cname", c.getCname());
        v.put("credit", c.getCredit());
        v.put("teacher", c.getTeacher());
        return v;
    }

    private Course fromCursor(Cursor c) {
        return new Course(
                c.getLong(c.getColumnIndexOrThrow("id")),
                c.getString(c.getColumnIndexOrThrow("cname")),
                c.getInt(c.getColumnIndexOrThrow("credit")),
                c.getString(c.getColumnIndexOrThrow("teacher")));
    }
}
