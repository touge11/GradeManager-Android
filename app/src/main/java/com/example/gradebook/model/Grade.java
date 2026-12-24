package com.example.gradebook.model;

import java.io.Serializable;

/** 成绩实体，对应 grade 表。studentName/courseName 为联表查询得到的冗余展示字段 */
public class Grade implements Serializable {
    private long id;
    private long studentId;
    private long courseId;
    private double score;       // 分数
    private String semester;    // 学期
    private String studentName; // 联表带出
    private String courseName;  // 联表带出

    public Grade() {}

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getStudentId() { return studentId; }
    public void setStudentId(long studentId) { this.studentId = studentId; }
    public long getCourseId() { return courseId; }
    public void setCourseId(long courseId) { this.courseId = courseId; }
    public double getScore() { return score; }
    public void setScore(double score) { this.score = score; }
    public String getSemester() { return semester; }
    public void setSemester(String semester) { this.semester = semester; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }
}
