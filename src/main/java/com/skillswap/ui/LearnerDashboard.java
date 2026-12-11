package com.skillswap.ui;

import com.skillswap.model.Course;
import com.skillswap.model.EnrollmentStatus;
import com.skillswap.model.QuizAttempt;
import com.skillswap.model.User;
import com.skillswap.service.ServiceResult;
import com.skillswap.service.SkillSwapService;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * Dashboard for learners: browse & request courses, take quizzes, track history, and swap skills.
 */
public class LearnerDashboard extends JFrame {
    private final SkillSwapService service;
    private final User user;

    private DashboardHeader header;
    private JTextField searchField;
    private JComboBox<String> categoryFilter;
    private JPanel browseGrid;
    private JPanel enrolledGrid;
    private DefaultTableModel historyModel;
    private SkillSwapPanel skillSwapPanel;

    public LearnerDashboard(SkillSwapService service, User user) {
        this.service = service;
        this.user = user;
        setTitle("Learner Dashboard - " + user.getUsername());
        setSize(1060, 720);
        setMinimumSize(new Dimension(920, 620));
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

        tabs.addTab("Browse Courses", createBrowsePanel());
        tabs.addTab("My Enrolled Courses", createMyCoursesPanel());
        skillSwapPanel = new SkillSwapPanel(service, user);
        tabs.addTab("Skill Swap Hub", skillSwapPanel);
        tabs.addTab("Quiz History", createHistoryPanel());

        add(tabs, BorderLayout.CENTER);
    }

    private JPanel createBrowsePanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(Theme.BG_DARK);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel top = new JPanel(new BorderLayout(10, 8));
        top.setBackground(Theme.BG_DARK);
        top.add(Theme.createLabel("Browse & Request Course Access", Theme.FONT_TITLE, Theme.ACCENT_PRIMARY), BorderLayout.WEST);

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filters.setBackground(Theme.BG_DARK);
        searchField = Theme.createTextField(16);
        categoryFilter = Theme.createComboBox(buildCategoriesArray());
        JButton filterBtn = Theme.createButton("FILTER", Theme.ACCENT_BLUE, Color.WHITE, new Dimension(100, 36));
        filterBtn.addActionListener(e -> refreshBrowse());
        searchField.addActionListener(e -> refreshBrowse());
        categoryFilter.addActionListener(e -> refreshBrowse());

        filters.add(Theme.createLabel("Search:", Theme.FONT_BODY_BOLD, Theme.TEXT_SECONDARY));
        filters.add(searchField);
        filters.add(Theme.createLabel("Category:", Theme.FONT_BODY_BOLD, Theme.TEXT_SECONDARY));
        filters.add(categoryFilter);
        filters.add(filterBtn);
        top.add(filters, BorderLayout.EAST);

        browseGrid = new JPanel(new GridLayout(0, 2, 14, 14));
        browseGrid.setBackground(Theme.BG_DARK);
        JScrollPane scroll = new JScrollPane(browseGrid);
        Theme.styleScrollPane(scroll);

