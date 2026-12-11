package com.skillswap.ui;

import com.skillswap.model.Role;
import com.skillswap.model.User;
import com.skillswap.service.ServiceResult;
import com.skillswap.service.SkillSwapService;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/**
 * User authentication screen supporting username or email login.
 */
public class LoginFrame extends JFrame {
    private final SkillSwapService service;

    public LoginFrame(SkillSwapService service) {
        this.service = service;
        setTitle("Login - Skill Swap");
        setSize(520, 430);
        setMinimumSize(new Dimension(480, 400));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initUI();
    }

    private void initUI() {
        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(Theme.BG_DARK);
        root.setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Theme.BG_SURFACE);
        card.setBorder(Theme.createCardBorder(Theme.BORDER_SUBTLE));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = Theme.defaultInsets();
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = Theme.createLabel("Sign In to Skill Swap", Theme.FONT_TITLE, Theme.ACCENT_PRIMARY);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        card.add(title, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        card.add(Theme.createLabel("Username or Email", Theme.FONT_BODY_BOLD, Theme.TEXT_PRIMARY), gbc);

        JTextField identityField = Theme.createTextField(20);
        gbc.gridx = 1;
        card.add(identityField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        card.add(Theme.createLabel("Password", Theme.FONT_BODY_BOLD, Theme.TEXT_PRIMARY), gbc);

        JPasswordField passwordField = Theme.createPasswordField(20);
        gbc.gridx = 1;
        card.add(passwordField, gbc);

        JLabel feedbackLabel = Theme.createLabel(" ", Theme.FONT_SMALL, Theme.ACCENT_DANGER);
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        card.add(feedbackLabel, gbc);

        JPanel actions = new JPanel(new GridLayout(1, 2, 12, 0));
        actions.setBackground(Theme.BG_SURFACE);

        JButton backBtn = Theme.createButton("BACK", Theme.ACCENT_MUTED);
        JButton loginBtn = Theme.createButton("LOGIN", Theme.ACCENT_BLUE);
        actions.add(backBtn);
        actions.add(loginBtn);

        gbc.gridy = 4;
        card.add(actions, gbc);

        Runnable performLogin = () -> {
            String identity = identityField.getText();
            String password = new String(passwordField.getPassword());
            ServiceResult<User> result = service.login(identity, password);
            if (result.isSuccess()) {
                openDashboard(result.getData());
                dispose();
            } else {
                feedbackLabel.setText(result.getMessage());
            }
        };

        loginBtn.addActionListener(e -> performLogin.run());
        getRootPane().setDefaultButton(loginBtn);
        backBtn.addActionListener(e -> {
            new WelcomeFrame(service).setVisible(true);
            dispose();
        });

        root.add(card);
        setContentPane(root);
    }

    private void openDashboard(User user) {
        if (user.getRole() == Role.ADMIN) {
            new AdminDashboard(service, user).setVisible(true);
        } else if (user.getRole() == Role.MENTOR) {
            new MentorDashboard(service, user).setVisible(true);
        } else {
            new LearnerDashboard(service, user).setVisible(true);
        }
    }
}
