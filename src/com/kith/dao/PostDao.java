package com.kith.dao;

import com.kith.model.BuddyPost;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * 招募帖表 DAO
 */
public class PostDao {

    private BuddyPost mapRow(ResultSet rs) throws SQLException {
        BuddyPost p = new BuddyPost();
        p.setId(rs.getLong("id"));
        p.setOwnerId(rs.getLong("owner_id"));
        p.setOwnerNickname(rs.getString("owner_nickname"));
        p.setTitle(rs.getString("title"));
        p.setType(rs.getString("type"));
        p.setLocation(rs.getString("location"));
        p.setMeetTime(rs.getString("meet_time"));
        p.setContent(rs.getString("content"));
        p.setNeedCount(rs.getInt("need_count"));
        p.setJoinedCount(rs.getInt("joined_count"));
        p.setStatus(rs.getString("status"));
        p.setVersion(rs.getInt("version"));
        return p;
    }

    /**
     * 条件查询大厅帖子：类型 + 关键词，动态拼接 SQL
     * 排序规则：剩余名额少的优先，同等剩余按发布时间倒序
     */
    public List<BuddyPost> findHall(String type, String keyword) {
        StringBuilder sql = new StringBuilder("SELECT * FROM buddy_post WHERE status <> 'CLOSED'");
        List<Object> params = new ArrayList<>();
        if (type != null && !type.isEmpty() && !"ALL".equals(type)) {
            sql.append(" AND type = ?");
            params.add(type);
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND (title LIKE ? OR location LIKE ? OR content LIKE ?)");
            String like = "%" + keyword.trim() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
        }
        sql.append(" ORDER BY (need_count - joined_count) ASC, created_at DESC");

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql.toString());
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            rs = ps.executeQuery();
            List<BuddyPost> list = new ArrayList<>();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("查询大厅失败：" + e.getMessage(), e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }

    public BuddyPost findById(long id) {
        String sql = "SELECT * FROM buddy_post WHERE id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setLong(1, id);
            rs = ps.executeQuery();
            return rs.next() ? mapRow(rs) : null;
        } catch (SQLException e) {
            throw new RuntimeException("查询帖子失败", e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }

    public List<BuddyPost> findMine(long ownerId) {
        String sql = "SELECT * FROM buddy_post WHERE owner_id = ? ORDER BY created_at DESC";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setLong(1, ownerId);
            rs = ps.executeQuery();
            List<BuddyPost> list = new ArrayList<>();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("查询我的帖子失败", e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }

    /** 新增帖子，返回自增主键 */
    public long insert(BuddyPost p) {
        String sql = "INSERT INTO buddy_post (owner_id, owner_nickname, title, type, location, meet_time, "
                + "content, need_count, joined_count, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, 1, 'OPEN')";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet keys = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, p.getOwnerId());
            ps.setString(2, p.getOwnerNickname());
            ps.setString(3, p.getTitle());
            ps.setString(4, p.getType());
            ps.setString(5, p.getLocation());
            ps.setString(6, p.getMeetTime());
            ps.setString(7, p.getContent());
            ps.setInt(8, p.getNeedCount());
            ps.executeUpdate();
            keys = ps.getGeneratedKeys();
            return keys.next() ? keys.getLong(1) : -1;
        } catch (SQLException e) {
            throw new RuntimeException("发帖失败：" + e.getMessage(), e);
        } finally {
            DBUtil.close(keys, ps, conn);
        }
    }

    /**
     * 乐观锁方式加入一个名额：只有版本号匹配且未满时才更新成功
     * @return true 表示抢名额成功
     */
    public boolean increaseJoinedCas(long postId, int version) {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            return increaseJoinedCas(conn, postId, version);
        } catch (SQLException e) {
            throw new RuntimeException("更新名额失败", e);
        } finally {
            DBUtil.close(conn);
        }
    }

    /** 事务版：使用外部传入的同一条连接 */
    public boolean increaseJoinedCas(Connection conn, long postId, int version) throws SQLException {
        String sql = "UPDATE buddy_post SET joined_count = joined_count + 1, version = version + 1 "
                + "WHERE id = ? AND version = ? AND joined_count < need_count";
        PreparedStatement ps = null;
        try {
            ps = conn.prepareStatement(sql);
            ps.setLong(1, postId);
            ps.setInt(2, version);
            return ps.executeUpdate() == 1;
        } finally {
            DBUtil.close(ps);
        }
    }

    /** 满员后置为 FULL 状态 */
    public void markFullIfNeeded(long postId) {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            markFullIfNeeded(conn, postId);
        } catch (SQLException e) {
            throw new RuntimeException("更新状态失败", e);
        } finally {
            DBUtil.close(conn);
        }
    }

    /** 事务版：满员后置为 FULL 状态 */
    public void markFullIfNeeded(Connection conn, long postId) throws SQLException {
        String sql = "UPDATE buddy_post SET status = 'FULL' WHERE id = ? AND joined_count >= need_count";
        PreparedStatement ps = null;
        try {
            ps = conn.prepareStatement(sql);
            ps.setLong(1, postId);
            ps.executeUpdate();
        } finally {
            DBUtil.close(ps);
        }
    }

    public void close(long postId) {
        String sql = "UPDATE buddy_post SET status = 'CLOSED' WHERE id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setLong(1, postId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("关闭帖子失败", e);
        } finally {
            DBUtil.close(ps, conn);
        }
    }

    /** 按状态统计帖子数量 */
    public int countByStatus(String status) {
        String sql = "SELECT COUNT(*) FROM buddy_post WHERE status = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, status);
            rs = ps.executeQuery();
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new RuntimeException("统计帖子失败", e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }
}
