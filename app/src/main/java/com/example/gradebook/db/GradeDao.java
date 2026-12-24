package com.example.gradebook.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.gradebook.model.Grade;

import java.util.ArrayList;
import java.util.List;

/** 成绩表数据访问对象：CRUD + 联表查询 + 聚合与区间查询 */
public class GradeDao {
    private final DBHelper helper;

    // 联表查询基础 SQL：把 student_id/course_id 换成可读的姓名与课程名
    private static final String JOIN_SQL =
            "SELECT g.id _id, g.student_id, g.course_id, g.score, g.semester, " +
            "s.name student_name, c.cname course_name " +
            "FROM grade g JOIN student s ON g.student_id=s.id " +
            "JOIN course c ON g.course_id=c.id ";

    public GradeDao(Context context) {
        helper = new DBHelper(context);
    }

    public long insert(Grade g) {
        SQLiteDatabase db = helper.getWritableDatabase();
        return db.insert("grade", null, cv(g));
    }

    public int update(Grade g) {
        SQLiteDatabase db = helper.getWritableDatabase();
        return db.update("grade", cv(g), "id=?", new String[]{String.valueOf(g.getId())});
    }

    public int delete(long id) {
        SQLiteDatabase db = helper.getWritableDatabase();
        return db.delete("grade", "id=?", new String[]{String.valueOf(id)});
    }

    public Grade findById(long id) {
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = db.rawQuery(JOIN_SQL + " WHERE g.id=?", new String[]{String.valueOf(id)});
        Grade g = null;
        if (c.moveToFirst()) g = fromCursor(c);
        c.close();
        return g;
    }

    public List<Grade> queryAll() {
        return raw(JOIN_SQL + " ORDER BY g.id DESC", null);
    }

    public List<Grade> queryByStudent(long studentId) {
        return raw(JOIN_SQL + " WHERE g.student_id=? ORDER BY g.id DESC",
                new String[]{String.valueOf(studentId)});
    }

    /** 分数区间查询 + 排序：满足"分数区间查询与排序"需求 */
    public List<Grade> queryByRange(double min, double max, boolean asc) {
        String order = asc ? " ASC" : " DESC";
        return raw(JOIN_SQL + " WHERE g.score BETWEEN ? AND ? ORDER BY g.score" + order,
                new String[]{String.valueOf(min), String.valueOf(max)});
    }

    /** 按学生汇总平均分（AVG 聚合 + GROUP BY） */
    public List<String> avgByStudent() {
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT s.name, AVG(g.score) avg_score, COUNT(*) cnt " +
                "FROM grade g JOIN student s ON g.student_id=s.id " +
                "GROUP BY s.id ORDER BY avg_score DESC", null);
        List<String> list = new ArrayList<>();
        while (c.moveToNext()) {
            list.add(c.getString(0) + "  平均分：" +
                    String.format("%.2f", c.getDouble(1)) + "  （" + c.getInt(2) + "门）");
        }
        c.close();
        return list;
    }

    /** 按课程汇总平均分 */
    public List<String> avgByCourse() {
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT c.cname, AVG(g.score) avg_score, COUNT(*) cnt " +
                "FROM grade g JOIN course c ON g.course_id=c.id " +
                "GROUP BY c.id ORDER BY avg_score DESC", null);
        List<String> list = new ArrayList<>();
        while (c.moveToNext()) {
            list.add(c.getString(0) + "  平均分：" +
                    String.format("%.2f", c.getDouble(1)) + "  （" + c.getInt(2) + "人）");
        }
        c.close();
        return list;
    }

    private List<Grade> raw(String sql, String[] args) {
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = db.rawQuery(sql, args);
        List<Grade> list = new ArrayList<>();
        while (c.moveToNext()) list.add(fromCursor(c));
        c.close();
        return list;
    }

    private ContentValues cv(Grade g) {
        ContentValues v = new ContentValues();
        v.put("student_id", g.getStudentId());
        v.put("course_id", g.getCourseId());
        v.put("score", g.getScore());
        v.put("semester", g.getSemester());
        return v;
    }

    private Grade fromCursor(Cursor c) {
        Grade g = new Grade();
        g.setId(c.getLong(c.getColumnIndexOrThrow("_id")));
        g.setStudentId(c.getLong(c.getColumnIndexOrThrow("student_id")));
        g.setCourseId(c.getLong(c.getColumnIndexOrThrow("course_id")));
        g.setScore(c.getDouble(c.getColumnIndexOrThrow("score")));
        g.setSemester(c.getString(c.getColumnIndexOrThrow("semester")));
        g.setStudentName(c.getString(c.getColumnIndexOrThrow("student_name")));
        g.setCourseName(c.getString(c.getColumnIndexOrThrow("course_name")));
        return g;
    }
}
