package com.skillswap.ui;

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
 * Two-step password reset flow using a time-limited verification code.
 */
public class ForgotPasswordFrame extends JFrame {
    private final SkillSwapService service;

    public ForgotPasswordFrame(SkillSwapService service) {
        this.service = service;
        setTitle("Reset Password - Skill Swap");
        setSize(560, 470);
        setMinimumSize(new Dimension(520, 440));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initUI();
    }

    private void initUI() {
        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(Theme.BG_DARK);
        root.setBorder(BorderFactory.createEmptyBorder(24, 30, 24, 30));

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Theme.BG_SURFACE);
        card.setBorder(Theme.createCardBorder(Theme.BORDER_SUBTLE));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = Theme.defaultInsets();
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = Theme.createLabel("Account Password Recovery", Theme.FONT_TITLE, Theme.ACCENT_PRIMARY);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        card.add(title, gbc);

        JLabel info = Theme.createLabel(
                "<html>Request a 6-digit verification code for your registered email, then set a new password.</html>",
                Theme.FONT_SMALL,
                Theme.TEXT_SECONDARY
        );
        gbc.gridy = 1;
        card.add(info, gbc);

        JTextField emailField = Theme.createTextField(20);
        JTextField codeField = Theme.createTextField(20);
        JPasswordField newPassField = Theme.createPasswordField(20);
        codeField.setEnabled(false);
        newPassField.setEnabled(false);

        gbc.gridwidth = 1;
        gbc.gridy = 2;
        gbc.gridx = 0;
        card.add(Theme.createLabel("Registered Email", Theme.FONT_BODY_BOLD, Theme.TEXT_PRIMARY), gbc);
        gbc.gridx = 1;
        card.add(emailField, gbc);

        JButton sendCodeBtn = Theme.createButton("SEND VERIFICATION CODE", Theme.ACCENT_WARNING);
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        card.add(sendCodeBtn, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 4;
        gbc.gridx = 0;
        card.add(Theme.createLabel("Verification Code", Theme.FONT_BODY_BOLD, Theme.TEXT_PRIMARY), gbc);
        gbc.gridx = 1;
        card.add(codeField, gbc);

        gbc.gridy = 5;
        gbc.gridx = 0;
        card.add(Theme.createLabel("New Password", Theme.FONT_BODY_BOLD, Theme.TEXT_PRIMARY), gbc);
        gbc.gridx = 1;
        card.add(newPassField, gbc);

        JLabel statusLabel = Theme.createLabel(" ", Theme.FONT_SMALL, Theme.ACCENT_DANGER);
        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.gridwidth = 2;
        card.add(statusLabel, gbc);

        JPanel actions = new JPanel(new GridLayout(1, 2, 12, 0));
        actions.setBackground(Theme.BG_SURFACE);
        JButton backBtn = Theme.createButton("BACK", Theme.ACCENT_MUTED);
        JButton resetBtn = Theme.createButton("RESET PASSWORD", Theme.ACCENT_SUCCESS);
        resetBtn.setEnabled(false);
        actions.add(backBtn);
        actions.add(resetBtn);

        gbc.gridy = 7;
        card.add(actions, gbc);

        sendCodeBtn.addActionListener(e -> {
            ServiceResult<String> result = service.initiatePasswordReset(emailField.getText());
            if (result.isSuccess()) {
                codeField.setEnabled(true);
                newPassField.setEnabled(true);
                resetBtn.setEnabled(true);
                statusLabel.setForeground(Theme.ACCENT_SUCCESS);
                statusLabel.setText("Verification code sent (demo inbox code: " + result.getData() + ")");
                Theme.showInfo(this, "Verification Code (Demo Inbox)",
                        "Your 6-digit verification code is: " + result.getData()
                                + "\n(Valid for 10 minutes.)");
            } else {
                statusLabel.setForeground(Theme.ACCENT_DANGER);
                statusLabel.setText(result.getMessage());
            }
        });

        resetBtn.addActionListener(e -> {
            String newPassword = new String(newPassField.getPassword());
            ServiceResult<Void> result = service.completePasswordReset(
                    emailField.getText(), codeField.getText(), newPassword);
            if (result.isSuccess()) {
                Theme.showInfo(this, "Success", result.getMessage());
                new LoginFrame(service).setVisible(true);
                dispose();
            } else {
                statusLabel.setForeground(Theme.ACCENT_DANGER);
                statusLabel.setText(result.getMessage());
            }
        });

        backBtn.addActionListener(e -> {
            new WelcomeFrame(service).setVisible(true);
            dispose();
        });

        root.add(card);
        setContentPane(root);
    }
}
