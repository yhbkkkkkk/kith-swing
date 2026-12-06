package com.kith.dao;

import com.kith.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * 用户表 DAO：全部使用原生 JDBC（PreparedStatement + ResultSet）
 */
public class UserDao {

    private User mapRow(ResultSet rs) throws SQLException {
        User u = new User();
        u.setId(rs.getLong("id"));
        u.setStudentNo(rs.getString("student_no"));
        u.setPassword(rs.getString("password"));
        u.setNickname(rs.getString("nickname"));
        u.setCollege(rs.getString("college"));
        u.setGrade(rs.getString("grade"));
        u.setMajor(rs.getString("major"));
        u.setRole(rs.getInt("role"));
        u.setCreditScore(rs.getInt("credit_score"));
        u.setWechat(rs.getString("wechat"));
        return u;
    }

    /** 按学号查询，登录用 */
    public User findByStudentNo(String studentNo) {
        String sql = "SELECT * FROM users WHERE student_no = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, studentNo);
            rs = ps.executeQuery();
            if (rs.next()) {
                return mapRow(rs);
            }
            return null;
        } catch (SQLException e) {
            throw new RuntimeException("查询用户失败：" + e.getMessage(), e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }

    /** 按主键查询 */
    public User findById(long id) {
        String sql = "SELECT * FROM users WHERE id = ?";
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
            throw new RuntimeException("查询用户失败：" + e.getMessage(), e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }

    /** 新增用户，返回自增主键 */
    public long insert(User user) {
        String sql = "INSERT INTO users (student_no, password, nickname, college, grade, major, role, credit_score, wechat) "
                + "VALUES (?, ?, ?, ?, ?, ?, 0, 100, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet keys = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, user.getStudentNo());
            ps.setString(2, user.getPassword());
            ps.setString(3, user.getNickname());
            ps.setString(4, user.getCollege());
            ps.setString(5, user.getGrade());
            ps.setString(6, user.getMajor());
            ps.setString(7, user.getWechat());
            ps.executeUpdate();
            keys = ps.getGeneratedKeys();
            if (keys.next()) {
                return keys.getLong(1);
            }
            return -1;
        } catch (SQLException e) {
            throw new RuntimeException("注册失败：" + e.getMessage(), e);
        } finally {
            DBUtil.close(keys, ps, conn);
        }
    }

    /** 用户总数，大厅统计用 */
    public int countAll() {
        String sql = "SELECT COUNT(*) FROM users";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new RuntimeException("统计用户失败", e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }

    /** 全部用户，后台/管理用 */
    public List<User> findAll() {
        String sql = "SELECT * FROM users ORDER BY id";
        List<User> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("查询用户列表失败", e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }
}
