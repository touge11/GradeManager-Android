package com.example.gradebook.model;

import java.io.Serializable;

/** 学生实体，对应 student 表 */
public class Student implements Serializable {
    private long id;
    private String sno;     // 学号
    private String name;    // 姓名
    private String major;   // 专业

    public Student() {}

    public Student(long id, String sno, String name, String major) {
        this.id = id;
        this.sno = sno;
        this.name = name;
        this.major = major;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getSno() { return sno; }
    public void setSno(String sno) { this.sno = sno; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getMajor() { return major; }
    public void setMajor(String major) { this.major = major; }

    @Override
    public String toString() { return name + "  " + sno; }
}
