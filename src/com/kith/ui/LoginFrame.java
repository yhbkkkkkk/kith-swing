package com.kith.ui;

import com.kith.model.User;
import com.kith.service.AuthService;
import com.kith.ui.widget.KithButton;
import com.kith.ui.widget.RoundedPanel;
import com.kith.ui.widget.Theme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * 登录/注册窗口：渐变背景 + 圆角卡片
 */
public class LoginFrame extends JFrame {
    private final AuthService authService = new AuthService();
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel formCards = new JPanel(cardLayout);

    // 登录字段
    private final JTextField loginNo = new JTextField();
    private final JPasswordField loginPwd = new JPasswordField();
    // 注册字段
    private final JTextField regNo = new JTextField();
    private final JPasswordField regPwd = new JPasswordField();
    private final JTextField regName = new JTextField();
    private final JTextField regCollege = new JTextField();
    private final JTextField regGrade = new JTextField();
    private final JTextField regWechat = new JTextField();

    private final JLabel errorLabel = new JLabel(" ");

    public LoginFrame() {
        super("Kith · 同频 - 登录");
        setSize(960, 680);
        setMinimumSize(new Dimension(860, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        BackgroundPanel root = new BackgroundPanel();
        root.setLayout(new GridBagLayout());
        root.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        RoundedPanel card = new RoundedPanel(28, Theme.WHITE, Theme.LINE);
        card.setPreferredSize(new Dimension(440, 600));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(34, 38, 28, 38));

        JLabel brand = new JLabel("Kith · 同频");
        brand.setFont(Theme.bold(15));
        brand.setForeground(Theme.GREEN);
        brand.setAlignmentX(LEFT_ALIGNMENT);

        JLabel slogan = new JLabel("<html><div style='width:340px'>同频的人，<br>会自己走过来。</div></html>");
        slogan.setFont(Theme.bold(30));
        slogan.setForeground(Theme.INK);
        slogan.setAlignmentX(LEFT_ALIGNMENT);

        JLabel sub = new JLabel("校园搭子匹配平台 · 找搭子 / 心动角");
        sub.setFont(Theme.regular(13));
        sub.setForeground(Theme.MUTED);
        sub.setAlignmentX(LEFT_ALIGNMENT);

        errorLabel.setFont(Theme.regular(12));
        errorLabel.setForeground(Theme.ROSE_DEEP);
        errorLabel.setAlignmentX(LEFT_ALIGNMENT);

        formCards.setOpaque(false);
        formCards.setAlignmentX(LEFT_ALIGNMENT);
        formCards.add(buildLoginCard(), "LOGIN");
        formCards.add(buildRegisterCard(), "REGISTER");

        JLabel switchLabel = new JLabel("没有账号？点这里注册");
        switchLabel.setFont(Theme.regular(13));
        switchLabel.setForeground(Theme.GREEN_DEEP);
        switchLabel.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        switchLabel.setAlignmentX(LEFT_ALIGNMENT);
        switchLabel.addMouseListener(new MouseAdapter() {
            private boolean loginMode = true;

            @Override
            public void mouseClicked(MouseEvent e) {
                loginMode = !loginMode;
                cardLayout.show(formCards, loginMode ? "LOGIN" : "REGISTER");
                switchLabel.setText(loginMode ? "没有账号？点这里注册" : "已有账号？点这里登录");
                setTitle(loginMode ? "Kith · 同频 - 登录" : "Kith · 同频 - 注册");
                clearError();
            }
        });

        card.add(brand);
        card.add(Box.createVerticalStrut(14));
        card.add(slogan);
        card.add(Box.createVerticalStrut(8));
        card.add(sub);
        card.add(Box.createVerticalStrut(18));
        card.add(formCards);
        card.add(Box.createVerticalStrut(6));
        card.add(errorLabel);
        card.add(Box.createVerticalStrut(4));
        card.add(switchLabel);

        root.add(card);
        setContentPane(root);
    }

    private JPanel buildLoginCard() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));

        styleField(loginNo, "学号");
        styleField(loginPwd, "密码");

        KithButton btn = KithButton.primary("登 录");
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        btn.setAlignmentX(LEFT_ALIGNMENT);
        btn.addActionListener(e -> doLogin());
        getRootPane().setDefaultButton(btn);

        p.add(fieldLabel("学号"));
        p.add(loginNo);
        p.add(Box.createVerticalStrut(12));
        p.add(fieldLabel("密码"));
        p.add(loginPwd);
        p.add(Box.createVerticalStrut(20));
        p.add(btn);
        return p;
    }

    private JPanel buildRegisterCard() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));

        styleField(regNo, "学号");
        styleField(regPwd, "密码");
        styleField(regName, "昵称");
        styleField(regCollege, "学院");
        styleField(regGrade, "年级");
        styleField(regWechat, "微信号（选填）");

        KithButton btn = KithButton.primary("注 册 并 登 录");
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        btn.setAlignmentX(LEFT_ALIGNMENT);
        btn.addActionListener(e -> doRegister());
        getRootPane().setDefaultButton(btn);

        p.add(fieldLabel("学号"));
        p.add(regNo);
        p.add(Box.createVerticalStrut(8));
        p.add(fieldLabel("密码（至少6位）"));
        p.add(regPwd);
        p.add(Box.createVerticalStrut(8));
        p.add(fieldLabel("昵称"));
        p.add(regName);
        p.add(Box.createVerticalStrut(8));
        p.add(fieldLabel("学院"));
        p.add(regCollege);
        p.add(Box.createVerticalStrut(8));
        p.add(fieldLabel("年级"));
        p.add(regGrade);
        p.add(Box.createVerticalStrut(8));
        p.add(fieldLabel("微信号（选填）"));
        p.add(regWechat);
        p.add(Box.createVerticalStrut(16));
        p.add(btn);
        return p;
    }

    private void doLogin() {
        try {
            User user = authService.login(loginNo.getText(), new String(loginPwd.getPassword()));
            enterMain(user);
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void doRegister() {
        try {
            User user = authService.doRegister(regNo.getText(), new String(regPwd.getPassword()), regName.getText(), regCollege.getText(), regGrade.getText(), regWechat.getText());
            user = authService.register(regNo.getText(), new String(regPwd.getPassword()), regName.getText(), regCollege.getText(), regGrade.getText(), regWechat.getText());
            enterMain(user);
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void enterMain(User user) {
        MainFrame mainFrame = new MainFrame(user);
        mainFrame.setVisible(true);
        dispose();
    }

    private JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.bold(12));
        l.setForeground(Theme.INK2);
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    private void styleField(JTextField field, String hint) {
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        field.setPreferredSize(new Dimension(360, 42));
        field.setFont(Theme.regular(14));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.LINE, 1, true),
                BorderFactory.createEmptyBorder(4, 12, 4, 12)));
        field.setAlignmentX(LEFT_ALIGNMENT);
    }

    private void showError(String msg) {
        errorLabel.setText(msg);
    }

    private void clearError() {
        errorLabel.setText(" ");
    }

    /** 背景面板：手绘柔和色块渐变 */
    private static class BackgroundPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Theme.PAPER);
            g2.fillRect(0, 0, getWidth(), getHeight());

            int w = getWidth();
            int h = getHeight();
            g2.setColor(new Color(0x0E, 0x9F, 0x6E, 28));
            g2.fillOval(-w / 4, -h / 4, w / 2, h / 2);
            g2.setColor(new Color(0xC2, 0x55, 0x6F, 26));
            g2.fillOval(w * 3 / 4, h * 2 / 3, w / 2, h / 2);
            g2.setColor(new Color(0x0E, 0x9F, 0x6E, 16));
            g2.fillOval(w * 2 / 3, -h / 6, w / 3, h / 3);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
