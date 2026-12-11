package com.skillswap.ui;

import com.skillswap.model.User;
import com.skillswap.security.ValidationUtils;
import com.skillswap.service.ServiceResult;
import com.skillswap.service.SkillSwapService;
import java.awt.BorderLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

/**
 * Modal profile editor for updating personal details, skill tags, password, or logging out.
 */
public class ProfileDialog extends JDialog {
    private final SkillSwapService service;
    private final User user;
    private final Runnable onUpdated;

    public ProfileDialog(Frame owner, SkillSwapService service, User user, Runnable onUpdated) {
        super(owner, "Profile & Skills - " + user.getUsername(), true);
        this.service = service;
        this.user = user;
        this.onUpdated = onUpdated;
        setSize(580, 640);
        setLocationRelativeTo(owner);
        initUI();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(Theme.BG_DARK);
        root.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Theme.BG_SURFACE);
        form.setBorder(Theme.createCardBorder(Theme.BORDER_SUBTLE));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = Theme.defaultInsets();
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = Theme.createLabel("Profile & Skill Swap Preferences", Theme.FONT_TITLE, Theme.ACCENT_PRIMARY);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        form.add(title, gbc);

        JTextField nameField = Theme.createTextField(22);
        nameField.setText(user.getFullName());
        JTextField emailField = Theme.createTextField(22);
        emailField.setText(user.getEmail());
        JTextField offeredField = Theme.createTextField(22);
        offeredField.setText(ValidationUtils.formatSkillsCsv(user.getSkillsOffered()));
        JTextField wantedField = Theme.createTextField(22);
        wantedField.setText(ValidationUtils.formatSkillsCsv(user.getSkillsWanted()));
        JTextArea bioArea = Theme.createTextArea(3, 22);
        bioArea.setText(user.getBio());
        JScrollPane bioScroll = new JScrollPane(bioArea);
        Theme.styleScrollPane(bioScroll);

        JPasswordField currentPassField = Theme.createPasswordField(22);
        JPasswordField newPassField = Theme.createPasswordField(22);

        addRow(form, gbc, 1, "Username (" + user.getRole().getDisplayName() + ")", createReadOnlyField(user.getUsername()));
        addRow(form, gbc, 2, "Full Name", nameField);
        addRow(form, gbc, 3, "Email", emailField);
        addRow(form, gbc, 4, "Skills You Offer", offeredField);
        addRow(form, gbc, 5, "Skills You Want", wantedField);
        addRow(form, gbc, 6, "Short Bio", bioScroll);
        addRow(form, gbc, 7, "Current Password", currentPassField);
        addRow(form, gbc, 8, "New Password (optional)", newPassField);

        JLabel feedbackLabel = Theme.createLabel(" ", Theme.FONT_SMALL, Theme.ACCENT_DANGER);
        gbc.gridx = 0;
        gbc.gridy = 9;
        gbc.gridwidth = 2;
        form.add(feedbackLabel, gbc);

        JPanel btnPanel = new JPanel(new GridLayout(1, 3, 10, 0));
        btnPanel.setBackground(Theme.BG_DARK);

        JButton closeBtn = Theme.createButton("CLOSE", Theme.ACCENT_MUTED);
        JButton logoutBtn = Theme.createButton("LOGOUT", Theme.ACCENT_DANGER);
        JButton saveBtn = Theme.createButton("SAVE CHANGES", Theme.ACCENT_SUCCESS);
        btnPanel.add(closeBtn);
        btnPanel.add(logoutBtn);
        btnPanel.add(saveBtn);

        saveBtn.addActionListener(e -> {
            ServiceResult<User> result = service.updateProfile(
                    user.getUsername(),
                    nameField.getText(),
                    emailField.getText(),
                    bioArea.getText(),
                    ValidationUtils.parseSkillsCsv(offeredField.getText()),
                    ValidationUtils.parseSkillsCsv(wantedField.getText()),
                    new String(currentPassField.getPassword()),
                    new String(newPassField.getPassword())
            );
            if (result.isSuccess()) {
                Theme.showInfo(this, "Saved", result.getMessage());
                if (onUpdated != null) {
                    onUpdated.run();
                }
                dispose();
            } else {
                feedbackLabel.setText(result.getMessage());
            }
        });

        closeBtn.addActionListener(e -> dispose());

        logoutBtn.addActionListener(e -> {
            if (Theme.confirm(this, "Confirm Logout", "Are you sure you want to log out?")) {
                for (Window w : Window.getWindows()) {
                    w.dispose();
                }
                new WelcomeFrame(service).setVisible(true);
            }
        });

        root.add(form, BorderLayout.CENTER);
        root.add(btnPanel, BorderLayout.SOUTH);
        setContentPane(root);
    }

    private JTextField createReadOnlyField(String value) {
        JTextField field = Theme.createTextField(22);
        field.setText(value);
        field.setEditable(false);
        field.setForeground(Theme.TEXT_SECONDARY);
        return field;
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
