package com.kith.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * JDBC 数据库连接工具类
 * 技术点：静态代码块加载驱动、DriverManager 获取连接、URL/账号密码管理
 */
public class DBUtil {
    private static final String URL =
            "jdbc:mysql://localhost:3306/kith?useSSL=false&serverTimezone=Asia/Shanghai&characterEncoding=utf8&allowPublicKeyRetrieval=true";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "";

    static {
        try {
            // 显式加载 MySQL JDBC 驱动类
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("MySQL JDBC 驱动加载失败，请检查 lib 目录", e);
        }
    }

    /** 获取一条数据库连接 */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }

    /** 统一关闭资源，可变参数演示数组用法 */
    public static void close(AutoCloseable... resources) {
        for (int i = 0; i < resources.length; i++) {
            AutoCloseable resource = resources[i];
            if (resource != null) {
                try {
                    resource.close();
                } catch (Exception ignored) {
                    // 关闭异常不影响主流程
                }
            }
        }
    }
}
