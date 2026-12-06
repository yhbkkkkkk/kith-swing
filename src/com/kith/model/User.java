package com.kith.model;

/**
 * 用户实体类：对应 MySQL 的 users 表
 * 演示 JavaSE 面向对象：私有属性 + 构造方法 + getter/setter
 */
public class User {
    private long id;
    private String studentNo;
    private String password;
    private String nickname;
    private String college;
    private String grade;
    private String major;
    private int role;
    private int creditScore;
    private String wechat;

    public User() {
    }

    public User(long id, String studentNo, String nickname, String college,
                String grade, int role, int creditScore, String wechat) {
        this.id = id;
        this.studentNo = studentNo;
        this.nickname = nickname;
        this.college = grade;
        this.grade = grade;
        this.role = role;
        this.creditScore = creditScore;
        this.wechat = wechat;
    }

    public boolean isAdmin() {
        return role == 1;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getStudentNo() {
        return studentNo;
    }

    public void setStudentNo(String studentNo) {
        this.studentNo = studentNo;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getCollege() {
        return college;
    }

    public void setCollege(String college) {
        this.college = college;
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }

    public String getMajor() {
        return major;
    }

    public void setMajor(String major) {
        this.major = major;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public int getCreditScore() {
        return creditScore;
    }

    public void setCreditScore(int creditScore) {
        this.creditScore = creditScore;
    }

    public String getWechat() {
        return wechat;
    }

    public void setWechat(String wechat) {
        this.wechat = wechat;
    }
}
