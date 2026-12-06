package com.kith.dao;

import com.kith.model.HeartProfile;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 心动角 DAO：画像表 + 喜欢表
 */
public class HeartDao {

    private HeartProfile mapRow(ResultSet rs) throws SQLException {
        HeartProfile h = new HeartProfile();
        h.setUserId(rs.getLong("user_id"));
        h.setNickname(rs.getString("nickname"));
        h.setMbti(rs.getString("mbti"));
        h.setInterests(rs.getString("interests"));
        h.setHeight(rs.getInt("height"));
        h.setHometown(rs.getString("hometown"));
        h.setBio(rs.getString("bio"));
        h.setCollege(rs.getString("college"));
        h.setGrade(rs.getString("grade"));
        h.setWechat(rs.getString("wechat"));
        return h;
    }

    /** 查询单个画像（联 users 表取基础信息） */
    public HeartProfile findProfile(long userId) {
        String sql = "SELECT hp.*, u.nickname, u.college, u.grade, u.wechat "
                + "FROM heart_profile hp JOIN users u ON hp.user_id = u.id "
                + "WHERE hp.user_id = ? AND hp.open_flag = 1";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setLong(1, userId);
            rs = ps.executeQuery();
            return rs.next() ? mapRow(rs) : null;
        } catch (SQLException e) {
            throw new RuntimeException("查询心动画像失败", e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }

    /** 全部开放画像 */
    public List<HeartProfile> findAllOpen() {
        String sql = "SELECT hp.*, u.nickname, u.college, u.grade, u.wechat "
                + "FROM heart_profile hp JOIN users u ON hp.user_id = u.id "
                + "WHERE hp.open_flag = 1 ORDER BY hp.user_id";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            List<HeartProfile> list = new ArrayList<>();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("查询心动列表失败", e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }

    /** 是否存在一条心动记录 */
    public boolean existsLike(long fromUser, long toUser) {
        String sql = "SELECT 1 FROM heart_like WHERE from_user = ? AND to_user = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setLong(1, fromUser);
            ps.setLong(2, toUser);
            rs = ps.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            throw new RuntimeException("查询心动记录失败", e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }

    /** 插入一条心动，重复则忽略 */
    public void insertLike(long fromUser, long toUser) {
        String sql = "INSERT IGNORE INTO heart_like (from_user, to_user) VALUES (?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setLong(1, fromUser);
            ps.setLong(2, toUser);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("保存心动失败", e);
        } finally {
            DBUtil.close(ps, conn);
        }
    }

    /** 更新自己的画像 */
    public void updateProfile(HeartProfile h) {
        String sql = "UPDATE heart_profile SET mbti = ?, interests = ?, height = ?, hometown = ?, bio = ? "
                + "WHERE user_id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, h.getMbti());
            ps.setString(2, h.getInterests());
            ps.setInt(3, h.getHeight());
            ps.setString(4, h.getHometown());
            ps.setString(5, h.getBio());
            ps.setLong(6, h.getUserId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("更新画像失败", e);
        } finally {
            DBUtil.close(ps, conn);
        }
    }
}
