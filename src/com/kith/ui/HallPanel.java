package com.kith.ui;

import com.kith.dao.PostDao;
import com.kith.dao.UserDao;
import com.kith.model.Apply;
import com.kith.model.BuddyPost;
import com.kith.model.User;
import com.kith.service.ApplyService;
import com.kith.service.PostService;
import com.kith.ui.widget.KithButton;
import com.kith.ui.widget.RoundedPanel;
import com.kith.ui.widget.Theme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 大厅面板：统计条 + 类型筛选 + 搜索 + 帖子卡片列表
 */
public class HallPanel extends JPanel {
    private final MainFrame mainFrame;
    private final User user;
    private final PostService postService = new PostService();
    private final ApplyService applyService = new ApplyService();
    private final UserDao userDao = new UserDao();
    private final PostDao postDao = new PostDao();

    private final JPanel listPanel = new JPanel();
    private final JTextField searchBox = new JTextField();
    private final Map<String, KithButton> chips = new HashMap<>();
    private String currentType = "ALL";

    public HallPanel(MainFrame mainFrame, User user) {
        this.mainFrame = mainFrame;
        this.user = user;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(Theme.PAPER);
        setBorder(BorderFactory.createEmptyBorder(30, 36, 40, 36));

        add(buildHeader());
        add(Box.createVerticalStrut(18));
        add(buildStats());
        add(Box.createVerticalStrut(20));
        add(buildFilters());
        add(Box.createVerticalStrut(16));

        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setOpaque(false);
        add(listPanel);
    }

