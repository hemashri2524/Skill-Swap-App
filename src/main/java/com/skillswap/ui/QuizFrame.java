package com.skillswap.ui;

import com.skillswap.model.Course;
import com.skillswap.model.Question;
import com.skillswap.model.QuizAttempt;
import com.skillswap.model.User;
import com.skillswap.service.SkillSwapService;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.Timer;

/**
 * Interactive quiz runner supporting bidirectional navigation, live timer, and full post-quiz review.
 */
public class QuizFrame extends JFrame {
    private final SkillSwapService service;
    private final User user;
    private final Course course;
    private final List<Question> questions;
    private final int[] selectedAnswers;
    private final Runnable onCompleted;

    private int currentIndex = 0;
    private long elapsedSeconds = 0;
    private Timer timer;

    private JLabel progressLabel;
    private JLabel timerLabel;
    private JProgressBar progressBar;
    private JLabel questionLabel;
    private JRadioButton[] optionButtons;
    private ButtonGroup optionsGroup;
    private JButton prevBtn;
    private JButton nextBtn;
    private JPanel pillsPanel;

    public QuizFrame(SkillSwapService service, User user, Course course, Runnable onCompleted) {
        this.service = service;
        this.user = user;
        this.course = course;
        this.questions = course.getQuestions();
        this.selectedAnswers = new int[questions.size()];
        for (int i = 0; i < selectedAnswers.length; i++) {
            selectedAnswers[i] = -1;
        }
        this.onCompleted = onCompleted;

        setTitle(course.getName() + " - Assessment Quiz");
        setSize(900, 650);
        setMinimumSize(new Dimension(780, 560));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        if (questions.isEmpty()) {
            Theme.showInfo(this, "No Questions", "This course does not have any quiz questions yet.");
            dispose();
            return;
        }

        setupUI();
        startTimer();
        loadQuestion();
    }

    private void setupUI() {
        JPanel main = new JPanel(new BorderLayout(16, 16));
        main.setBackground(Theme.BG_DARK);
        main.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setBackground(Theme.BG_DARK);

        JPanel infoRow = new JPanel(new BorderLayout());
        infoRow.setBackground(Theme.BG_DARK);
        progressLabel = Theme.createLabel("", Theme.FONT_SUBTITLE, Theme.ACCENT_PRIMARY);
        timerLabel = Theme.createLabel("Elapsed: 00:00", Theme.FONT_BODY_BOLD, Theme.ACCENT_WARNING);
        infoRow.add(progressLabel, BorderLayout.WEST);
        infoRow.add(timerLabel, BorderLayout.EAST);

        progressBar = new JProgressBar(0, questions.size());
        progressBar.setForeground(Theme.ACCENT_SUCCESS);
        progressBar.setBackground(Theme.BG_SURFACE);
        progressBar.setStringPainted(true);

        pillsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        pillsPanel.setBackground(Theme.BG_DARK);

        topPanel.add(infoRow, BorderLayout.NORTH);
        topPanel.add(progressBar, BorderLayout.CENTER);
        topPanel.add(pillsPanel, BorderLayout.SOUTH);
        main.add(topPanel, BorderLayout.NORTH);

        JPanel questionCard = Theme.createCardPanel(Theme.ACCENT_BLUE);
        questionCard.setLayout(new BorderLayout(14, 14));

        questionLabel = Theme.createLabel("", Theme.FONT_TITLE, Theme.TEXT_PRIMARY);
        questionCard.add(questionLabel, BorderLayout.NORTH);

        JPanel optionsPanel = new JPanel(new GridLayout(4, 1, 10, 10));
        optionsPanel.setBackground(Theme.BG_CARD);
        optionsGroup = new ButtonGroup();
        optionButtons = new JRadioButton[4];

        for (int i = 0; i < 4; i++) {
            final int optionIdx = i;
            JRadioButton radio = new JRadioButton();
            radio.setFont(Theme.FONT_BODY);
            radio.setBackground(Theme.BG_SURFACE);
            radio.setForeground(Theme.TEXT_PRIMARY);
            radio.setFocusPainted(false);
            radio.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
            radio.addActionListener(e -> {
                selectedAnswers[currentIndex] = optionIdx;
                refreshPills();
            });
            optionsGroup.add(radio);
            optionsPanel.add(radio);
            optionButtons[i] = radio;
        }
        questionCard.add(optionsPanel, BorderLayout.CENTER);
        main.add(questionCard, BorderLayout.CENTER);

        JPanel navPanel = new JPanel(new BorderLayout());
        navPanel.setBackground(Theme.BG_DARK);
        prevBtn = Theme.createButton("PREVIOUS", Theme.ACCENT_MUTED);
        nextBtn = Theme.createButton("NEXT QUESTION", Theme.ACCENT_BLUE);

        prevBtn.addActionListener(e -> {
            if (currentIndex > 0) {
                currentIndex--;
                loadQuestion();
            }
        });
        nextBtn.addActionListener(e -> {
            if (currentIndex < questions.size() - 1) {
                currentIndex++;
                loadQuestion();
            } else {
                submitQuiz();
            }
        });

        navPanel.add(prevBtn, BorderLayout.WEST);
        navPanel.add(nextBtn, BorderLayout.EAST);
        main.add(navPanel, BorderLayout.SOUTH);

        setContentPane(main);
    }

