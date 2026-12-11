package com.skillswap.ui;

import com.skillswap.model.SkillSwapRequest;
import com.skillswap.model.SwapStatus;
import com.skillswap.model.User;
import com.skillswap.security.ValidationUtils;
import com.skillswap.service.PeerMatch;
import com.skillswap.service.ServiceResult;
import com.skillswap.service.SkillSwapService;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/**
 * Interactive Peer Skill Swap Hub for discovering compatible partners and managing swap proposals.
 */
public class SkillSwapPanel extends JPanel {
    private final SkillSwapService service;
    private final User currentUser;
    private JTextField searchField;
    private JPanel matchesContainer;
    private JPanel swapsContainer;

    public SkillSwapPanel(SkillSwapService service, User currentUser) {
        this.service = service;
        this.currentUser = currentUser;
        setLayout(new BorderLayout(12, 12));
        setBackground(Theme.BG_DARK);
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        initUI();
        refreshData();
    }

    private void initUI() {
        JPanel topBar = new JPanel(new BorderLayout(10, 8));
        topBar.setBackground(Theme.BG_DARK);

        JLabel header = Theme.createLabel("Peer Skill Swap Hub", Theme.FONT_TITLE, Theme.ACCENT_PRIMARY);
        JLabel sub = Theme.createLabel(
                "Match with community members whose offered skills align with what you want to learn.",
                Theme.FONT_SMALL,
                Theme.TEXT_SECONDARY
        );
        JPanel titles = new JPanel(new GridLayout(2, 1, 2, 2));
        titles.setBackground(Theme.BG_DARK);
        titles.add(header);
        titles.add(sub);

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchBar.setBackground(Theme.BG_DARK);
        searchField = Theme.createTextField(18);
        searchField.setToolTipText("Filter by skill or peer name");
        JButton searchBtn = Theme.createButton("FIND PEERS", Theme.ACCENT_BLUE, Color.WHITE, new Dimension(130, 36));
        searchBtn.addActionListener(e -> refreshMatches());
        searchField.addActionListener(e -> refreshMatches());
        searchBar.add(Theme.createLabel("Filter:", Theme.FONT_BODY_BOLD, Theme.TEXT_SECONDARY));
        searchBar.add(searchField);
        searchBar.add(searchBtn);

        topBar.add(titles, BorderLayout.WEST);
        topBar.add(searchBar, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        matchesContainer = new JPanel();
        matchesContainer.setLayout(new BoxLayout(matchesContainer, BoxLayout.Y_AXIS));
        matchesContainer.setBackground(Theme.BG_DARK);
        JScrollPane leftScroll = new JScrollPane(matchesContainer);
        Theme.styleScrollPane(leftScroll);

        JPanel leftWrapper = new JPanel(new BorderLayout(8, 8));
        leftWrapper.setBackground(Theme.BG_DARK);
        leftWrapper.add(Theme.createLabel("Recommended Swap Partners", Theme.FONT_SUBTITLE, Theme.TEXT_PRIMARY), BorderLayout.NORTH);
        leftWrapper.add(leftScroll, BorderLayout.CENTER);

        swapsContainer = new JPanel();
        swapsContainer.setLayout(new BoxLayout(swapsContainer, BoxLayout.Y_AXIS));
        swapsContainer.setBackground(Theme.BG_DARK);
        JScrollPane rightScroll = new JScrollPane(swapsContainer);
        Theme.styleScrollPane(rightScroll);

        JPanel rightWrapper = new JPanel(new BorderLayout(8, 8));
        rightWrapper.setBackground(Theme.BG_DARK);
        rightWrapper.add(Theme.createLabel("My Skill Swap Sessions", Theme.FONT_SUBTITLE, Theme.TEXT_PRIMARY), BorderLayout.NORTH);
        rightWrapper.add(rightScroll, BorderLayout.CENTER);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftWrapper, rightWrapper);
        splitPane.setResizeWeight(0.55);
        splitPane.setDividerSize(8);
        splitPane.setBackground(Theme.BG_DARK);
        splitPane.setBorder(null);
        add(splitPane, BorderLayout.CENTER);
    }

    public void refreshData() {
        refreshMatches();
        refreshSwaps();
    }

