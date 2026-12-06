package com.kith.ui.widget;

import javax.swing.JPanel;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * 圆角面板：重写 paintComponent 手绘圆角背景
 * 可设置圆角弧度、底色与描边色
 */
public class RoundedPanel extends JPanel {
    private int arc;
    private java.awt.Color fillColor;
    private java.awt.Color borderColor;

    public RoundedPanel(int arc) {
        this(arc, Theme.WHITE, null);
    }

    public RoundedPanel(int arc, java.awt.Color fillColor, java.awt.Color borderColor) {
        this.arc = arc;
        this.fillColor = fillColor;
        this.borderColor = borderColor;
        setOpaque(false);
    }

    public void setFillColor(java.awt.Color fillColor) {
        this.fillColor = fillColor;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(fillColor);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), arc, arc);
        if (borderColor != null) {
            g2.setColor(borderColor);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
