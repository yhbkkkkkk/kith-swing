package com.kith.ui.widget;

import java.awt.Color;
import java.awt.Font;

/**
 * 全局视觉主题：Kith 品牌色板与字体
 * 集中管理颜色常量，界面各组件统一引用
 */
public class Theme {
    // 纸面与墨色
    public static final Color PAPER = new Color(0xFA, 0xF8, 0xF3);
    public static final Color INK = new Color(0x0B, 0x12, 0x10);
    public static final Color INK2 = new Color(0x3A, 0x45, 0x40);
    public static final Color MUTED = new Color(0x7A, 0x82, 0x7D);
    public static final Color LINE = new Color(0x0B, 0x12, 0x10, 22);
    public static final Color WHITE = Color.WHITE;

    // 品牌绿
    public static final Color GREEN = new Color(0x0E, 0x9F, 0x6E);
    public static final Color GREEN_DEEP = new Color(0x0B, 0x6E, 0x4E);
    public static final Color GREEN_SOFT = new Color(0xE3, 0xF6, 0xEF);

    // 心动玫瑰色
    public static final Color ROSE = new Color(0xC2, 0x55, 0x6F);
    public static final Color ROSE_DEEP = new Color(0x8E, 0x3A, 0x50);
    public static final Color ROSE_SOFT = new Color(0xFB, 0xEE, 0xF1);

    // 类型主题色数组，与 PostService.TYPES 下标对应
    private static final Color[] TYPE_COLORS = {
            new Color(0xE8, 0x83, 0x3A), // MEAL 暖橙
            new Color(0x2F, 0x6F, 0xB0), // STUDY 蓝
            new Color(0x0E, 0x9F, 0x6E), // SPORT 绿
            new Color(0x6D, 0x4A, 0xC4), // GAME 紫
            new Color(0x1F, 0x9C, 0x9E), // TRAVEL 青
            new Color(0x8A, 0x7A, 0x66)  // OTHER 卡其
    };

    public static Color typeColor(String type) {
        String[] types = {"MEAL", "STUDY", "SPORT", "GAME", "TRAVEL", "OTHER"};
        for (int i = 0; i < types.length; i++) {
            if (types[i].equals(type)) {
                return TYPE_COLORS[i];
            }
        }
        return TYPE_COLORS[5];
    }

    public static Font font(int style, int size) {
        return new Font("PingFang SC", style, size);
    }

    public static Font regular(int size) {
        return font(Font.PLAIN, size);
    }

    public static Font bold(int size) {
        return font(Font.BOLD, size);
    }
}
