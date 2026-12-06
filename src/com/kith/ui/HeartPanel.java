package com.kith.ui;

import com.kith.model.HeartProfile;
import com.kith.model.User;
import com.kith.service.HeartService;
import com.kith.ui.widget.KithButton;
import com.kith.ui.widget.RoundedPanel;
import com.kith.ui.widget.Theme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Dialog.ModalityType;
import java.awt.Window;
import java.util.List;

/**
 * 心动角面板：匹配度卡片 + 双向心动 + 我的画像编辑
 */
public class HeartPanel extends JPanel {
    private final MainFrame mainFrame;
    private final User user;
    private final HeartService heartService = new HeartService();

    private final JPanel matchPanel = new JPanel();
    private final JPanel listPanel = new JPanel();

    public HeartPanel(MainFrame mainFrame, User user) {
        this.mainFrame = mainFrame;
        this.user = user;
        setBackground(Theme.PAPER);
        setBorder(BorderFactory.createEmptyBorder(30, 36, 40, 36));
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("心动角");
        title.setFont(Theme.bold(32));
        title.setForeground(Theme.INK);
        JLabel tagline = new JLabel("先看灵魂，再决定要不要心动 · 双向心动才解锁联系方式");
        tagline.setFont(Theme.regular(13));
        tagline.setForeground(Theme.MUTED);
        titles.add(title);
        titles.add(Box.createVerticalStrut(4));
        titles.add(tagline);

        KithButton editBtn = KithButton.ghost("编辑我的画像");
        editBtn.addActionListener(e -> openProfileDialog());
        header.add(titles, BorderLayout.WEST);
        header.add(editBtn, BorderLayout.EAST);

        add(header);
        add(Box.createVerticalStrut(20));

        JLabel matchTitle = sectionLabel("我的双向心动");
        add(matchTitle);
        add(Box.createVerticalStrut(10));
        matchPanel.setLayout(new BoxLayout(matchPanel, BoxLayout.Y_AXIS));
        matchPanel.setOpaque(false);
        add(matchPanel);
        add(Box.createVerticalStrut(18));

        add(sectionLabel("灵魂画像"));
        add(Box.createVerticalStrut(10));
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setOpaque(false);
        add(listPanel);
    }

