package com.kith;

import com.kith.ui.LoginFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * 程序入口类
 * 技术栈：JavaSE + 原生 JDBC(MySQL) + Swing 图形界面
 */
public class Main {

    public static void main(String[] args) {
        try {
            // 使用系统外观，再由自定义组件统一视觉风格
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // 加载失败则使用默认外观，不影响程序运行
        }
        // SwingUtilities 仅负责把窗口创建放到事件分发线程，业务代码不使用多线程
        SwingUtilities.invokeLater(() -> {
            LoginFrame frame = new LoginFrame();
            frame.setVisible(true);
        });
    }
}