    private JPanel buildHeader() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        JLabel title = new JLabel("搭子大厅");
        title.setFont(Theme.bold(32));
        title.setForeground(Theme.INK);
        JLabel sub = new JLabel("同频的人，会自己走过来 · 找到你的下一个搭子");
        sub.setFont(Theme.regular(13));
        sub.setForeground(Theme.MUTED);
        JPanel box = new JPanel();
        box.setOpaque(false);
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.add(title);
        box.add(Box.createVerticalStrut(4));
        box.add(sub);
        p.add(box, BorderLayout.WEST);
        return p;
    }

    private JPanel buildStats() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        p.setOpaque(false);
        p.setAlignmentX(LEFT_ALIGNMENT);

        int users = userDao.countAll();
        int open = postDao.countByStatus("OPEN");
        int full = postDao.countByStatus("FULL");

        p.add(statCard("注册同学", users + " 人", Theme.GREEN));
        p.add(statCard("正在招募", open + " 局", Theme.INK2));
        p.add(statCard("已满员", full + " 局", Theme.ROSE));
        return p;
    }

    private RoundedPanel statCard(String label, String value, Color color) {
        RoundedPanel card = new RoundedPanel(18, Theme.WHITE, Theme.LINE);
        card.setPreferredSize(new Dimension(200, 92));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(16, 18, 14, 18));
        JLabel l = new JLabel(label);
        l.setFont(Theme.regular(12));
        l.setForeground(Theme.MUTED);
        JLabel v = new JLabel(value);
        v.setFont(Theme.bold(28));
        v.setForeground(color);
        card.add(l);
        card.add(Box.createVerticalStrut(6));
        card.add(v);
        return card;
    }

    private JPanel buildFilters() {
        JPanel p = new JPanel(new BorderLayout(16, 0));
        p.setOpaque(false);

        JPanel chipRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        chipRow.setOpaque(false);
        addChip(chipRow, "ALL", "全部");
        for (int i = 0; i < PostService.TYPES.length; i++) {
            addChip(chipRow, PostService.TYPES[i], PostService.TYPE_LABELS[i]);
        }

        JPanel searchRow = new JPanel(new BorderLayout(8, 0));
        searchRow.setOpaque(false);
        searchBox.setPreferredSize(new Dimension(240, 40));
        searchBox.setFont(Theme.regular(14));
        searchBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.LINE, 1, true),
                BorderFactory.createEmptyBorder(4, 12, 4, 12)));
        KithButton searchBtn = KithButton.primary("搜索");
        searchBtn.setPreferredSize(new Dimension(80, 40));
        searchBtn.addActionListener(e -> refresh());
        searchBox.addActionListener(e -> refresh());
        searchRow.add(searchBox, BorderLayout.CENTER);
        searchRow.add(searchBtn, BorderLayout.EAST);

        p.add(chipRow, BorderLayout.WEST);
        p.add(searchRow, BorderLayout.EAST);
        return p;
    }

    private void addChip(JPanel row, String type, String label) {
        KithButton chip = KithButton.ghost(label);
        chip.setPreferredSize(new Dimension(72, 36));
        chip.addActionListener(e -> {
            currentType = type;
            updateChipStyles();
            refresh();
        });
        chips.put(type, chip);
        row.add(chip);
    }

    private void updateChipStyles() {
        for (Map.Entry<String, KithButton> entry : chips.entrySet()) {
            boolean active = entry.getKey().equals(currentType);
            KithButton b = entry.getValue();
            b.setForeground(active ? Color.WHITE : Theme.INK2);
            b.setBaseColor(active ? Theme.GREEN : Theme.PAPER);
            b.setOutline(!active);
        }
    }

    /** 重新查询并渲染列表 */
    public void refresh() {
        List<BuddyPost> posts = postService.hall(currentType, searchBox.getText());
        List<Apply> myApplies = applyService.myApplies(user.getId());
        Map<Long, String> myApplyMap = new HashMap<>();
        for (Apply a : myApplies) {
            myApplyMap.put(a.getPostId(), a.getStatus());
        }

        listPanel.removeAll();
        if (posts.isEmpty()) {
            JLabel empty = new JLabel("暂时没有符合条件的搭子局，换个关键词或自己发一个吧");
            empty.setFont(Theme.regular(14));
            empty.setForeground(Theme.MUTED);
            empty.setAlignmentX(LEFT_ALIGNMENT);
            listPanel.add(empty);
        } else {
            for (int i = 0; i < posts.size(); i++) {
                listPanel.add(postCard(posts.get(i), myApplyMap));
                listPanel.add(Box.createVerticalStrut(14));
            }
        }
        listPanel.revalidate();
        listPanel.repaint();
    }

    private JPanel postCard(BuddyPost post, Map<Long, String> myApplyMap) {
        RoundedPanel card = new RoundedPanel(20, Theme.WHITE, Theme.LINE);
        card.setLayout(new BorderLayout(16, 0));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));
        card.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 20));

        // 左侧类型色块
        TypeBadge badge = new TypeBadge(PostService.typeLabel(post.getType()), Theme.typeColor(post.getType()));
        badge.setPreferredSize(new Dimension(96, 118));

        // 中间信息
        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        JLabel title = new JLabel(post.getTitle());
        title.setFont(Theme.bold(17));
        title.setForeground(Theme.INK);
        JLabel meta = new JLabel(post.getMeetTime() + "  ·  " + post.getLocation() + "  ·  发起人 " + post.getOwnerNickname());
        meta.setFont(Theme.regular(12));
        meta.setForeground(Theme.MUTED);
        MiniBar bar = new MiniBar(post.getJoinedCount(), post.getNeedCount());
        bar.setPreferredSize(new Dimension(320, 10));
        bar.setMaximumSize(new Dimension(420, 10));
        JLabel joinInfo = new JLabel("已加入 " + post.getJoinedCount() + "/" + post.getNeedCount()
                + "  ·  还缺 " + post.getRemainCount() + " 人");
        joinInfo.setFont(Theme.regular(12));
        joinInfo.setForeground(Theme.INK2);
        info.add(title);
        info.add(Box.createVerticalStrut(8));
        info.add(meta);
        info.add(Box.createVerticalStrut(10));
        info.add(bar);
        info.add(Box.createVerticalStrut(6));
        info.add(joinInfo);

        // 右侧操作
        JPanel action = new JPanel();
        action.setOpaque(false);
        action.setLayout(new BoxLayout(action, BoxLayout.Y_AXIS));
        action.add(buildActionButton(post, myApplyMap));

        card.add(badge, BorderLayout.WEST);
        card.add(info, BorderLayout.CENTER);
        card.add(action, BorderLayout.EAST);
        return card;
    }

    private KithButton buildActionButton(BuddyPost post, Map<Long, String> myApplyMap) {
        KithButton btn;
        if (post.getOwnerId() == user.getId()) {
            btn = KithButton.ghost("我的帖子");
            btn.setEnabled(false);
        } else if (post.isFull()) {
            btn = KithButton.ghost("已满员");
            btn.setEnabled(false);
        } else if (myApplyMap.containsKey(post.getId())) {
            String status = myApplyMap.get(post.getId());
            String text = "PENDING".equals(status) ? "已申请·待回复" : ("ACCEPTED".equals(status) ? "已同意" : "已拒绝");
            btn = KithButton.ghost(text);
            btn.setEnabled(false);
        } else {
            btn = KithButton.primary("申请加入");
            btn.setPreferredSize(new Dimension(120, 44));
            btn.addActionListener(e -> doApply(post));
        }
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        return btn;
    }

    private void doApply(BuddyPost post) {
        String message = JOptionPane.showInputDialog(
                mainFrame, "给 " + post.getOwnerNickname() + " 留一句申请留言：", "申请加入",
                JOptionPane.PLAIN_MESSAGE);
        if (message == null) {
            return;
        }
        try {
            applyService.apply(user, post.getId(), message);
            JOptionPane.showMessageDialog(mainFrame, "申请已发送，等待对方处理即可");
            refresh();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(mainFrame, ex.getMessage(), "操作失败", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** 左侧类型色块：手绘渐变圆角 */
    private static class TypeBadge extends JPanel {
        private final String text;
        private final Color color;

        TypeBadge(String text, Color color) {
            this.text = text;
            this.color = color;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setPaint(new java.awt.GradientPaint(0, 0, color, getWidth(), getHeight(), color.darker()));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
            g2.setColor(Color.WHITE);
            g2.setFont(Theme.bold(16));
            java.awt.FontMetrics fm = g2.getFontMetrics();
            int tx = (getWidth() - fm.stringWidth(text)) / 2;
            int ty = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
            g2.drawString(text, tx, ty);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** 名额进度小条 */
    private static class MiniBar extends JPanel {
        private final int joined;
        private final int need;

        MiniBar(int joined, int need) {
            this.joined = joined;
            this.need = need;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Theme.GREEN_SOFT);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
            double ratio = need == 0 ? 0 : (double) joined / need;
            int w = (int) (getWidth() * ratio);
            g2.setColor(Theme.GREEN);
            g2.fillRoundRect(0, 0, Math.max(w, 6), getHeight(), 8, 8);
            g2.dispose();
        }
    }
}