    private JLabel sectionLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.bold(16));
        l.setForeground(Theme.INK);
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    public void refresh() {
        List<HeartProfile> profiles = heartService.listForViewer(user.getId());

        // 双向心动区
        matchPanel.removeAll();
        boolean hasMatch = false;
        for (HeartProfile p : profiles) {
            if (p.isMatched()) {
                hasMatch = true;
                matchPanel.add(matchCard(p));
                matchPanel.add(Box.createVerticalStrut(10));
            }
        }
        if (!hasMatch) {
            matchPanel.add(hint("还没有双向心动，去下面看看有趣的灵魂吧"));
        }

        // 画像列表
        listPanel.removeAll();
        for (HeartProfile p : profiles) {
            listPanel.add(profileCard(p));
            listPanel.add(Box.createVerticalStrut(14));
        }
        revalidate();
        repaint();
    }

    private JPanel matchCard(HeartProfile p) {
        RoundedPanel card = new RoundedPanel(16, Theme.ROSE_SOFT, new java.awt.Color(0xC2, 0x55, 0x6F, 70));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 84));
        card.setBorder(BorderFactory.createEmptyBorder(14, 20, 12, 20));
        card.setLayout(new BorderLayout());
        JLabel name = new JLabel(p.getNickname() + "  ·  " + safe(p.getMbti()) + "  ·  匹配度 " + p.getMatchScore());
        name.setFont(Theme.bold(15));
        name.setForeground(Theme.ROSE_DEEP);
        JLabel wechat = new JLabel("微信号：" + p.getWechat());
        wechat.setFont(Theme.bold(14));
        wechat.setForeground(Theme.INK);
        card.add(name, BorderLayout.WEST);
        card.add(wechat, BorderLayout.EAST);
        return card;
    }

    private JPanel profileCard(HeartProfile p) {
        RoundedPanel card = new RoundedPanel(20, Theme.WHITE, Theme.LINE);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 260));
        card.setBorder(BorderFactory.createEmptyBorder(20, 24, 18, 24));
        card.setLayout(new BorderLayout(20, 0));

        ScoreRing ring = new ScoreRing(p.getMatchScore());
        ring.setPreferredSize(new Dimension(110, 110));

        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        JLabel name = new JLabel(p.getNickname() + "  ·  " + safe(p.getMbti())
                + "  ·  " + safe(p.getHometown()) + "  ·  " + p.getHeight() + "cm");
        name.setFont(Theme.bold(16));
        name.setForeground(Theme.INK);
        JTextArea bio = new JTextArea(p.getBio());
        bio.setEditable(false);
        bio.setLineWrap(true);
        bio.setWrapStyleWord(true);
        bio.setFont(Theme.regular(13));
        bio.setForeground(Theme.INK2);
        bio.setOpaque(false);
        bio.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        StringBuilder reasons = new StringBuilder("<html>");
        List<String> rs = p.getScoreReasons();
        for (int i = 0; i < rs.size(); i++) {
            reasons.append(rs.get(i)).append(i < rs.size() - 1 ? "<br>" : "");
        }
        reasons.append("</html>");
        JLabel reasonLabel = new JLabel(reasons.toString());
        reasonLabel.setFont(Theme.regular(12));
        reasonLabel.setForeground(Theme.GREEN_DEEP);
        info.add(name);
        info.add(Box.createVerticalStrut(8));
        info.add(bio);
        info.add(Box.createVerticalStrut(6));
        info.add(reasonLabel);

        JPanel action = new JPanel();
        action.setOpaque(false);
        action.setLayout(new BoxLayout(action, BoxLayout.Y_AXIS));
        KithButton likeBtn;
        if (p.isMatched()) {
            likeBtn = KithButton.rose("双向心动");
            likeBtn.setEnabled(false);
        } else if (p.isLiked()) {
            likeBtn = KithButton.ghost("已心动·等待");
            likeBtn.setEnabled(false);
        } else {
            likeBtn = KithButton.rose("心动");
            likeBtn.setPreferredSize(new Dimension(110, 44));
            likeBtn.addActionListener(e -> doLike(p));
        }
        action.add(likeBtn);

        card.add(ring, BorderLayout.WEST);
        card.add(info, BorderLayout.CENTER);
        card.add(action, BorderLayout.EAST);
        return card;
    }

    private void doLike(HeartProfile p) {
        try {
            boolean mutual = heartService.like(user.getId(), p.getUserId());
            if (mutual) {
                JOptionPane.showMessageDialog(mainFrame,
                        "恭喜！你们双向心动了\n对方微信号：" + p.getWechat());
            } else {
                JOptionPane.showMessageDialog(mainFrame, "心动已送达，等对方也心动就会互相解锁");
            }
            refresh();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(mainFrame, ex.getMessage(), "操作失败", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openProfileDialog() {
        HeartProfile mine = heartService.myProfile(user.getId());
        JDialog dialog = new JDialog((Window) null, "编辑我的画像", ModalityType.APPLICATION_MODAL);
        dialog.setSize(480, 520);
        dialog.setLocationRelativeTo(mainFrame);

        JPanel root = new JPanel();
        root.setBackground(Theme.PAPER);
        root.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));

        JTextField mbti = new JTextField(mine == null ? "" : mine.getMbti());
        JTextField interests = new JTextField(mine == null ? "" : mine.getInterests());
        JTextField height = new JTextField(mine == null ? "" : String.valueOf(mine.getHeight()));
        JTextField hometown = new JTextField(mine == null ? "" : mine.getHometown());
        JTextArea bio = new JTextArea(mine == null ? "" : mine.getBio());
        bio.setLineWrap(true);

        styleField(mbti);
        styleField(interests);
        styleField(height);
        styleField(hometown);

        root.add(dlgLabel("MBTI（如 INTJ）"));
        root.add(mbti);
        root.add(Box.createVerticalStrut(10));
        root.add(dlgLabel("兴趣（逗号分隔，如 编程,摄影,骑行）"));
        root.add(interests);
        root.add(Box.createVerticalStrut(10));
        root.add(dlgLabel("身高 cm"));
        root.add(height);
        root.add(Box.createVerticalStrut(10));
        root.add(dlgLabel("家乡"));
        root.add(hometown);
        root.add(Box.createVerticalStrut(10));
        root.add(dlgLabel("灵魂自述"));
        JScrollPane bioScroll = new JScrollPane(bio);
        bioScroll.setPreferredSize(new Dimension(0, 120));
        root.add(bioScroll);
        root.add(Box.createVerticalStrut(16));

        KithButton save = KithButton.primary("保 存");
        save.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        save.addActionListener(e -> {
            try {
                HeartProfile updated = new HeartProfile();
                updated.setUserId(user.getId());
                updated.setMbti(mbti.getText());
                updated.setInterests(interests.getText());
                updated.setHeight(parseIntSafe(height.getText()));
                updated.setHometown(hometown.getText());
                updated.setBio(bio.getText());
                heartService.updateProfile(updated);
                dialog.dispose();
                refresh();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage());
            }
        });
        root.add(save);

        dialog.setContentPane(root);
        dialog.setVisible(true);
    }

    private int parseIntSafe(String s) {
        try {
            return Integer.parseInt(s.trim());
        } catch (Exception e) {
            return 0;
        }
    }

    private void styleField(JTextField f) {
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.LINE, 1, true),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)));
    }

    private JLabel dlgLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.bold(12));
        l.setForeground(Theme.INK2);
        return l;
    }

    private String safe(String s) {
        return s == null ? "未填写" : s;
    }

    private JLabel hint(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.regular(13));
        l.setForeground(Theme.MUTED);
        return l;
    }

    /** 匹配度圆环：手绘弧线与百分比 */
    private static class ScoreRing extends JPanel {
        private final int score;

        ScoreRing(int score) {
            this.score = score;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int pad = 10;
            int d = Math.min(getWidth(), getHeight()) - pad * 2;
            int x = (getWidth() - d) / 2;
            int y = (getHeight() - d) / 2;

            g2.setColor(Theme.GREEN_SOFT);
            g2.fillOval(x, y, d, d);

            int start = 90;
            int extent = (int) Math.round(-360.0 * score / 100.0);
            g2.setColor(Theme.ROSE);
            g2.fillArc(x, y, d, d, start, extent);

            g2.setColor(Theme.WHITE);
            int inner = d - 22;
            int ix = (getWidth() - inner) / 2;
            int iy = (getHeight() - inner) / 2;
            g2.fillOval(ix, iy, inner, inner);

            g2.setColor(Theme.INK);
            g2.setFont(Theme.bold(20));
            String text = score + "";
            java.awt.FontMetrics fm = g2.getFontMetrics();
            g2.drawString(text, (getWidth() - fm.stringWidth(text)) / 2,
                    (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
            g2.dispose();
        }
    }
}
