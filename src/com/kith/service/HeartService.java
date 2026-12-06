package com.kith.service;

import com.kith.dao.HeartDao;
import com.kith.model.HeartProfile;

import java.util.ArrayList;
import java.util.List;

/**
 * 心动角业务服务：可解释匹配度算法 + 双向心动
 * 算法：基础分40 + 共同兴趣 + MBTI四维 + 同年级/同学院/同乡，封顶100
 */
public class HeartService {
    private final HeartDao heartDao = new HeartDao();

    /** 给当前用户列出全部开放画像，并计算匹配度与心动状态 */
    public List<HeartProfile> listForViewer(long myUserId) {
        HeartProfile me = heartDao.findProfile(myUserId);
        List<HeartProfile> all = heartDao.findAllOpen();
        List<HeartProfile> result = new ArrayList<>();
        for (int i = 0; i < all.size(); i++) {
            HeartProfile other = all.get(i);
            if (other.getUserId() == myUserId) {
                continue;
            }
            if (me != null) {
                int score = computeScore(me, other);
                other.setMatchScore(score);
            } else {
                other.setMatchScore(40);
                other.getScoreReasons().add("完善自己的画像后可获得精准匹配分析");
            }
            boolean iLiked = heartDao.existsLike(myUserId, other.getUserId());
            boolean heLiked = heartDao.existsLike(other.getUserId(), myUserId);
            other.setLiked(iLiked);
            other.setMatched(iLiked && heLiked);
            result.add(other);
        }
        // 匹配度高的排在前面（冒泡排序演示循环与比较）
        for (int i = 0; i < result.size() - 1; i++) {
            for (int j = 0; j < result.size() - 1 - i; j++) {
                if (result.get(j).getMatchScore() < result.get(j + 1).getMatchScore()) {
                    HeartProfile tmp = result.get(j);
                    result.set(j, result.get(j + 1));
                    result.set(j + 1, tmp);
                }
            }
        }
        return result;
    }

    /** 计算匹配度并生成可解释的加分原因 */
    public int computeScore(HeartProfile me, HeartProfile other) {
        int score = 40;
        List<String> reasons = other.getScoreReasons();

        // 共同兴趣：每个 +8，最多算 3 个
        List<String> mine = me.interestList();
        List<String> his = other.interestList();
        int common = 0;
        for (int i = 0; i < mine.size(); i++) {
            for (int j = 0; j < his.size(); j++) {
                if (mine.get(i).trim().equalsIgnoreCase(his.get(j).trim()) && common < 3) {
                    common++;
                    score += 8;
                    reasons.add("共同兴趣「" + mine.get(i).trim() + "」 +8");
                }
            }
        }

        // MBTI 四维：相同 +4，不同 +2
        if (me.getMbti() != null && other.getMbti() != null
                && me.getMbti().length() == 4 && other.getMbti().length() == 4) {
            for (int k = 0; k < 4; k++) {
                if (me.getMbti().charAt(k) == other.getMbti().charAt(k)) {
                    score += 4;
                } else {
                    score += 2;
                }
            }
            reasons.add("MBTI 人格维度匹配 +" + mbtiPart(me, other));
        }

        // 同年级 +6
        if (me.getGrade() != null && me.getGrade().equals(other.getGrade())) {
            score += 6;
            reasons.add("同年级 +6");
        }
        // 同学院 +4
        if (me.getCollege() != null && me.getCollege().equals(other.getCollege())) {
            score += 4;
            reasons.add("同学院 +4");
        }
        // 同乡 +10
        if (me.getHometown() != null && me.getHometown().equals(other.getHometown())) {
            score += 10;
            reasons.add("来自同一个家乡 +10");
        }

        if (score > 100) {
            score = 100;
        }
        return score;
    }

    private int mbtiPart(HeartProfile me, HeartProfile other) {
        int part = 0;
        for (int k = 0; k < 4; k++) {
            part += (me.getMbti().charAt(k) == other.getMbti().charAt(k)) ? 4 : 2;
        }
        return part;
    }

    /** 送出心动，返回是否已双向心动 */
    public boolean like(long myUserId, long targetUserId) {
        if (heartDao.existsLike(myUserId, targetUserId)) {
            return heartDao.existsLike(targetUserId, myUserId);
        }
        heartDao.insertLike(myUserId, targetUserId);
        return heartDao.existsLike(targetUserId, myUserId);
    }

    /** 我的双向心动列表，只有匹配成功才返回微信号 */
    public List<HeartProfile> matches(long myUserId) {
        List<HeartProfile> all = listForViewer(myUserId);
        List<HeartProfile> matched = new ArrayList<>();
        for (HeartProfile h : all) {
            if (h.isMatched()) {
                matched.add(h);
            }
        }
        return matched;
    }

    public HeartProfile myProfile(long myUserId) {
        return heartDao.findProfile(myUserId);
    }

    public void updateProfile(HeartProfile profile) {
        heartDao.updateProfile(profile);
    }
}
