package com.kith.ui;

import com.kith.model.User;
import com.kith.ui.widget.RoundedPanel;
import com.kith.ui.widget.Theme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * 应用主窗口：深色侧边栏 + 卡片式内容区
 */
public class MainFrame extends JFrame {
    private final User user;
    private final CardLayout contentLayout = new CardLayout();
    private final JPanel content = new JPanel(contentLayout);

    private final HallPanel hallPanel;
    private final PublishPanel publishPanel;
    private final MinePanel minePanel;
    private final HeartPanel heartPanel;
    private final List<NavButton> navButtons = new ArrayList<>();

    public MainFrame(User user) {
        super("Kith · 同频 - 校园搭子匹配平台");
        this.user = user;
        setSize(1280, 820);
        setMinimumSize(new Dimension(1100, 700));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        hallPanel = new HallPanel(this, user);
        publishPanel = new PublishPanel(this, user);
        minePanel = new MinePanel(this, user);
        heartPanel = new HeartPanel(this, user);

        content.add(wrapScroll(hallPanel), "HALL");
        content.add(wrapScroll(publishPanel), "PUBLISH");
        content.add(wrapScroll(minePanel), "MINE");
        content.add(wrapScroll(heartPanel), "HEART");
        content.setBackground(Theme.PAPER);

        add(buildSidebar(), BorderLayout.WEST);
        add(content, BorderLayout.CENTER);

        showCard("HALL");
    }

    private JScrollPane wrapScroll(JPanel panel) {
        JScrollPane scroll = new JScrollPane(panel);
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(8, 0));
        return scroll;
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(224, 0));
        sidebar.setBackground(Theme.INK);
        sidebar.setLayout(new BorderLayout());
        sidebar.setBorder(BorderFactory.createEmptyBorder(26, 18, 22, 18));

        // 品牌区
        JPanel brandBox = new JPanel();
        brandBox.setOpaque(false);
        brandBox.setLayout(new BoxLayout(brandBox, BoxLayout.Y_AXIS));
        JLabel brand = new JLabel("Kith");
        brand.setFont(Theme.bold(30));
        brand.setForeground(Color.WHITE);
        JLabel brandSub = new JLabel("同频 · 校园搭子");
        brandSub.setFont(Theme.regular(12));
        brandSub.setForeground(new Color(255, 255, 255, 150));
        brandBox.add(brand);
        brandBox.add(Box.createVerticalStrut(4));
        brandBox.add(brandSub);

        // 导航区
        JPanel nav = new JPanel();
        nav.setOpaque(false);
        nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));
        addNav(nav, "大厅", "HALL");
        addNav(nav, "发布搭子", "PUBLISH");
        addNav(nav, "我的", "MINE");
        addNav(nav, "心动角", "HEART");

        // 底部用户信息
        JPanel userBox = new RoundedPanel(16, new Color(255, 255, 255, 18), null);
        userBox.setLayout(new BoxLayout(userBox, BoxLayout.Y_AXIS));
        userBox.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        JLabel name = new JLabel(user.getNickname());
        name.setFont(Theme.bold(15));
        name.setForeground(Color.WHITE);
        JLabel info = new JLabel("信用分 " + user.getCreditScore() + "  ·  " + user.getStudentNo());
        info.setFont(Theme.regular(11));
        info.setForeground(new Color(255, 255, 255, 150));
        JLabel logout = new JLabel("退出登录");
        logout.setFont(Theme.regular(12));
        logout.setForeground(Theme.GREEN);
        logout.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logout.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                LoginFrame loginFrame = new LoginFrame();
                loginFrame.setVisible(true);
                dispose();
            }
        });
        userBox.add(name);
        userBox.add(Box.createVerticalStrut(4));
        userBox.add(info);
        userBox.add(Box.createVerticalStrut(8));
        userBox.add(logout);

        sidebar.add(brandBox, BorderLayout.NORTH);
        sidebar.add(nav, BorderLayout.CENTER);
        sidebar.add(userBox, BorderLayout.SOUTH);
        return sidebar;
    }

    private void addNav(JPanel nav, String label, String card) {
        NavButton btn = new NavButton(label, card);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        navButtons.add(btn);
        nav.add(btn);
        nav.add(Box.createVerticalStrut(8));
    }

    /** 切换内容卡片并刷新数据 */
    public void showCard(String card) {
        contentLayout.show(content, card);
        for (NavButton b : navButtons) {
            b.setSelected(b.card.equals(card));
        }
        if ("HALL".equals(card)) {
            hallPanel.refresh();
        } else if ("PUBLISH".equals(card)) {
            publishPanel.refresh();
        } else if ("MINE".equals(card)) {
            minePanel.refresh();
        } else if ("HEART".equals(card)) {
            heartPanel.refresh();
        }
    }

    /** 发布成功后跳转大厅 */
    public void gotoHall() {
        showCard("HALL");
    }

    /** 侧边栏导航按钮：手绘选中底色 */
    private class NavButton extends JPanel {
        private final String card;
        private boolean selected;
        private final JLabel label;

        NavButton(String text, String card) {
            this.card = card;
            setOpaque(false);
            setLayout(new FlowLayout(FlowLayout.LEFT, 10, 9));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            label = new JLabel(text);
            label.setFont(Theme.bold(14));
            add(label);
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    showCard(NavButton.this.card);
                }

                @Override
                public void mouseEntered(MouseEvent e) {
                    if (!selected) {
                        label.setForeground(Theme.GREEN);
                    }
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    if (!selected) {
                        label.setForeground(new Color(255, 255, 255, 200));
                    }
                }
            });
            applyStyle();
        }

        void setSelected(boolean selected) {
            this.selected = selected;
            applyStyle();
        }

        private void applyStyle() {
            label.setForeground(selected ? Color.WHITE : new Color(255, 255, 255, 200));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (selected) {
                g2.setColor(Theme.GREEN);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
