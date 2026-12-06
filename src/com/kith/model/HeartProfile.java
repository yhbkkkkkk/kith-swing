package com.kith.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 心动角画像实体类：对应 heart_profile 表
 */
public class HeartProfile {
    private long userId;
    private String nickname;
    private String mbti;
    private String interests;
    private int height;
    private String hometown;
    private String bio;
    private String college;
    private String grade;
    private String wechat;
    private int matchScore;
    private List<String> scoreReasons = new ArrayList<>();
    private boolean liked;
    private boolean matched;

    /** 把逗号分隔的字符串拆成兴趣集合，演示字符串处理与集合 */
    public List<String> interestList() {
        if (interests == null || interests.isEmpty()) {
            return new ArrayList<>();
        }
        return Arrays.asList(interests.split(","));
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getMbti() {
        return mbti;
    }

    public void setMbti(String mbti) {
        this.mbti = mbti;
    }

    public String getInterests() {
        return interests;
    }

    public void setInterests(String interests) {
        this.interests = interests;
    }

    public int getHeight() {
        return height;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    public String getHometown() {
        return hometown;
    }

    public void setHometown(String hometown) {
        this.hometown = hometown;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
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

    public String getWechat() {
        return wechat;
    }

    public void setWechat(String wechat) {
        this.wechat = wechat;
    }

    public int getMatchScore() {
        return matchScore;
    }

    public void setMatchScore(int matchScore) {
        this.matchScore = matchScore;
    }

    public List<String> getScoreReasons() {
        return scoreReasons;
    }

    public void setScoreReasons(List<String> scoreReasons) {
        this.scoreReasons = scoreReasons;
    }

    public boolean isLiked() {
        return liked;
    }

    public void setLiked(boolean liked) {
        this.liked = liked;
    }

    public boolean isMatched() {
        return matched;
    }

    public void setMatched(boolean matched) {
        this.matched = matched;
    }
}
