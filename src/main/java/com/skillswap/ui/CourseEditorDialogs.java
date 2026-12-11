package com.skillswap.ui;

import com.skillswap.model.Course;
import com.skillswap.model.Question;
import com.skillswap.model.User;
import com.skillswap.service.ServiceResult;
import com.skillswap.service.SkillSwapService;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.util.Arrays;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

/**
 * Shared modal dialogs for authoring courses and quiz questions.
 */
public final class CourseEditorDialogs {
    private CourseEditorDialogs() {
    }

    public static void showCreateCourseDialog(Frame owner, SkillSwapService service, User actor, Runnable onCreated) {
        JDialog dialog = new JDialog(owner, "Create New Course", true);
        dialog.setSize(480, 390);
        dialog.setLocationRelativeTo(owner);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Theme.BG_SURFACE);
        panel.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = Theme.defaultInsets();
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField nameField = Theme.createTextField(20);
        JTextField categoryField = Theme.createTextField(20);
        categoryField.setText("Programming");
        JComboBox<String> levelCombo = Theme.createComboBox(new String[]{"Beginner", "Intermediate", "Advanced"});
        JTextArea descArea = Theme.createTextArea(4, 20);
        JScrollPane descScroll = new JScrollPane(descArea);
        Theme.styleScrollPane(descScroll);

        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(Theme.createLabel("Course Name:", Theme.FONT_BODY_BOLD, Theme.TEXT_PRIMARY), gbc);
        gbc.gridx = 1;
        panel.add(nameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(Theme.createLabel("Category:", Theme.FONT_BODY_BOLD, Theme.TEXT_PRIMARY), gbc);
        gbc.gridx = 1;
        panel.add(categoryField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(Theme.createLabel("Level:", Theme.FONT_BODY_BOLD, Theme.TEXT_PRIMARY), gbc);
        gbc.gridx = 1;
        panel.add(levelCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(Theme.createLabel("Description:", Theme.FONT_BODY_BOLD, Theme.TEXT_PRIMARY), gbc);
        gbc.gridx = 1;
        panel.add(descScroll, gbc);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setBackground(Theme.BG_SURFACE);
        JButton cancelBtn = Theme.createButton("CANCEL", Theme.ACCENT_MUTED, Color.WHITE, new Dimension(110, 36));
        JButton saveBtn = Theme.createButton("CREATE COURSE", Theme.ACCENT_SUCCESS, Color.WHITE, new Dimension(150, 36));
        cancelBtn.addActionListener(e -> dialog.dispose());
        saveBtn.addActionListener(e -> {
            ServiceResult<Course> res = service.createCourse(
                    actor.getUsername(),
                    nameField.getText(),
                    categoryField.getText(),
                    String.valueOf(levelCombo.getSelectedItem()),
                    descArea.getText()
            );
            if (res.isSuccess()) {
                Theme.showInfo(dialog, "Course Created", res.getMessage());
                dialog.dispose();
                if (onCreated != null) {
                    onCreated.run();
                }
            } else {
                Theme.showError(dialog, "Validation Error", res.getMessage());
            }
        });
        buttons.add(cancelBtn);
        buttons.add(saveBtn);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        panel.add(buttons, gbc);

        dialog.setContentPane(panel);
        dialog.setVisible(true);
    }

    public static void showAddQuestionDialog(Frame owner, SkillSwapService service, User actor, String courseName, Runnable onAdded) {
        JDialog dialog = new JDialog(owner, "Add Question - " + courseName, true);
        dialog.setSize(540, 480);
        dialog.setLocationRelativeTo(owner);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Theme.BG_SURFACE);
        panel.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = Theme.defaultInsets();
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField promptField = Theme.createTextField(24);
        JTextField optA = Theme.createTextField(24);
        JTextField optB = Theme.createTextField(24);
        JTextField optC = Theme.createTextField(24);
        JTextField optD = Theme.createTextField(24);
        JComboBox<String> correctCombo = Theme.createComboBox(new String[]{"Option A", "Option B", "Option C", "Option D"});
        JTextField explanationField = Theme.createTextField(24);

        addRow(panel, gbc, 0, "Question Prompt:", promptField);
        addRow(panel, gbc, 1, "Option A:", optA);
        addRow(panel, gbc, 2, "Option B:", optB);
        addRow(panel, gbc, 3, "Option C:", optC);
        addRow(panel, gbc, 4, "Option D:", optD);
        addRow(panel, gbc, 5, "Correct Answer:", correctCombo);
        addRow(panel, gbc, 6, "Explanation:", explanationField);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setBackground(Theme.BG_SURFACE);
        JButton cancelBtn = Theme.createButton("CANCEL", Theme.ACCENT_MUTED, Color.WHITE, new Dimension(110, 36));
        JButton saveBtn = Theme.createButton("ADD QUESTION", Theme.ACCENT_SUCCESS, Color.WHITE, new Dimension(150, 36));
        cancelBtn.addActionListener(e -> dialog.dispose());
        saveBtn.addActionListener(e -> {
            if (optA.getText().trim().isEmpty() || optB.getText().trim().isEmpty()
                    || optC.getText().trim().isEmpty() || optD.getText().trim().isEmpty()) {
                Theme.showError(dialog, "Validation Error", "All 4 answer options are required.");
                return;
            }
            ServiceResult<Question> res = service.addQuestionToCourse(
                    actor.getUsername(),
                    courseName,
                    promptField.getText(),
                    Arrays.asList(
                            formatOption("A. ", optA.getText()),
                            formatOption("B. ", optB.getText()),
                            formatOption("C. ", optC.getText()),
                            formatOption("D. ", optD.getText())
                    ),
                    correctCombo.getSelectedIndex(),
                    explanationField.getText()
            );
            if (res.isSuccess()) {
                Theme.showInfo(dialog, "Added", res.getMessage());
                dialog.dispose();
                if (onAdded != null) {
                    onAdded.run();
                }
            } else {
                Theme.showError(dialog, "Error", res.getMessage());
            }
        });
        buttons.add(cancelBtn);
        buttons.add(saveBtn);

        gbc.gridx = 0; gbc.gridy = 7; gbc.gridwidth = 2;
        panel.add(buttons, gbc);

        dialog.setContentPane(panel);
        dialog.setVisible(true);
    }

    private static void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, java.awt.Component comp) {
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(Theme.createLabel(label, Theme.FONT_BODY_BOLD, Theme.TEXT_PRIMARY), gbc);
        gbc.gridx = 1;
        panel.add(comp, gbc);
    }

    private static String formatOption(String prefix, String text) {
        String trimmed = text.trim();
        return trimmed.startsWith(prefix) ? trimmed : prefix + trimmed;
    }
}
