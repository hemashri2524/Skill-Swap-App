package com.skillswap.ui;

import com.skillswap.model.AccessRequest;
import com.skillswap.model.Course;
import com.skillswap.model.Role;
import com.skillswap.model.SkillSwapRequest;
import com.skillswap.model.User;
import com.skillswap.service.ServiceResult;
import com.skillswap.service.SkillSwapService;
import com.skillswap.service.SkillSwapService.PlatformStats;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

/**
 * Administrator dashboard with platform analytics, course management, user governance, and approvals.
 */
public class AdminDashboard extends JFrame {
    private final SkillSwapService service;
    private final User user;

    private DashboardHeader header;
    private JPanel statsGrid;
    private DefaultTableModel requestsModel;
    private JTable requestsTable;
    private DefaultTableModel usersModel;
    private JTable usersTable;
    private JPanel coursesGrid;
    private DefaultTableModel swapsModel;

    public AdminDashboard(SkillSwapService service, User user) {
        this.service = service;
        this.user = user;
        setTitle("Admin Dashboard - " + user.getUsername());
        setSize(1080, 740);
        setMinimumSize(new Dimension(940, 640));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initUI();
        refreshAll();
    }

    private void initUI() {
        setLayout(new BorderLayout());
        header = new DashboardHeader(this, service, user, this::refreshAll);
        add(header, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        Theme.styleTabbedPane(tabs);

        tabs.addTab("Overview", createOverviewPanel());
        tabs.addTab("Access Requests", createRequestsPanel());
        tabs.addTab("Manage Courses", createCoursesPanel());
        tabs.addTab("Manage Users", createUsersPanel());
        tabs.addTab("Skill Swaps Monitor", createSwapsMonitorPanel());

        add(tabs, BorderLayout.CENTER);
    }

    private JPanel createOverviewPanel() {
        JPanel panel = new JPanel(new BorderLayout(16, 16));
        panel.setBackground(Theme.BG_DARK);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.add(Theme.createLabel("Platform Health & Activity Summary", Theme.FONT_TITLE, Theme.ACCENT_PRIMARY), BorderLayout.NORTH);

        statsGrid = new JPanel(new GridLayout(2, 3, 16, 16));
        statsGrid.setBackground(Theme.BG_DARK);
        panel.add(statsGrid, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createRequestsPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(Theme.BG_DARK);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        panel.add(Theme.createLabel("All Pending Course Access Requests", Theme.FONT_TITLE, Theme.ACCENT_PRIMARY), BorderLayout.NORTH);

        requestsModel = new DefaultTableModel(new String[]{"Learner", "Course", "Requested At", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        requestsTable = new JTable(requestsModel);
        Theme.styleTable(requestsTable);
        JScrollPane scroll = new JScrollPane(requestsTable);
        Theme.styleScrollPane(scroll);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setBackground(Theme.BG_DARK);
        JButton rejectBtn = Theme.createButton("REJECT SELECTED", Theme.ACCENT_DANGER);
        JButton approveBtn = Theme.createButton("APPROVE SELECTED", Theme.ACCENT_SUCCESS);
        rejectBtn.addActionListener(e -> reviewSelectedRequest(false));
        approveBtn.addActionListener(e -> reviewSelectedRequest(true));
        actions.add(rejectBtn);
        actions.add(approveBtn);

        panel.add(scroll, BorderLayout.CENTER);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createCoursesPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(Theme.BG_DARK);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Theme.BG_DARK);
        top.add(Theme.createLabel("Course Catalog & Quiz Authoring", Theme.FONT_TITLE, Theme.ACCENT_PRIMARY), BorderLayout.WEST);

        JButton addCourseBtn = Theme.createButton("+ CREATE COURSE", Theme.ACCENT_SUCCESS);
        addCourseBtn.addActionListener(e ->
                CourseEditorDialogs.showCreateCourseDialog(this, service, user, this::refreshAll));
        top.add(addCourseBtn, BorderLayout.EAST);

        coursesGrid = new JPanel(new GridLayout(0, 2, 14, 14));
        coursesGrid.setBackground(Theme.BG_DARK);
        JScrollPane scroll = new JScrollPane(coursesGrid);
        Theme.styleScrollPane(scroll);

        panel.add(top, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createUsersPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(Theme.BG_DARK);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        panel.add(Theme.createLabel("Registered Users", Theme.FONT_TITLE, Theme.ACCENT_PRIMARY), BorderLayout.NORTH);

        usersModel = new DefaultTableModel(new String[]{"Username", "Full Name", "Role", "Email", "Offers", "Wants"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        usersTable = new JTable(usersModel);
        Theme.styleTable(usersTable);
        JScrollPane scroll = new JScrollPane(usersTable);
        Theme.styleScrollPane(scroll);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setBackground(Theme.BG_DARK);
        JComboBox<String> roleCombo = Theme.createComboBox(new String[]{"Learner", "Mentor", "Admin"});
        JButton changeRoleBtn = Theme.createButton("UPDATE ROLE", Theme.ACCENT_BLUE);
        JButton deleteBtn = Theme.createButton("DELETE USER", Theme.ACCENT_DANGER);

        changeRoleBtn.addActionListener(e -> {
            int row = usersTable.getSelectedRow();
            if (row < 0) {
                Theme.showError(this, "No Selection", "Select a user first.");
                return;
            }
            String target = String.valueOf(usersModel.getValueAt(row, 0));
            Role newRole = Role.fromString(String.valueOf(roleCombo.getSelectedItem()));
            ServiceResult<Void> res = service.updateUserRole(user.getUsername(), target, newRole);
            if (res.isSuccess()) {
                Theme.showInfo(this, "Updated", res.getMessage());
                refreshAll();
            } else {
                Theme.showError(this, "Error", res.getMessage());
            }
        });

        deleteBtn.addActionListener(e -> {
            int row = usersTable.getSelectedRow();
            if (row < 0) {
                Theme.showError(this, "No Selection", "Select a user first.");
                return;
            }
            String target = String.valueOf(usersModel.getValueAt(row, 0));
            if (Theme.confirm(this, "Confirm Delete", "Delete user '" + target + "' and their requests/swaps?")) {
                ServiceResult<Void> res = service.deleteUser(user.getUsername(), target);
                if (res.isSuccess()) {
                    Theme.showInfo(this, "Deleted", res.getMessage());
                    refreshAll();
                } else {
                    Theme.showError(this, "Error", res.getMessage());
                }
            }
        });

        actions.add(Theme.createLabel("Set Role:", Theme.FONT_BODY_BOLD, Theme.TEXT_SECONDARY));
        actions.add(roleCombo);
        actions.add(changeRoleBtn);
        actions.add(deleteBtn);

        panel.add(scroll, BorderLayout.CENTER);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createSwapsMonitorPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(Theme.BG_DARK);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        panel.add(Theme.createLabel("Community Skill Swap Activity", Theme.FONT_TITLE, Theme.ACCENT_PRIMARY), BorderLayout.NORTH);

        swapsModel = new DefaultTableModel(new String[]{"ID", "Requester", "Recipient", "Offered", "Requested", "Schedule", "Status", "Rating"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(swapsModel);
        Theme.styleTable(table);
        JScrollPane scroll = new JScrollPane(table);
        Theme.styleScrollPane(scroll);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private void reviewSelectedRequest(boolean approve) {
        int row = requestsTable.getSelectedRow();
        if (row < 0) {
            Theme.showError(this, "No Selection", "Select a pending request first.");
            return;
        }
        String learner = String.valueOf(requestsModel.getValueAt(row, 0));
        String course = String.valueOf(requestsModel.getValueAt(row, 1));
        ServiceResult<Void> res = service.reviewAccessRequest(user.getUsername(), learner, course, approve);
        if (res.isSuccess()) {
            Theme.showInfo(this, "Request Updated", res.getMessage());
            refreshAll();
        } else {
            Theme.showError(this, "Error", res.getMessage());
        }
    }

    public void refreshAll() {
        header.refreshName(user);
        refreshStats();
        refreshRequests();
        refreshCourses();
        refreshUsers();
        refreshSwaps();
    }

    private void refreshStats() {
        statsGrid.removeAll();
        PlatformStats stats = service.getPlatformStats();
        statsGrid.add(buildMetricCard("Registered Users", String.valueOf(stats.totalUsers), Theme.ACCENT_BLUE));
        statsGrid.add(buildMetricCard("Available Courses", String.valueOf(stats.totalCourses), Theme.ACCENT_PRIMARY));
        statsGrid.add(buildMetricCard("Pending Course Requests", String.valueOf(stats.pendingAccessRequests), Theme.ACCENT_WARNING));
        statsGrid.add(buildMetricCard("Total Skill Swaps", String.valueOf(stats.totalSwaps), Theme.ACCENT_PURPLE));
        statsGrid.add(buildMetricCard("Completed Swaps", String.valueOf(stats.completedSwaps), Theme.ACCENT_SUCCESS));
        statsGrid.add(buildMetricCard("Quiz Pass Rate", String.format("%.1f%% (%d runs)", stats.quizPassRate, stats.totalQuizAttempts), Theme.ACCENT_SUCCESS));
        statsGrid.revalidate();
        statsGrid.repaint();
    }

    private JPanel buildMetricCard(String title, String value, Color accent) {
        JPanel card = Theme.createCardPanel(accent);
        card.setLayout(new GridLayout(2, 1, 8, 8));
        JLabel titleLbl = Theme.createLabel(title, Theme.FONT_SUBTITLE, Theme.TEXT_SECONDARY);
        titleLbl.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel valueLbl = Theme.createLabel(value, Theme.FONT_HERO, accent);
        valueLbl.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(titleLbl);
        card.add(valueLbl);
        return card;
    }

    private void refreshRequests() {
        requestsModel.setRowCount(0);
        for (AccessRequest req : service.getPendingAccessRequests()) {
            requestsModel.addRow(new Object[]{
                    req.getLearnerUsername(),
                    req.getCourseName(),
                    req.getRequestedAt().substring(0, Math.min(19, req.getRequestedAt().length())).replace('T', ' '),
                    req.getStatus().getLabel()
            });
        }
    }

    private void refreshCourses() {
        coursesGrid.removeAll();
        for (Course c : service.getAllCourses()) {
            JPanel card = Theme.createCardPanel(Theme.BORDER_SUBTLE);
            card.setLayout(new BorderLayout(10, 10));

            JPanel top = new JPanel(new BorderLayout());
            top.setBackground(Theme.BG_CARD);
            top.add(Theme.createLabel(c.getName(), Theme.FONT_SUBTITLE, Theme.TEXT_PRIMARY), BorderLayout.WEST);
            top.add(Theme.createBadge(c.getCategory() + " • " + c.getLevel(), Theme.ACCENT_BLUE), BorderLayout.EAST);

            JPanel info = new JPanel(new GridLayout(0, 1, 4, 4));
            info.setBackground(Theme.BG_CARD);
            info.add(Theme.createLabel("<html>" + c.getDescription() + "</html>", Theme.FONT_SMALL, Theme.TEXT_SECONDARY));
            info.add(Theme.createLabel("Total Questions: " + c.getQuestions().size(), Theme.FONT_SMALL, Theme.ACCENT_PRIMARY));

            JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
            bottom.setBackground(Theme.BG_CARD);
            JButton addQBtn = Theme.createButton("+ ADD QUESTION", Theme.ACCENT_BLUE, Color.WHITE, new Dimension(155, 36));
            addQBtn.addActionListener(e ->
                    CourseEditorDialogs.showAddQuestionDialog(this, service, user, c.getName(), this::refreshAll));
            bottom.add(addQBtn);

            card.add(top, BorderLayout.NORTH);
            card.add(info, BorderLayout.CENTER);
            card.add(bottom, BorderLayout.SOUTH);
            coursesGrid.add(card);
        }
        coursesGrid.revalidate();
        coursesGrid.repaint();
    }

    private void refreshUsers() {
        usersModel.setRowCount(0);
        for (User u : service.getAllUsers()) {
            usersModel.addRow(new Object[]{
                    u.getUsername(),
                    u.getFullName(),
                    u.getRole().getDisplayName(),
                    u.getEmail(),
                    String.join(", ", u.getSkillsOffered()),
                    String.join(", ", u.getSkillsWanted())
            });
        }
    }

    private void refreshSwaps() {
        swapsModel.setRowCount(0);
        for (SkillSwapRequest s : service.getAllSwaps()) {
            swapsModel.addRow(new Object[]{
                    s.getId(),
                    s.getRequesterUsername(),
                    s.getRecipientUsername(),
                    s.getOfferedSkill(),
                    s.getRequestedSkill(),
                    s.getProposedSchedule(),
                    s.getStatus().getLabel(),
                    s.getRating() > 0 ? s.getRating() + "/5" : "-"
            });
        }
    }
}
