package com.skillswap.ui;

import com.skillswap.model.Role;
import com.skillswap.model.User;
import com.skillswap.security.ValidationUtils;
import com.skillswap.service.ServiceResult;
import com.skillswap.service.SkillSwapService;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/**
 * Registration screen collecting account credentials and initial skill swap tags.
 */
public class RegisterFrame extends JFrame {
    private final SkillSwapService service;

    public RegisterFrame(SkillSwapService service) {
        this.service = service;
        setTitle("Create Account - Skill Swap");
        setSize(620, 620);
        setMinimumSize(new Dimension(560, 560));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initUI();
    }

    private void initUI() {
        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(Theme.BG_DARK);
        root.setBorder(BorderFactory.createEmptyBorder(20, 28, 20, 28));

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Theme.BG_SURFACE);
        card.setBorder(Theme.createCardBorder(Theme.BORDER_SUBTLE));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = Theme.defaultInsets();
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = Theme.createLabel("Create Your Skill Swap Account", Theme.FONT_TITLE, Theme.ACCENT_PRIMARY);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        card.add(title, gbc);

        JTextField fullNameField = Theme.createTextField(22);
        JTextField usernameField = Theme.createTextField(22);
        JTextField emailField = Theme.createTextField(22);
        JPasswordField passwordField = Theme.createPasswordField(22);
        JPasswordField confirmField = Theme.createPasswordField(22);
        JComboBox<String> roleCombo = Theme.createComboBox(new String[]{"Learner", "Mentor"});
        JTextField offeredField = Theme.createTextField(22);
        JTextField wantedField = Theme.createTextField(22);

        addRow(card, gbc, 1, "Full Name", fullNameField);
        addRow(card, gbc, 2, "Username", usernameField);
        addRow(card, gbc, 3, "Email", emailField);
        addRow(card, gbc, 4, "Password (6+ chars)", passwordField);
        addRow(card, gbc, 5, "Confirm Password", confirmField);
        addRow(card, gbc, 6, "Account Role", roleCombo);
        addRow(card, gbc, 7, "Skills Offered (comma-sep)", offeredField);
        addRow(card, gbc, 8, "Skills Wanted (comma-sep)", wantedField);

        JLabel feedbackLabel = Theme.createLabel(" ", Theme.FONT_SMALL, Theme.ACCENT_DANGER);
        gbc.gridx = 0;
        gbc.gridy = 9;
        gbc.gridwidth = 2;
        card.add(feedbackLabel, gbc);

        JPanel buttons = new JPanel(new GridLayout(1, 2, 12, 0));
        buttons.setBackground(Theme.BG_SURFACE);
        JButton backBtn = Theme.createButton("BACK", Theme.ACCENT_MUTED);
        JButton registerBtn = Theme.createButton("REGISTER", Theme.ACCENT_SUCCESS);
        buttons.add(backBtn);
        buttons.add(registerBtn);

        gbc.gridy = 10;
        card.add(buttons, gbc);

        registerBtn.addActionListener(e -> {
            String password = new String(passwordField.getPassword());
            String confirm = new String(confirmField.getPassword());
            if (!password.equals(confirm)) {
                feedbackLabel.setText("Passwords do not match.");
                return;
            }
            Role role = Role.fromString(String.valueOf(roleCombo.getSelectedItem()));
            ServiceResult<User> result = service.registerUser(
                    usernameField.getText(),
                    password,
                    emailField.getText(),
                    role,
                    fullNameField.getText(),
                    ValidationUtils.parseSkillsCsv(offeredField.getText()),
                    ValidationUtils.parseSkillsCsv(wantedField.getText())
            );
            if (result.isSuccess()) {
                Theme.showInfo(this, "Account Created", "Registration successful! Please sign in.");
                new LoginFrame(service).setVisible(true);
                dispose();
            } else {
                feedbackLabel.setText(result.getMessage());
            }
        });

        backBtn.addActionListener(e -> {
            new WelcomeFrame(service).setVisible(true);
            dispose();
        });

        getRootPane().setDefaultButton(registerBtn);
        root.add(card);
        setContentPane(root);
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, java.awt.Component input) {
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(Theme.createLabel(label, Theme.FONT_BODY_BOLD, Theme.TEXT_PRIMARY), gbc);
        gbc.gridx = 1;
        panel.add(input, gbc);
    }
}
