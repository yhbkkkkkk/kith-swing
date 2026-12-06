package com.kith.ui.widget;

import javax.swing.JButton;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * 现代扁平圆角按钮：手绘背景，支持主按钮/描边/玫瑰三种风格与悬停效果
 */
public class KithButton extends JButton {
    private Color baseColor;
    private Color hoverColor;
    private Color textColor;
    private int arc;
    private boolean hover;
    private boolean outline;

    public KithButton(String text, Color baseColor, Color textColor, boolean outline) {
        super(text);
        this.baseColor = baseColor;
        this.textColor = textColor;
        this.outline = outline;
        this.arc = 14;
        this.hoverColor = baseColor == null ? Theme.GREEN_SOFT : baseColor.darker();
        setFont(Theme.bold(14));
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setForeground(textColor);
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hover = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover = false;
                repaint();
            }
        });
    }

    public void setBaseColor(Color baseColor) {
        this.baseColor = baseColor;
        this.hoverColor = baseColor.darker();
        repaint();
    }

    public void setOutline(boolean outline) {
        this.outline = outline;
        repaint();
    }

    /** 绿色主按钮 */
    public static KithButton primary(String text) {
        return new KithButton(text, Theme.GREEN, Color.WHITE, false);
    }

    /** 描边次按钮 */
    public static KithButton ghost(String text) {
        KithButton b = new KithButton(text, Theme.PAPER, Theme.INK2, true);
        b.hoverColor = Theme.GREEN_SOFT;
        return b;
    }

    /** 玫瑰心动按钮 */
    public static KithButton rose(String text) {
        return new KithButton(text, Theme.ROSE, Color.WHITE, false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Color paint = hover ? hoverColor : baseColor;
        g2.setColor(paint);
        if (outline) {
            g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, arc, arc);
        } else {
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), arc, arc);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
