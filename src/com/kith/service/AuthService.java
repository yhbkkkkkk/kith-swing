package com.kith.service;

import com.kith.dao.UserDao;
import com.kith.model.User;

import java.security.MessageDigest;

/**
 * 认证服务：注册、登录
 * 技术点：SHA-256 摘要加密、业务校验、运算符与流程控制
 */
public class AuthService {
    private final UserDao userDao = new UserDao();

    /** 对明文密码做 SHA-256 哈希，返回十六进制字符串 */
    public static String sha256(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(input.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < bytes.length; i++) {
                String hex = Integer.toHexString(bytes[i] & 0xff);
                if (hex.length() == 1) {
                    sb.append('0');
                }
                sb.append(hex);
            }
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException("密码加密失败", e);
        }
    }

    /** 登录：学号存在且密码哈希一致才返回用户对象 */
    public User login(String studentNo, String rawPassword) {
        if (studentNo == null || studentNo.trim().isEmpty() || rawPassword == null || rawPassword.isEmpty()) {
            throw new IllegalArgumentException("学号和密码不能为空");
        }
        User user = userDao.findByStudentNo(studentNo.trim());
        if (user == null) {
            throw new IllegalArgumentException("学号不存在，请先注册");
        }
        if (!user.getPassword().equals(sha256(rawPassword))) {
            throw new IllegalArgumentException("密码错误，请重试");
        }
        return user;
    }

    /** 注册：校验学号格式与重复，写入新用户 */
    public User register(String studentNo, String rawPassword, String nickname,
                         String college, String grade, String wechat) {
        if (studentNo == null || studentNo.trim().length() < 6) {
            throw new IllegalArgumentException("学号至少 6 位");
        }
        if (rawPassword == null || rawPassword.length() < 6) {
            throw new IllegalArgumentException("密码至少 6 位");
        }
        if (nickname == null || nickname.trim().isEmpty()) {
            throw new IllegalArgumentException("昵称不能为空");
        }
        if (userDao.findByStudentNo(studentNo.trim()) != null) {
            throw new IllegalArgumentException("该学号已注册，直接登录即可");
        }
        User user = new User();
        user.setStudentNo(studentNo.trim());
        user.setPassword(sha256(rawPassword));
        user.setNickname(nickname.trim());
        user.setCollege(college);
        user.setGrade(grade);
        user.setWechat(wechat);
        long id = userDao.insert(user);
        user.setId(id);
        return user;
    }
}
