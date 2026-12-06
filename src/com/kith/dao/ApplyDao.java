package com.kith.dao;

import com.kith.model.Apply;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 申请表 DAO
 */
public class ApplyDao {

    private Apply mapRow(ResultSet rs) throws SQLException {
        Apply a = new Apply();
        a.setId(rs.getLong("id"));
        a.setPostId(rs.getLong("post_id"));
        a.setUserId(rs.getLong("user_id"));
        a.setUserNickname(rs.getString("user_nickname"));
        a.setMessage(rs.getString("message"));
        a.setStatus(rs.getString("status"));
        try {
            a.setPostTitle(rs.getString("post_title"));
        } catch (SQLException ignored) {
            // 不含该列的查询忽略
        }
        return a;
    }

    /** 提交申请；唯一索引冲突时返回 false（重复申请） */
    public boolean insert(Apply apply) {
        String sql = "INSERT INTO applies (post_id, user_id, user_nickname, message) VALUES (?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setLong(1, apply.getPostId());
            ps.setLong(2, apply.getUserId());
            ps.setString(3, apply.getUserNickname());
            ps.setString(4, apply.getMessage());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                return false;
            }
            throw new RuntimeException("提交申请失败：" + e.getMessage(), e);
        } finally {
            DBUtil.close(ps, conn);
        }
    }

    /** 查询某帖子下的全部申请，按状态和时间排序 */
    public List<Apply> findByPost(long postId) {
        String sql = "SELECT * FROM applies WHERE post_id = ? ORDER BY status, id";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setLong(1, postId);
            rs = ps.executeQuery();
            List<Apply> list = new ArrayList<>();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("查询申请失败", e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }

    /** 查询某用户发出的全部申请，联表带出帖子标题 */
    public List<Apply> findByUser(long userId) {
        String sql = "SELECT a.*, p.title AS post_title FROM applies a "
                + "LEFT JOIN buddy_post p ON a.post_id = p.id WHERE a.user_id = ? ORDER BY a.id DESC";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setLong(1, userId);
            rs = ps.executeQuery();
            List<Apply> list = new ArrayList<>();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("查询我的申请失败", e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }

    /** 更新申请状态：同意/拒绝 */
    public void updateStatus(long applyId, String status) {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            updateStatus(conn, applyId, status);
        } catch (SQLException e) {
            throw new RuntimeException("更新申请状态失败", e);
        } finally {
            DBUtil.close(conn);
        }
    }

    /** 事务版：使用外部传入的同一条连接 */
    public void updateStatus(Connection conn, long applyId, String status) throws SQLException {
        String sql = "UPDATE applies SET status = ? WHERE id = ?";
        PreparedStatement ps = null;
        try {
            ps = conn.prepareStatement(sql);
            ps.setString(1, status);
            ps.setLong(2, applyId);
            ps.executeUpdate();
        } finally {
            DBUtil.close(ps);
        }
    }

    public Apply findById(long applyId) {
        String sql = "SELECT * FROM applies WHERE id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setLong(1, applyId);
            rs = ps.executeQuery();
            return rs.next() ? mapRow(rs) : null;
        } catch (SQLException e) {
            throw new RuntimeException("查询申请失败", e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }
}