        panel.add(top, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createMyCoursesPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(Theme.BG_DARK);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        panel.add(Theme.createLabel("My Enrolled Courses & Progress", Theme.FONT_TITLE, Theme.ACCENT_PRIMARY), BorderLayout.NORTH);

        enrolledGrid = new JPanel(new GridLayout(0, 2, 14, 14));
        enrolledGrid.setBackground(Theme.BG_DARK);
        JScrollPane scroll = new JScrollPane(enrolledGrid);
        Theme.styleScrollPane(scroll);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(Theme.BG_DARK);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        panel.add(Theme.createLabel("Quiz Attempt History", Theme.FONT_TITLE, Theme.ACCENT_PRIMARY), BorderLayout.NORTH);

        historyModel = new DefaultTableModel(new String[]{"Course", "Score", "Percentage", "Status", "Duration", "Completed At"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(historyModel);
        Theme.styleTable(table);
        JScrollPane scroll = new JScrollPane(table);
        Theme.styleScrollPane(scroll);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private String[] buildCategoriesArray() {
        List<String> cats = service.getCourseCategories();
        String[] arr = new String[cats.size() + 1];
        arr[0] = "All Categories";
        for (int i = 0; i < cats.size(); i++) {
            arr[i + 1] = cats.get(i);
        }
        return arr;
    }

    public void refreshAll() {
        header.refreshName(user);
        refreshBrowse();
        refreshEnrolled();
        refreshHistory();
        skillSwapPanel.refreshData();
    }

    private void refreshBrowse() {
        browseGrid.removeAll();
        String query = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase(Locale.ROOT);
        String selectedCat = String.valueOf(categoryFilter.getSelectedItem());

        for (Course course : service.getAllCourses()) {
            if (!"All Categories".equals(selectedCat) && !course.getCategory().equalsIgnoreCase(selectedCat)) {
                continue;
            }
            if (!query.isEmpty() && !course.getName().toLowerCase(Locale.ROOT).contains(query)
                    && !course.getDescription().toLowerCase(Locale.ROOT).contains(query)) {
                continue;
            }
            browseGrid.add(buildBrowseCard(course));
        }
        browseGrid.revalidate();
        browseGrid.repaint();
    }

    private JPanel buildBrowseCard(Course course) {
        EnrollmentStatus status = service.getCourseStatusForLearner(user.getUsername(), course.getName());
        Color border = status == EnrollmentStatus.APPROVED ? Theme.ACCENT_SUCCESS
                : (status == EnrollmentStatus.PENDING ? Theme.ACCENT_WARNING : Theme.BORDER_SUBTLE);

        JPanel card = Theme.createCardPanel(border);
        card.setLayout(new BorderLayout(10, 10));

        JPanel top = new JPanel(new BorderLayout(8, 0));
        top.setBackground(Theme.BG_CARD);
        top.add(Theme.createLabel(course.getName(), Theme.FONT_SUBTITLE, Theme.TEXT_PRIMARY), BorderLayout.WEST);
        top.add(Theme.createBadge(course.getCategory() + " • " + course.getLevel(), Theme.ACCENT_MUTED), BorderLayout.EAST);

        JPanel info = new JPanel(new GridLayout(0, 1, 4, 4));
        info.setBackground(Theme.BG_CARD);
        info.add(Theme.createLabel("<html>" + course.getDescription() + "</html>", Theme.FONT_SMALL, Theme.TEXT_SECONDARY));
        info.add(Theme.createLabel("Questions: " + course.getQuestions().size(), Theme.FONT_SMALL, Theme.ACCENT_PRIMARY));

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        bottom.setBackground(Theme.BG_CARD);

        if (status == EnrollmentStatus.APPROVED) {
            JButton enrolledBtn = Theme.createButton("ENROLLED", Theme.ACCENT_SUCCESS);
            enrolledBtn.setEnabled(false);
            bottom.add(enrolledBtn);
        } else if (status == EnrollmentStatus.PENDING) {
            JButton pendingBtn = Theme.createButton("PENDING APPROVAL", Theme.ACCENT_WARNING);
            pendingBtn.setEnabled(false);
            bottom.add(pendingBtn);
        } else {
            String label = status == EnrollmentStatus.REJECTED ? "RE-REQUEST ACCESS" : "REQUEST ACCESS";
            JButton reqBtn = Theme.createButton(label, Theme.ACCENT_BLUE);
            reqBtn.addActionListener(e -> {
                ServiceResult<?> res = service.requestCourseAccess(user.getUsername(), course.getName());
                if (res.isSuccess()) {
                    Theme.showInfo(this, "Request Submitted", res.getMessage());
                    refreshAll();
                } else {
                    Theme.showError(this, "Notice", res.getMessage());
                }
            });
            bottom.add(reqBtn);
        }

        card.add(top, BorderLayout.NORTH);
        card.add(info, BorderLayout.CENTER);
        card.add(bottom, BorderLayout.SOUTH);
        return card;
    }

    private void refreshEnrolled() {
        enrolledGrid.removeAll();
        List<Course> enrolled = service.getEnrolledCourses(user.getUsername());
        if (enrolled.isEmpty()) {
            enrolledGrid.add(Theme.createLabel(
                    "<html>No courses enrolled yet. Request access from the Browse Courses tab.</html>",
                    Theme.FONT_BODY, Theme.TEXT_SECONDARY));
        } else {
            for (Course course : enrolled) {
                enrolledGrid.add(buildEnrolledCard(course));
            }
        }
        enrolledGrid.revalidate();
        enrolledGrid.repaint();
    }

    private JPanel buildEnrolledCard(Course course) {
        QuizAttempt best = service.getBestAttemptForCourse(user.getUsername(), course.getName());
        JPanel card = Theme.createCardPanel(Theme.ACCENT_SUCCESS);
        card.setLayout(new BorderLayout(10, 10));

        JPanel top = new JPanel(new BorderLayout(8, 0));
        top.setBackground(Theme.BG_CARD);
        top.add(Theme.createLabel(course.getName(), Theme.FONT_SUBTITLE, Theme.TEXT_PRIMARY), BorderLayout.WEST);
        if (best != null) {
            top.add(Theme.createBadge(
                    String.format("BEST: %.0f%%", best.getPercentage()),
                    best.isPassed() ? Theme.ACCENT_SUCCESS : Theme.ACCENT_WARNING), BorderLayout.EAST);
        } else {
            top.add(Theme.createBadge("NOT ATTEMPTED", Theme.ACCENT_MUTED), BorderLayout.EAST);
        }

        JPanel info = new JPanel(new GridLayout(0, 1, 4, 4));
        info.setBackground(Theme.BG_CARD);
        info.add(Theme.createLabel("<html>" + course.getDescription() + "</html>", Theme.FONT_SMALL, Theme.TEXT_SECONDARY));
        info.add(Theme.createLabel("Total Questions: " + course.getQuestions().size(), Theme.FONT_SMALL, Theme.ACCENT_PRIMARY));

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        bottom.setBackground(Theme.BG_CARD);
        JButton startBtn = Theme.createButton("START QUIZ", Theme.ACCENT_SUCCESS);
        startBtn.addActionListener(e -> new QuizFrame(service, user, course, this::refreshAll).setVisible(true));
        bottom.add(startBtn);

        card.add(top, BorderLayout.NORTH);
        card.add(info, BorderLayout.CENTER);
        card.add(bottom, BorderLayout.SOUTH);
        return card;
    }

    private void refreshHistory() {
        historyModel.setRowCount(0);
        for (QuizAttempt a : service.getQuizAttemptsForUser(user.getUsername())) {
            historyModel.addRow(new Object[]{
                    a.getCourseName(),
                    a.getScore() + " / " + a.getTotalQuestions(),
                    String.format("%.1f%%", a.getPercentage()),
                    a.isPassed() ? "PASSED" : "FAILED",
                    String.format("%02d:%02d", a.getDurationSeconds() / 60, a.getDurationSeconds() % 60),
                    a.getCompletedAt().substring(0, Math.min(19, a.getCompletedAt().length())).replace('T', ' ')
            });
        }
    }
}