    private void startTimer() {
        timer = new Timer(1000, e -> {
            elapsedSeconds++;
            long mins = elapsedSeconds / 60;
            long secs = elapsedSeconds % 60;
            timerLabel.setText(String.format("Elapsed: %02d:%02d", mins, secs));
        });
        timer.start();
    }

    @Override
    public void dispose() {
        if (timer != null) {
            timer.stop();
        }
        super.dispose();
    }

    private void loadQuestion() {
        Question q = questions.get(currentIndex);
        questionLabel.setText("<html>" + (currentIndex + 1) + ". " + q.getPrompt() + "</html>");
        optionsGroup.clearSelection();

        List<String> opts = q.getOptions();
        for (int i = 0; i < 4; i++) {
            optionButtons[i].setText(opts.get(i));
            optionButtons[i].setSelected(selectedAnswers[currentIndex] == i);
        }

        progressLabel.setText(course.getName() + " — Question " + (currentIndex + 1) + " of " + questions.size());
        int answeredCount = countAnswered();
        progressBar.setValue(answeredCount);
        progressBar.setString(answeredCount + " / " + questions.size() + " answered");

        prevBtn.setEnabled(currentIndex > 0);
        nextBtn.setText(currentIndex == questions.size() - 1 ? "SUBMIT QUIZ" : "NEXT QUESTION");
        refreshPills();
    }

    private void refreshPills() {
        pillsPanel.removeAll();
        for (int i = 0; i < questions.size(); i++) {
            final int target = i;
            Color color = i == currentIndex ? Theme.ACCENT_PRIMARY
                    : (selectedAnswers[i] >= 0 ? Theme.ACCENT_SUCCESS : Theme.ACCENT_MUTED);
            JButton pill = Theme.createButton(String.valueOf(i + 1), color, Color.WHITE, new Dimension(42, 28));
            pill.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
            pill.addActionListener(e -> {
                currentIndex = target;
                loadQuestion();
            });
            pillsPanel.add(pill);
        }
        int answeredCount = countAnswered();
        progressBar.setValue(answeredCount);
        progressBar.setString(answeredCount + " / " + questions.size() + " answered");
        pillsPanel.revalidate();
        pillsPanel.repaint();
    }

    private int countAnswered() {
        int count = 0;
        for (int ans : selectedAnswers) {
            if (ans >= 0) {
                count++;
            }
        }
        return count;
    }

    private void submitQuiz() {
        int unanswered = questions.size() - countAnswered();
        if (unanswered > 0 && !Theme.confirm(this, "Unanswered Questions",
                "You still have " + unanswered + " unanswered question(s). Submit anyway?")) {
            return;
        }
        if (timer != null) {
            timer.stop();
        }

        int score = 0;
        for (int i = 0; i < questions.size(); i++) {
            if (selectedAnswers[i] == questions.get(i).getCorrectIndex()) {
                score++;
            }
        }

        QuizAttempt attempt = service.recordQuizAttempt(
                user.getUsername(), course.getName(), score, questions.size(), elapsedSeconds);
        if (onCompleted != null) {
            onCompleted.run();
        }
        showReviewScreen(attempt);
    }