    private void refreshMatches() {
        matchesContainer.removeAll();
        List<PeerMatch> matches = service.findPeerMatches(currentUser.getUsername(), searchField.getText());
        if (matches.isEmpty()) {
            matchesContainer.add(Theme.createLabel("No matching peers found. Try clearing the filter or adding skills in your profile.",
                    Theme.FONT_BODY, Theme.TEXT_SECONDARY));
        } else {
            for (PeerMatch match : matches) {
                matchesContainer.add(buildPeerCard(match));
                matchesContainer.add(Box.createVerticalStrut(10));
            }
        }
        matchesContainer.revalidate();
        matchesContainer.repaint();
    }

    private void refreshSwaps() {
        swapsContainer.removeAll();
        List<SkillSwapRequest> swaps = service.getSwapsForUser(currentUser.getUsername());
        if (swaps.isEmpty()) {
            swapsContainer.add(Theme.createLabel("No swap proposals yet. Propose a session to a peer on the left!",
                    Theme.FONT_BODY, Theme.TEXT_SECONDARY));
        } else {
            for (SkillSwapRequest swap : swaps) {
                swapsContainer.add(buildSwapCard(swap));
                swapsContainer.add(Box.createVerticalStrut(10));
            }
        }
        swapsContainer.revalidate();
        swapsContainer.repaint();
    }

