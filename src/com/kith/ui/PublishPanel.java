package com.kith.ui;

import com.kith.model.User;
import com.kith.service.PostService;
import com.kith.ui.widget.KithButton;
import com.kith.ui.widget.RoundedPanel;
import com.kith.ui.widget.Theme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;

/**
 * 发布搭子面板：表单卡片
 */
public class PublishPanel extends JPanel {
    private final MainFrame mainFrame;
    private final User user;
    private final PostService postService = new PostService();

    private final JTextField titleField = new JTextField();
    private final JComboBox<String> typeBox = new JComboBox<>(PostService.TYPE_LABELS);
    private final JTextField locationField = new JTextField();
    private final JTextField timeField = new JTextField();
    private final JComboBox<Integer> needBox = new JComboBox<>();
    private final JTextArea contentArea = new JTextArea();

    public PublishPanel(MainFrame mainFrame, User user) {
        this.mainFrame = mainFrame;
        this.user = user;
        setBackground(Theme.PAPER);
        setBorder(BorderFactory.createEmptyBorder(30, 36, 40, 36));
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        for (int i = 2; i <= 10; i++) {
            needBox.addItem(i);
        }

        JLabel title = new JLabel("发布搭子局");
        title.setFont(Theme.bold(32));
        title.setForeground(Theme.INK);
        JLabel sub = new JLabel("把你想做的事说清楚，同频的人自然会来");
        sub.setFont(Theme.regular(13));
        sub.setForeground(Theme.MUTED);

        add(title);
        add(Box.createVerticalStrut(4));
        add(sub);
        add(Box.createVerticalStrut(22));
        add(buildFormCard());
    }

    private JPanel buildFormCard() {
        RoundedPanel card = new RoundedPanel(22, Theme.WHITE, Theme.LINE);
        card.setBorder(BorderFactory.createEmptyBorder(28, 30, 28, 30));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        styleInput(titleField);
        styleInput(locationField);
        styleInput(timeField);
        styleCombo(typeBox);
        styleCombo(needBox);

        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        contentArea.setFont(Theme.regular(14));
        contentArea.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        JScrollPane contentScroll = new JScrollPane(contentArea);
        contentScroll.setBorder(BorderFactory.createLineBorder(Theme.LINE, 1, true));
        contentScroll.setPreferredSize(new Dimension(0, 130));
        contentScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));

        card.add(label("标题（一句话说清你要干什么）"));
        card.add(titleField);
        card.add(Box.createVerticalStrut(14));

        JPanel row1 = new JPanel(new GridLayout(1, 2, 16, 0));
        row1.setOpaque(false);
        row1.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        row1.add(wrapField("类型", typeBox));
        row1.add(wrapField("需要人数", needBox));
        card.add(row1);
        card.add(Box.createVerticalStrut(14));

        JPanel row2 = new JPanel(new GridLayout(1, 2, 16, 0));
        row2.setOpaque(false);
        row2.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        row2.add(wrapField("地点", locationField));
        row2.add(wrapField("时间", timeField));
        card.add(row2);
        card.add(Box.createVerticalStrut(14));

        card.add(label("详细说明（安排、要求、AA方式等）"));
        card.add(contentScroll);
        card.add(Box.createVerticalStrut(22));

        KithButton submit = KithButton.primary("立 即 发 布");
        submit.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        submit.addActionListener(e -> doPublish());
        card.add(submit);
        return card;
    }

    private JPanel wrapField(String text, java.awt.Component field) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.add(label(text));
        p.add(field);
        return p;
    }

    private JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.bold(12));
        l.setForeground(Theme.INK2);
        return l;
    }

    private void styleInput(JTextField field) {
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        field.setPreferredSize(new Dimension(0, 42));
        field.setFont(Theme.regular(14));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.LINE, 1, true),
                BorderFactory.createEmptyBorder(4, 12, 4, 12)));
    }

    private void styleCombo(JComboBox<?> combo) {
        combo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        combo.setPreferredSize(new Dimension(0, 42));
        combo.setFont(Theme.regular(14));
        combo.setBackground(Theme.WHITE);
    }

    private void doPublish() {
        try {
            int typeIndex = typeBox.getSelectedIndex();
            int need = (Integer) needBox.getSelectedItem();
            long id = postService.publish(
                    user,
                    titleField.getText(),
                    PostService.TYPES[typeIndex],
                    locationField.getText(),
                    timeField.getText(),
                    contentArea.getText(),
                    need);
            JOptionPane.showMessageDialog(mainFrame, "发布成功！帖子编号 " + id);
            resetForm();
            mainFrame.gotoHall();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(mainFrame, ex.getMessage(), "发布失败", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void resetForm() {
        titleField.setText("");
        locationField.setText("");
        timeField.setText("");
        contentArea.setText("");
        typeBox.setSelectedIndex(0);
        needBox.setSelectedIndex(0);
    }

    public void refresh() {
        // 进入页面时无需特殊处理
    }
}
