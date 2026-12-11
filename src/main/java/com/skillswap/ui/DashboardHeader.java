package com.skillswap.ui;

import com.skillswap.model.User;
import com.skillswap.service.SkillSwapService;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Shared top navigation header for role dashboards.
 */
public class DashboardHeader extends JPanel {
    private final JLabel titleLabel;

    public DashboardHeader(Frame owner, SkillSwapService service, User user, Runnable onRefresh) {
        setLayout(new BorderLayout(12, 0));
        setBackground(Theme.BG_SURFACE);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER_SUBTLE),
                BorderFactory.createEmptyBorder(12, 18, 12, 18)
        ));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        left.setBackground(Theme.BG_SURFACE);

        titleLabel = Theme.createLabel("Welcome, " + user.getFullName(), Theme.FONT_TITLE, Theme.TEXT_PRIMARY);
        Color badgeColor = switch (user.getRole()) {
            case ADMIN -> Theme.ACCENT_PURPLE;
            case MENTOR -> Theme.ACCENT_WARNING;
            case LEARNER -> Theme.ACCENT_BLUE;
        };
        JLabel roleBadge = Theme.createBadge(user.getRole().getDisplayName().toUpperCase(), badgeColor);
        left.add(titleLabel);
        left.add(roleBadge);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setBackground(Theme.BG_SURFACE);

        JButton refreshBtn = Theme.createButton("REFRESH", Theme.ACCENT_MUTED, Color.WHITE, new Dimension(115, 36));
        refreshBtn.addActionListener(e -> {
            if (onRefresh != null) {
                onRefresh.run();
            }
        });

        JButton profileBtn = Theme.createButton("PROFILE & SKILLS", Theme.ACCENT_BLUE, Color.WHITE, new Dimension(165, 36));
        profileBtn.addActionListener(e -> new ProfileDialog(owner, service, user, () -> {
            titleLabel.setText("Welcome, " + user.getFullName());
            if (onRefresh != null) {
                onRefresh.run();
            }
        }).setVisible(true));

        right.add(refreshBtn);
        right.add(profileBtn);

        add(left, BorderLayout.WEST);
        add(right, BorderLayout.EAST);
    }

    public void refreshName(User user) {
        titleLabel.setText("Welcome, " + user.getFullName());
    }
}
