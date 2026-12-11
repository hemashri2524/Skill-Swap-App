package com.skillswap.ui;

import com.skillswap.model.AccessRequest;
import com.skillswap.model.Course;
import com.skillswap.model.User;
import com.skillswap.service.ServiceResult;
import com.skillswap.service.SkillSwapService;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * Dashboard for mentors: manage mentored courses, author content, review access requests, and swap skills.
 */
public class MentorDashboard extends JFrame {
    private final SkillSwapService service;
    private final User user;

    private DashboardHeader header;
    private JPanel myCoursesGrid;
    private JPanel allCoursesGrid;
    private DefaultTableModel requestsModel;
    private JTable requestsTable;
    private SkillSwapPanel skillSwapPanel;

    public MentorDashboard(SkillSwapService service, User user) {
        this.service = service;
        this.user = user;
        setTitle("Mentor Dashboard - " + user.getUsername());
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

        tabs.addTab("My Mentored Courses", createMyCoursesPanel());
        tabs.addTab("All Courses", createAllCoursesPanel());
        tabs.addTab("Access Requests", createRequestsPanel());
        skillSwapPanel = new SkillSwapPanel(service, user);
        tabs.addTab("Skill Swap Hub", skillSwapPanel);

        add(tabs, BorderLayout.CENTER);
    }

