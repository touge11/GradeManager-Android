package com.example.gradebook.model;

import java.io.Serializable;

/** 课程实体，对应 course 表 */
public class Course implements Serializable {
    private long id;
    private String cname;   // 课程名
    private int credit;     // 学分
    private String teacher; // 教师

    public Course() {}

    public Course(long id, String cname, int credit, String teacher) {
        this.id = id;
        this.cname = cname;
        this.credit = credit;
        this.teacher = teacher;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getCname() { return cname; }
    public void setCname(String cname) { this.cname = cname; }
    public int getCredit() { return credit; }
    public void setCredit(int credit) { this.credit = credit; }
    public String getTeacher() { return teacher; }
    public void setTeacher(String teacher) { this.teacher = teacher; }

    @Override
    public String toString() { return cname; }
}
