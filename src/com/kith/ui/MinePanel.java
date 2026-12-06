package com.kith.ui;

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
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Dialog.ModalityType;
import java.awt.Window;
import java.util.List;

/**
 * 我的面板：我的帖子（申请管理）+ 我的申请
 */
public class MinePanel extends JPanel {
    private final MainFrame mainFrame;
    private final User user;
    private final PostService postService = new PostService();
    private final ApplyService applyService = new ApplyService();
    private final UserDao userDao = new UserDao();

    private final JTabbedPane tabs = new JTabbedPane();
    private final JPanel myPostsPanel = new JPanel();
    private final JPanel myAppliesPanel = new JPanel();

    public MinePanel(MainFrame mainFrame, User user) {
        this.mainFrame = mainFrame;
        this.user = user;
        setBackground(Theme.PAPER);
        setBorder(BorderFactory.createEmptyBorder(30, 36, 40, 36));
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("我的");
        title.setFont(Theme.bold(32));
        title.setForeground(Theme.INK);
        add(title);
        add(Box.createVerticalStrut(18));

        myPostsPanel.setLayout(new BoxLayout(myPostsPanel, BoxLayout.Y_AXIS));
        myPostsPanel.setBackground(Theme.PAPER);
        myPostsPanel.setBorder(BorderFactory.createEmptyBorder(16, 6, 20, 6));

        myAppliesPanel.setLayout(new BoxLayout(myAppliesPanel, BoxLayout.Y_AXIS));
        myAppliesPanel.setBackground(Theme.PAPER);
        myAppliesPanel.setBorder(BorderFactory.createEmptyBorder(16, 6, 20, 6));

        tabs.addTab("我发布的", myPostsPanel);
        tabs.addTab("我申请的", myAppliesPanel);
        tabs.setFont(Theme.bold(13));
        add(tabs);
    }

    public void refresh() {
        renderMyPosts();
        renderMyApplies();
    }

    private void renderMyPosts() {
        List<BuddyPost> posts = postService.mine(user.getId());
        myPostsPanel.removeAll();
        if (posts.isEmpty()) {
            myPostsPanel.add(hintLabel("你还没发布过搭子局，去「发布搭子」发一个吧"));
        }
        for (BuddyPost post : posts) {
            myPostsPanel.add(postManageCard(post));
            myPostsPanel.add(Box.createVerticalStrut(12));
        }
        myPostsPanel.revalidate();
        myPostsPanel.repaint();
    }