    private void showReviewScreen(QuizAttempt attempt) {
        JPanel root = new JPanel(new BorderLayout(16, 16));
        root.setBackground(Theme.BG_DARK);
        root.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JPanel summary = Theme.createCardPanel(attempt.isPassed() ? Theme.ACCENT_SUCCESS : Theme.ACCENT_DANGER);
        summary.setLayout(new GridLayout(1, 4, 12, 0));

        summary.add(buildStatBlock("SCORE", attempt.getScore() + " / " + attempt.getTotalQuestions(), Theme.TEXT_PRIMARY));
        summary.add(buildStatBlock("PERCENTAGE", String.format("%.1f%%", attempt.getPercentage()),
                attempt.isPassed() ? Theme.ACCENT_SUCCESS : Theme.ACCENT_DANGER));
        summary.add(buildStatBlock("RESULT", attempt.isPassed() ? "PASSED" : "NEEDS REVIEW",
                attempt.isPassed() ? Theme.ACCENT_SUCCESS : Theme.ACCENT_DANGER));
        summary.add(buildStatBlock("TIME", String.format("%02d:%02d", attempt.getDurationSeconds() / 60,
                attempt.getDurationSeconds() % 60), Theme.ACCENT_PRIMARY));

        JPanel reviewList = new JPanel();
        reviewList.setLayout(new BoxLayout(reviewList, BoxLayout.Y_AXIS));
        reviewList.setBackground(Theme.BG_DARK);

        for (int i = 0; i < questions.size(); i++) {
            Question q = questions.get(i);
            int chosen = selectedAnswers[i];
            boolean correct = chosen == q.getCorrectIndex();

            JPanel item = Theme.createCardPanel(correct ? Theme.ACCENT_SUCCESS : Theme.ACCENT_DANGER);
            item.setLayout(new GridLayout(0, 1, 4, 4));
            item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));

            item.add(Theme.createLabel("<html><b>Q" + (i + 1) + ". " + q.getPrompt() + "</b></html>",
                    Theme.FONT_BODY_BOLD, Theme.TEXT_PRIMARY));
            String chosenText = chosen >= 0 ? q.getOptions().get(chosen) : "No answer selected";
            item.add(Theme.createLabel("Your Answer: " + chosenText, Theme.FONT_SMALL,
                    correct ? Theme.ACCENT_SUCCESS : Theme.ACCENT_DANGER));
            if (!correct) {
                item.add(Theme.createLabel("Correct Answer: " + q.getOptions().get(q.getCorrectIndex()),
                        Theme.FONT_SMALL, Theme.ACCENT_SUCCESS));
            }
            if (!q.getExplanation().isEmpty()) {
                item.add(Theme.createLabel("<html><i>Explanation: " + q.getExplanation() + "</i></html>",
                        Theme.FONT_SMALL, Theme.TEXT_SECONDARY));
            }
            reviewList.add(item);
            reviewList.add(Box.createVerticalStrut(10));
        }

        JScrollPane scroll = new JScrollPane(reviewList);
        Theme.styleScrollPane(scroll);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.setBackground(Theme.BG_DARK);
        JButton closeBtn = Theme.createButton("BACK TO DASHBOARD", Theme.ACCENT_BLUE, Color.WHITE, new Dimension(200, 40));
        closeBtn.addActionListener(e -> dispose());
        bottom.add(closeBtn);

        root.add(summary, BorderLayout.NORTH);
        root.add(scroll, BorderLayout.CENTER);
        root.add(bottom, BorderLayout.SOUTH);

        setContentPane(root);
        revalidate();
        repaint();
    }

    private JPanel buildStatBlock(String title, String value, Color valueColor) {
        JPanel block = new JPanel(new GridLayout(2, 1, 2, 2));
        block.setBackground(Theme.BG_CARD);
        JLabel t = Theme.createLabel(title, Theme.FONT_BADGE, Theme.TEXT_SECONDARY);
        t.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel v = Theme.createLabel(value, Theme.FONT_TITLE, valueColor);
        v.setHorizontalAlignment(SwingConstants.CENTER);
        block.add(t);
        block.add(v);
        return block;
    }
}