    private JPanel createMyCoursesPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(Theme.BG_DARK);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Theme.BG_DARK);
        top.add(Theme.createLabel("Courses You Are Mentoring", Theme.FONT_TITLE, Theme.ACCENT_PRIMARY), BorderLayout.WEST);

        JButton createCourseBtn = Theme.createButton("+ CREATE COURSE", Theme.ACCENT_SUCCESS, Color.WHITE, new Dimension(170, 38));
        createCourseBtn.addActionListener(e ->
                CourseEditorDialogs.showCreateCourseDialog(this, service, user, this::refreshAll));
        top.add(createCourseBtn, BorderLayout.EAST);

        myCoursesGrid = new JPanel(new GridLayout(0, 2, 14, 14));
        myCoursesGrid.setBackground(Theme.BG_DARK);
        JScrollPane scroll = new JScrollPane(myCoursesGrid);
        Theme.styleScrollPane(scroll);

        panel.add(top, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createAllCoursesPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(Theme.BG_DARK);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        panel.add(Theme.createLabel("Claim or Leave Mentoring Courses", Theme.FONT_TITLE, Theme.ACCENT_PRIMARY), BorderLayout.NORTH);

        allCoursesGrid = new JPanel(new GridLayout(0, 2, 14, 14));
        allCoursesGrid.setBackground(Theme.BG_DARK);
        JScrollPane scroll = new JScrollPane(allCoursesGrid);
        Theme.styleScrollPane(scroll);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createRequestsPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(Theme.BG_DARK);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        panel.add(Theme.createLabel("Pending Learner Requests (Your Mentored Courses)", Theme.FONT_TITLE, Theme.ACCENT_PRIMARY), BorderLayout.NORTH);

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
        JButton rejectBtn = Theme.createButton("REJECT SELECTED", Theme.ACCENT_DANGER, Color.WHITE, new Dimension(170, 40));
        JButton approveBtn = Theme.createButton("APPROVE SELECTED", Theme.ACCENT_SUCCESS, Color.WHITE, new Dimension(180, 40));

        rejectBtn.addActionListener(e -> reviewSelected(false));
        approveBtn.addActionListener(e -> reviewSelected(true));
        actions.add(rejectBtn);
        actions.add(approveBtn);

        panel.add(scroll, BorderLayout.CENTER);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private void reviewSelected(boolean approve) {
        int row = requestsTable.getSelectedRow();
        if (row < 0) {
            Theme.showError(this, "No Selection", "Select a pending request row first.");
            return;
        }
        String learner = String.valueOf(requestsModel.getValueAt(row, 0));
        String course = String.valueOf(requestsModel.getValueAt(row, 1));
        ServiceResult<Void> res = service.reviewAccessRequest(user.getUsername(), learner, course, approve);
        if (res.isSuccess()) {
            Theme.showInfo(this, "Request Updated", res.getMessage());
            refreshAll();
        } else {
            Theme.showError(this, "Action Failed", res.getMessage());
        }
    }

    public void refreshAll() {
        header.refreshName(user);
        refreshMyCourses();
        refreshAllCourses();
        refreshRequests();
        skillSwapPanel.refreshData();
    }

    private void refreshMyCourses() {
        myCoursesGrid.removeAll();
        List<String> mentored = service.getMentorCourses(user.getUsername());
        if (mentored.isEmpty()) {
            myCoursesGrid.add(Theme.createLabel(
                    "<html>You have not claimed any courses yet. Select courses from 'All Courses' or create a new one.</html>",
                    Theme.FONT_BODY, Theme.TEXT_SECONDARY));
        } else {
            for (String name : mentored) {
                Course course = service.getCourse(name);
                if (course != null) {
                    myCoursesGrid.add(buildMentoredCard(course));
                }
            }
        }
        myCoursesGrid.revalidate();
        myCoursesGrid.repaint();
    }

    private JPanel buildMentoredCard(Course course) {
        JPanel card = Theme.createCardPanel(Theme.ACCENT_SUCCESS);
        card.setLayout(new BorderLayout(10, 10));

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Theme.BG_CARD);
        top.add(Theme.createLabel(course.getName(), Theme.FONT_SUBTITLE, Theme.TEXT_PRIMARY), BorderLayout.WEST);
        top.add(Theme.createBadge("MENTORING", Theme.ACCENT_SUCCESS), BorderLayout.EAST);

        JPanel info = new JPanel(new GridLayout(0, 1, 4, 4));
        info.setBackground(Theme.BG_CARD);
        info.add(Theme.createLabel("<html>" + course.getDescription() + "</html>", Theme.FONT_SMALL, Theme.TEXT_SECONDARY));
        info.add(Theme.createLabel(
                course.getCategory() + " • " + course.getLevel() + " • Questions: " + course.getQuestions().size(),
                Theme.FONT_SMALL, Theme.ACCENT_PRIMARY));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setBackground(Theme.BG_CARD);
        JButton addQBtn = Theme.createButton("+ ADD QUESTION", Theme.ACCENT_BLUE, Color.WHITE, new Dimension(155, 36));
        addQBtn.addActionListener(e ->
                CourseEditorDialogs.showAddQuestionDialog(this, service, user, course.getName(), this::refreshAll));
        actions.add(addQBtn);

        card.add(top, BorderLayout.NORTH);
        card.add(info, BorderLayout.CENTER);
        card.add(actions, BorderLayout.SOUTH);
        return card;
    }

    private void refreshAllCourses() {
        allCoursesGrid.removeAll();
        List<String> mentored = service.getMentorCourses(user.getUsername());
        for (Course course : service.getAllCourses()) {
            boolean isMentoring = mentored.contains(course.getName());
            JPanel card = Theme.createCardPanel(isMentoring ? Theme.ACCENT_SUCCESS : Theme.BORDER_SUBTLE);
            card.setLayout(new BorderLayout(10, 10));

            JPanel top = new JPanel(new BorderLayout());
            top.setBackground(Theme.BG_CARD);
            top.add(Theme.createLabel(course.getName(), Theme.FONT_SUBTITLE, Theme.TEXT_PRIMARY), BorderLayout.WEST);
            top.add(Theme.createBadge(course.getCategory(), Theme.ACCENT_MUTED), BorderLayout.EAST);

            JPanel info = new JPanel(new GridLayout(0, 1, 4, 4));
            info.setBackground(Theme.BG_CARD);
            info.add(Theme.createLabel("<html>" + course.getDescription() + "</html>", Theme.FONT_SMALL, Theme.TEXT_SECONDARY));
            info.add(Theme.createLabel("Questions: " + course.getQuestions().size(), Theme.FONT_SMALL, Theme.ACCENT_PRIMARY));

            JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
            bottom.setBackground(Theme.BG_CARD);
            JButton toggleBtn = isMentoring
                    ? Theme.createButton("LEAVE COURSE", Theme.ACCENT_MUTED)
                    : Theme.createButton("MENTOR COURSE", Theme.ACCENT_WARNING);
            toggleBtn.addActionListener(e -> {
                ServiceResult<Void> res = isMentoring
                        ? service.removeMentorFromCourse(user.getUsername(), course.getName())
                        : service.assignMentorToCourse(user.getUsername(), course.getName());
                if (res.isSuccess()) {
                    refreshAll();
                } else {
                    Theme.showError(this, "Error", res.getMessage());
                }
            });
            bottom.add(toggleBtn);

            card.add(top, BorderLayout.NORTH);
            card.add(info, BorderLayout.CENTER);
            card.add(bottom, BorderLayout.SOUTH);
            allCoursesGrid.add(card);
        }
        allCoursesGrid.revalidate();
        allCoursesGrid.repaint();
    }

    private void refreshRequests() {
        requestsModel.setRowCount(0);
        for (AccessRequest req : service.getPendingRequestsForMentor(user.getUsername())) {
            requestsModel.addRow(new Object[]{
                    req.getLearnerUsername(),
                    req.getCourseName(),
                    req.getRequestedAt().substring(0, Math.min(19, req.getRequestedAt().length())).replace('T', ' '),
                    req.getStatus().getLabel()
            });
        }
    }
}
