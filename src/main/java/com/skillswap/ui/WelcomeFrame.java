package com.skillswap.ui;

import com.skillswap.service.SkillSwapService;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Landing screen introducing Skill Swap and routing to login, registration, or password reset.
 */
public class WelcomeFrame extends JFrame {
    private final SkillSwapService service;

    public WelcomeFrame(SkillSwapService service) {
        this.service = service;
        setTitle("Skill Swap - Peer Learning & Skill Exchange");
        setSize(680, 560);
        setMinimumSize(new Dimension(600, 500));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initUI();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout(20, 20));
        root.setBackground(Theme.BG_DARK);
        root.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        JPanel heroCard = new JPanel(new GridBagLayout());
        heroCard.setBackground(Theme.BG_SURFACE);
        heroCard.setBorder(Theme.createCardBorder(Theme.BORDER_SUBTLE));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = Theme.defaultInsets();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel badge = Theme.createBadge("PEER SKILL EXCHANGE & QUIZ PLATFORM", Theme.ACCENT_BLUE);
        badge.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridy = 0;
        heroCard.add(badge, gbc);

        JLabel title = Theme.createLabel("Welcome to Skill Swap", Theme.FONT_HERO, Theme.ACCENT_PRIMARY);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridy = 1;
        heroCard.add(title, gbc);

        JLabel subtitle = Theme.createLabel(
                "<html><center>Teach what you know, learn what you want, earn verified quiz scores,<br/>and collaborate with mentors and peers.</center></html>",
                Theme.FONT_BODY,
                Theme.TEXT_SECONDARY
        );
        subtitle.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridy = 2;
        heroCard.add(subtitle, gbc);

        JPanel buttonStack = new JPanel(new GridLayout(3, 1, 12, 12));
        buttonStack.setBackground(Theme.BG_SURFACE);
        buttonStack.setBorder(BorderFactory.createEmptyBorder(16, 60, 8, 60));

        JButton loginBtn = Theme.createButton("LOGIN TO YOUR ACCOUNT", Theme.ACCENT_BLUE);
        JButton registerBtn = Theme.createButton("CREATE NEW ACCOUNT", Theme.ACCENT_SUCCESS);
        JButton forgotBtn = Theme.createButton("FORGOT PASSWORD?", Theme.ACCENT_WARNING);

        loginBtn.addActionListener(e -> {
            new LoginFrame(service).setVisible(true);
            dispose();
        });
        registerBtn.addActionListener(e -> {
            new RegisterFrame(service).setVisible(true);
            dispose();
        });
        forgotBtn.addActionListener(e -> {
            new ForgotPasswordFrame(service).setVisible(true);
            dispose();
        });

        buttonStack.add(loginBtn);
        buttonStack.add(registerBtn);
        buttonStack.add(forgotBtn);

        gbc.gridy = 3;
        heroCard.add(buttonStack, gbc);

        JLabel demoHint = Theme.createLabel(
                "<html><center>Demo Accounts — Learner: <b>learner_sam / learner123</b> | Mentor: <b>mentor_alex / mentor123</b> | Admin: <b>admin / admin123</b></center></html>",
                Theme.FONT_SMALL,
                Theme.TEXT_SECONDARY
        );
        demoHint.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridy = 4;
        heroCard.add(demoHint, gbc);

        root.add(heroCard, BorderLayout.CENTER);
        setContentPane(root);
    }
}