    private JPanel buildPeerCard(PeerMatch match) {
        User partner = match.getPartner();
        Color borderColor = match.isMutualMatch() ? Theme.ACCENT_SUCCESS : Theme.BORDER_SUBTLE;
        JPanel card = Theme.createCardPanel(borderColor);
        card.setLayout(new BorderLayout(8, 8));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 195));

        JPanel top = new JPanel(new BorderLayout(8, 0));
        top.setBackground(Theme.BG_CARD);
        JLabel name = Theme.createLabel(
                partner.getFullName() + " (@" + partner.getUsername() + ") • " + partner.getRole().getDisplayName(),
                Theme.FONT_BODY_BOLD, Theme.TEXT_PRIMARY);
        String scoreText = match.isMutualMatch()
                ? "MUTUAL MATCH " + match.getMatchScore() + "%"
                : "MATCH " + match.getMatchScore() + "%";
        Color badgeColor = match.isMutualMatch() ? Theme.ACCENT_SUCCESS
                : (match.getMatchScore() > 0 ? Theme.ACCENT_BLUE : Theme.ACCENT_MUTED);
        JLabel scoreBadge = Theme.createBadge(scoreText, badgeColor);
        top.add(name, BorderLayout.WEST);
        top.add(scoreBadge, BorderLayout.EAST);

        JPanel middle = new JPanel(new GridLayout(0, 1, 3, 3));
        middle.setBackground(Theme.BG_CARD);
        String offeredText = partner.getSkillsOffered().isEmpty() ? "None listed" : String.join(", ", partner.getSkillsOffered());
        String wantedText = partner.getSkillsWanted().isEmpty() ? "None listed" : String.join(", ", partner.getSkillsWanted());
        String ratingText = match.getCompletedSwaps() > 0
                ? String.format("Rating: %.1f/5 (%d completed swaps)", match.getAverageRating(), match.getCompletedSwaps())
                : "New swap partner";

        middle.add(Theme.createLabel("<html><b>Offers:</b> " + offeredText + "</html>", Theme.FONT_SMALL, Theme.ACCENT_PRIMARY));
        middle.add(Theme.createLabel("<html><b>Wants:</b> " + wantedText + "</html>", Theme.FONT_SMALL, Theme.TEXT_SECONDARY));
        if (!partner.getBio().isEmpty()) {
            middle.add(Theme.createLabel("<html><i>" + partner.getBio() + "</i></html>", Theme.FONT_SMALL, Theme.TEXT_SECONDARY));
        }
        middle.add(Theme.createLabel(ratingText, Theme.FONT_SMALL, Theme.ACCENT_WARNING));

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        bottom.setBackground(Theme.BG_CARD);
        JButton proposeBtn = Theme.createButton("PROPOSE SWAP", Theme.ACCENT_BLUE, Color.WHITE, new Dimension(150, 34));
        proposeBtn.addActionListener(e -> openProposeDialog(match));
        bottom.add(proposeBtn);

        card.add(top, BorderLayout.NORTH);
        card.add(middle, BorderLayout.CENTER);
        card.add(bottom, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildSwapCard(SkillSwapRequest swap) {
        boolean isIncoming = swap.getRecipientUsername().equals(currentUser.getUsername());
        Color statusColor = switch (swap.getStatus()) {
            case PENDING -> Theme.ACCENT_WARNING;
            case ACCEPTED -> Theme.ACCENT_BLUE;
            case COMPLETED -> Theme.ACCENT_SUCCESS;
            case DECLINED, CANCELLED -> Theme.ACCENT_DANGER;
        };

        JPanel card = Theme.createCardPanel(statusColor);
        card.setLayout(new BorderLayout(8, 8));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 195));

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Theme.BG_CARD);
        String direction = isIncoming
                ? "Incoming from @" + swap.getRequesterUsername()
                : "Sent to @" + swap.getRecipientUsername();
        top.add(Theme.createLabel(direction, Theme.FONT_BODY_BOLD, Theme.TEXT_PRIMARY), BorderLayout.WEST);
        top.add(Theme.createBadge(swap.getStatus().getLabel().toUpperCase(), statusColor), BorderLayout.EAST);

        JPanel center = new JPanel(new GridLayout(0, 1, 2, 2));
        center.setBackground(Theme.BG_CARD);
        center.add(Theme.createLabel(
                "<html><b>Exchange:</b> " + swap.getOfferedSkill() + " &harr; " + swap.getRequestedSkill() + "</html>",
                Theme.FONT_SMALL, Theme.ACCENT_PRIMARY));
        center.add(Theme.createLabel("Schedule: " + swap.getProposedSchedule(), Theme.FONT_SMALL, Theme.TEXT_SECONDARY));
        if (!swap.getMessage().isEmpty()) {
            center.add(Theme.createLabel("<html>Note: " + swap.getMessage() + "</html>", Theme.FONT_SMALL, Theme.TEXT_SECONDARY));
        }
        if (swap.getStatus() == SwapStatus.COMPLETED && swap.getRating() > 0) {
            center.add(Theme.createLabel(
                    "Rating: " + swap.getRating() + "/5" + (swap.getFeedback().isEmpty() ? "" : " — " + swap.getFeedback()),
                    Theme.FONT_SMALL, Theme.ACCENT_SUCCESS));
        }

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setBackground(Theme.BG_CARD);

        if (swap.getStatus() == SwapStatus.PENDING && isIncoming) {
            JButton acceptBtn = Theme.createButton("ACCEPT", Theme.ACCENT_SUCCESS, Color.WHITE, new Dimension(100, 32));
            JButton declineBtn = Theme.createButton("DECLINE", Theme.ACCENT_DANGER, Color.WHITE, new Dimension(100, 32));
            acceptBtn.addActionListener(e -> handleResult(service.respondToSwap(currentUser.getUsername(), swap.getId(), true)));
            declineBtn.addActionListener(e -> handleResult(service.respondToSwap(currentUser.getUsername(), swap.getId(), false)));
            actions.add(declineBtn);
            actions.add(acceptBtn);
        } else if (swap.getStatus() == SwapStatus.PENDING && !isIncoming) {
            JButton cancelBtn = Theme.createButton("CANCEL", Theme.ACCENT_MUTED, Color.WHITE, new Dimension(100, 32));
            cancelBtn.addActionListener(e -> handleResult(service.cancelSwap(currentUser.getUsername(), swap.getId())));
            actions.add(cancelBtn);
        } else if (swap.getStatus() == SwapStatus.ACCEPTED) {
            JButton completeBtn = Theme.createButton("COMPLETE & RATE", Theme.ACCENT_SUCCESS, Color.WHITE, new Dimension(160, 32));
            completeBtn.addActionListener(e -> openRatingDialog(swap));
            actions.add(completeBtn);
        }

        card.add(top, BorderLayout.NORTH);
        card.add(center, BorderLayout.CENTER);
        card.add(actions, BorderLayout.SOUTH);
        return card;
    }

    private void openProposeDialog(PeerMatch match) {
        Component owner = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog((java.awt.Frame) owner, "Propose Skill Swap with " + match.getPartner().getFullName(), true);
        dialog.setSize(470, 370);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Theme.BG_SURFACE);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = Theme.defaultInsets();
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField offerField = Theme.createTextField(20);
        if (!match.getYouOfferTheyWant().isEmpty()) {
            offerField.setText(match.getYouOfferTheyWant().get(0));
        } else if (!currentUser.getSkillsOffered().isEmpty()) {
            offerField.setText(currentUser.getSkillsOffered().get(0));
        }

        JTextField requestField = Theme.createTextField(20);
        if (!match.getTheyOfferYouWant().isEmpty()) {
            requestField.setText(match.getTheyOfferYouWant().get(0));
        } else if (!match.getPartner().getSkillsOffered().isEmpty()) {
            requestField.setText(match.getPartner().getSkillsOffered().get(0));
        }

        JTextField scheduleField = Theme.createTextField(20);
        scheduleField.setText("Weekend 11:00 AM (1 hr)");
        JTextArea msgArea = Theme.createTextArea(3, 20);
        JScrollPane msgScroll = new JScrollPane(msgArea);
        Theme.styleScrollPane(msgScroll);

        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(Theme.createLabel("Skill You Will Teach:", Theme.FONT_BODY_BOLD, Theme.TEXT_PRIMARY), gbc);
        gbc.gridx = 1;
        panel.add(offerField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(Theme.createLabel("Skill You Want to Learn:", Theme.FONT_BODY_BOLD, Theme.TEXT_PRIMARY), gbc);
        gbc.gridx = 1;
        panel.add(requestField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(Theme.createLabel("Proposed Time Slot:", Theme.FONT_BODY_BOLD, Theme.TEXT_PRIMARY), gbc);
        gbc.gridx = 1;
        panel.add(scheduleField, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(Theme.createLabel("Message (optional):", Theme.FONT_BODY_BOLD, Theme.TEXT_PRIMARY), gbc);
        gbc.gridx = 1;
        panel.add(msgScroll, gbc);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setBackground(Theme.BG_SURFACE);
        JButton cancelBtn = Theme.createButton("CANCEL", Theme.ACCENT_MUTED, Color.WHITE, new Dimension(110, 36));
        JButton sendBtn = Theme.createButton("SEND PROPOSAL", Theme.ACCENT_SUCCESS, Color.WHITE, new Dimension(150, 36));
        cancelBtn.addActionListener(e -> dialog.dispose());
        sendBtn.addActionListener(e -> {
            ServiceResult<SkillSwapRequest> res = service.proposeSwap(
                    currentUser.getUsername(),
                    match.getPartner().getUsername(),
                    offerField.getText(),
                    requestField.getText(),
                    scheduleField.getText(),
                    msgArea.getText()
            );
            if (res.isSuccess()) {
                Theme.showInfo(dialog, "Proposal Sent", res.getMessage());
                dialog.dispose();
                refreshSwaps();
            } else {
                Theme.showError(dialog, "Cannot Send Proposal", res.getMessage());
            }
        });
        buttons.add(cancelBtn);
        buttons.add(sendBtn);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        panel.add(buttons, gbc);

        dialog.setContentPane(panel);
        dialog.setVisible(true);
    }

    private void openRatingDialog(SkillSwapRequest swap) {
        Component owner = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog((java.awt.Frame) owner, "Complete & Rate Skill Swap", true);
        dialog.setSize(420, 290);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Theme.BG_SURFACE);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = Theme.defaultInsets();
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JComboBox<Integer> ratingCombo = Theme.createComboBox(new Integer[]{5, 4, 3, 2, 1});
        JTextArea feedbackArea = Theme.createTextArea(3, 20);
        JScrollPane scroll = new JScrollPane(feedbackArea);
        Theme.styleScrollPane(scroll);

        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(Theme.createLabel("Session Rating (1-5):", Theme.FONT_BODY_BOLD, Theme.TEXT_PRIMARY), gbc);
        gbc.gridx = 1;
        panel.add(ratingCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(Theme.createLabel("Feedback:", Theme.FONT_BODY_BOLD, Theme.TEXT_PRIMARY), gbc);
        gbc.gridx = 1;
        panel.add(scroll, gbc);

        JButton submitBtn = Theme.createButton("MARK COMPLETED", Theme.ACCENT_SUCCESS, Color.WHITE, new Dimension(170, 38));
        submitBtn.addActionListener(e -> {
            int rating = (Integer) ratingCombo.getSelectedItem();
            ServiceResult<Void> res = service.completeAndRateSwap(
                    currentUser.getUsername(), swap.getId(), rating, feedbackArea.getText());
            if (res.isSuccess()) {
                Theme.showInfo(dialog, "Completed", res.getMessage());
                dialog.dispose();
                refreshData();
            } else {
                Theme.showError(dialog, "Error", res.getMessage());
            }
        });
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        panel.add(submitBtn, gbc);

        dialog.setContentPane(panel);
        dialog.setVisible(true);
    }

    private void handleResult(ServiceResult<?> result) {
        if (result.isSuccess()) {
            Theme.showInfo(this, "Updated", result.getMessage());
            refreshData();
        } else {
            Theme.showError(this, "Action Failed", result.getMessage());
        }
    }
}