    private JPanel postManageCard(BuddyPost post) {
        RoundedPanel card = new RoundedPanel(18, Theme.WHITE, Theme.LINE);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));
        card.setBorder(BorderFactory.createEmptyBorder(16, 20, 14, 20));
        card.setLayout(new BorderLayout());

        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        JLabel t = new JLabel(post.getTitle());
        t.setFont(Theme.bold(16));
        t.setForeground(Theme.INK);
        JLabel meta = new JLabel("状态 " + statusText(post.getStatus()) + "  ·  已加入 " + post.getJoinedCount()
                + "/" + post.getNeedCount() + "  ·  " + post.getMeetTime());
        meta.setFont(Theme.regular(12));
        meta.setForeground(Theme.MUTED);
        info.add(t);
        info.add(Box.createVerticalStrut(8));
        info.add(meta);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        KithButton viewBtn = KithButton.primary("查看申请");
        viewBtn.addActionListener(e -> openAppliesDialog(post));
        buttons.add(viewBtn);
        if (!"CLOSED".equals(post.getStatus())) {
            KithButton closeBtn = KithButton.ghost("关闭帖子");
            closeBtn.addActionListener(e -> {
                int choose = JOptionPane.showConfirmDialog(mainFrame, "确认关闭这个搭子局？");
                if (choose == JOptionPane.YES_OPTION) {
                    postService.close(post.getId());
                    refresh();
                }
            });
            buttons.add(closeBtn);
        }

        card.add(info, BorderLayout.CENTER);
        card.add(buttons, BorderLayout.EAST);
        return card;
    }

    private void openAppliesDialog(BuddyPost post) {
        List<Apply> applies = applyService.postApplies(post.getId());
        JDialog dialog = new JDialog((Window) null, "「" + post.getTitle() + "」的申请",
                ModalityType.APPLICATION_MODAL);
        dialog.setSize(560, 460);
        dialog.setLocationRelativeTo(mainFrame);

        JPanel root = new JPanel();
        root.setBackground(Theme.PAPER);
        root.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));

        if (applies.isEmpty()) {
            root.add(hintLabel("还没有人申请，再等等吧"));
        }
        for (Apply a : applies) {
            root.add(applyRow(a, dialog));
            root.add(Box.createVerticalStrut(10));
        }
        dialog.setContentPane(root);
        dialog.setVisible(true);
        refresh();
    }

    private JPanel applyRow(Apply apply, JDialog dialog) {
        RoundedPanel row = new RoundedPanel(14, Theme.WHITE, Theme.LINE);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        row.setBorder(BorderFactory.createEmptyBorder(12, 16, 10, 16));
        row.setLayout(new BorderLayout());

        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        JLabel name = new JLabel(apply.getUserNickname() + "  ·  " + statusText(apply.getStatus()));
        name.setFont(Theme.bold(14));
        JLabel msg = new JLabel("留言：" + (apply.getMessage() == null ? "无" : apply.getMessage()));
        msg.setFont(Theme.regular(12));
        msg.setForeground(Theme.MUTED);
        info.add(name);
        info.add(Box.createVerticalStrut(6));
        info.add(msg);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btns.setOpaque(false);
        if ("PENDING".equals(apply.getStatus())) {
            KithButton accept = KithButton.primary("同意");
            accept.addActionListener(e -> {
                try {
                    applyService.accept(apply.getId());
                    User applicant = userDao.findById(apply.getUserId());
                    JOptionPane.showMessageDialog(dialog,
                            "已同意 " + apply.getUserNickname() + " 的申请\n对方微信号：" + applicant.getWechat());
                    dialog.dispose();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(dialog, ex.getMessage(), "操作失败", JOptionPane.ERROR_MESSAGE);
                }
            });
            KithButton reject = KithButton.ghost("拒绝");
            reject.addActionListener(e -> {
                applyService.reject(apply.getId());
                dialog.dispose();
            });
            btns.add(accept);
            btns.add(reject);
        } else if ("ACCEPTED".equals(apply.getStatus())) {
            User applicant = userDao.findById(apply.getUserId());
            JLabel wechat = new JLabel("微信：" + applicant.getWechat());
            wechat.setFont(Theme.regular(12));
            wechat.setForeground(Theme.GREEN_DEEP);
            btns.add(wechat);
        }

        row.add(info, BorderLayout.CENTER);
        row.add(btns, BorderLayout.EAST);
        return row;
    }

    private void renderMyApplies() {
        List<Apply> applies = applyService.myApplies(user.getId());
        myAppliesPanel.removeAll();
        if (applies.isEmpty()) {
            myAppliesPanel.add(hintLabel("你还没申请过任何搭子局，去大厅看看吧"));
        }
        for (Apply a : applies) {
            RoundedPanel card = new RoundedPanel(14, Theme.WHITE, Theme.LINE);
            card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 96));
            card.setBorder(BorderFactory.createEmptyBorder(14, 18, 12, 18));
            card.setLayout(new BorderLayout());

            JPanel info = new JPanel();
            info.setOpaque(false);
            info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
            JLabel t = new JLabel(a.getPostTitle() == null ? "帖子已删除" : a.getPostTitle());
            t.setFont(Theme.bold(14));
            JLabel m = new JLabel("留言：" + (a.getMessage() == null ? "无" : a.getMessage()));
            m.setFont(Theme.regular(12));
            m.setForeground(Theme.MUTED);
            info.add(t);
            info.add(Box.createVerticalStrut(6));
            info.add(m);

            JLabel status = new JLabel(statusText(a.getStatus()));
            status.setFont(Theme.bold(13));
            status.setForeground(Theme.GREEN_DEEP);

            card.add(info, BorderLayout.CENTER);
            card.add(status, BorderLayout.EAST);
            myAppliesPanel.add(card);
            myAppliesPanel.add(Box.createVerticalStrut(10));
        }
        myAppliesPanel.revalidate();
        myAppliesPanel.repaint();
    }

    private String statusText(String status) {
        if ("OPEN".equals(status)) return "招募中";
        if ("FULL".equals(status)) return "已满员";
        if ("CLOSED".equals(status)) return "已关闭";
        if ("PENDING".equals(status)) return "待处理";
        if ("ACCEPTED".equals(status)) return "已同意";
        if ("REJECTED".equals(status)) return "已拒绝";
        return status;
    }

    private JLabel hintLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.regular(14));
        l.setForeground(Theme.MUTED);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }
}
