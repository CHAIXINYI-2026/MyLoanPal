package myloanpal;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.HierarchyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.ButtonUI;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicScrollBarUI;

/**
 * Polished Mochi AI Financial Coach page with compact, snug left/right chat bubbles.
 */
public class AdvicePanel extends JPanel {

    private static final String LOANS_FILE = "data/loans.txt";
    private static final int MAX_LOANS = 50;
    private static final int MAX_BUBBLE_WIDTH = 410;
    private static final String WELCOME_MSG =
            "Hi! I'm Mochi, your personal AI companion & money coach.\n"
            + "Click \"Full Strategy Plan\" for a financial breakdown, pick a quick topic below, "
            + "or ask me anything about budgeting, loans, or campus life!";

    private RepaymentCoach coach;
    private String userId;
    private TransactionManager transactionManager;

    private String selectedStrategy = RepaymentCoach.STRATEGY_BALANCED;

    // Plain arrays storing loaded loans for the current student (no Collections)
    private String[] loanLabels = new String[MAX_LOANS];
    private double[] loanBalances = new double[MAX_LOANS];
    private double[] loanRates = new double[MAX_LOANS];
    private double[] loanMinPayments = new double[MAX_LOANS];
    private int loanCount = 0;

    // Unified Mint Theme Palette
    private final Color PAGE_BG = new Color(238, 246, 238);
    private final Color CARD_WHITE = Color.WHITE;
    private final Color MINT_DARK = new Color(91, 132, 103);
    private final Color MINT_ACCENT = new Color(68, 112, 82);
    private final Color MINT_PALE = new Color(232, 242, 233);
    private final Color MINT_HOVER = new Color(219, 235, 222);
    private final Color GOLD_PALE = new Color(250, 244, 225);
    private final Color SOFT_BG = new Color(246, 249, 246);
    private final Color TEXT_DARK = new Color(65, 83, 72);
    private final Color TEXT_MUTED = new Color(130, 147, 136);
    private final Color BORDER = new Color(211, 226, 214);

    private JComboBox<String> loanCombo;
    private JTextField monthField;
    private JButton syncAllButton;

    private JTextField incomeField;
    private JTextField expenseField;
    private JTextField surplusField;
    private JTextField balanceField;
    private JTextField rateField;
    private JTextField minPayField;

    // Live Metric Strip Labels
    private JLabel metricInterestVal = new JLabel("RM 15.38", SwingConstants.CENTER);
    private JLabel metricPaymentVal = new JLabel("RM 280.00", SwingConstants.CENTER);
    private JLabel metricMonthsVal = new JLabel("68 Months", SwingConstants.CENTER);

    private JLabel sourceBadgeLabel = new JLabel("Ready");
    private JPanel chatStreamPanel;
    private JScrollPane chatScroll;
    private JPanel thinkingBubbleRow;
    private JTextField questionField;

    private JButton planButton;
    private JButton askButton;
    private JButton clearChatButton;

    private JButton balancedBtn;
    private JButton aggressiveBtn;
    private JButton gentleBtn;

    private JScrollPane pageScroll;

    public AdvicePanel(RepaymentCoach coach, String userId) {
        this.coach = coach;
        this.userId = userId;

        initComponents();

        setLayout(new BorderLayout());
        setBackground(PAGE_BG);
        setBorder(new EmptyBorder(4, 4, 4, 4));

        JPanel page = new ScrollablePagePanel();
        page.setLayout(new BoxLayout(page, BoxLayout.Y_AXIS));
        page.setBorder(new EmptyBorder(16, 20, 18, 20));

        // Card 1: Compact Header + One-Line Data Sync
        page.add(createTopHeaderAndSyncCard());
        page.add(Box.createVerticalStrut(12));

        // Card 2: Unified Figures, Strategy Mode & Live Metrics Strip
        page.add(createUnifiedSnapshotCard());
        page.add(Box.createVerticalStrut(12));

        // Card 3: Unified Mochi AI Coach Studio (Sleek Chat Bubbles + Composer)
        page.add(createMochiStudioCard());

        pageScroll = new JScrollPane(page) {
            @Override
            public void setBorder(Border border) {
                super.setBorder(BorderFactory.createEmptyBorder());
            }
        };
        pageScroll.setBorder(BorderFactory.createEmptyBorder());
        pageScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        pageScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        pageScroll.getVerticalScrollBar().setUnitIncrement(18);
        pageScroll.getViewport().setOpaque(false);
        pageScroll.setOpaque(false);
        pageScroll.getVerticalScrollBar().setPreferredSize(new Dimension(8, 0));
        pageScroll.getVerticalScrollBar().setUI(new BasicScrollBarUI() {
            @Override
            protected JButton createDecreaseButton(int orientation) {
                return createZeroButton();
            }

            @Override
            protected JButton createIncreaseButton(int orientation) {
                return createZeroButton();
            }

            private JButton createZeroButton() {
                JButton b = new JButton();
                b.setPreferredSize(new Dimension(0, 0));
                b.setVisible(false);
                return b;
            }
        });

        add(pageScroll, BorderLayout.CENTER);

        // Bind actions
        syncAllButton.addActionListener(e -> syncAllFromRecords(true));
        loanCombo.addActionListener(e -> applySelectedLoan());
        planButton.addActionListener(e -> generatePlan());
        askButton.addActionListener(e -> sendCustomChat());
        questionField.addActionListener(e -> sendCustomChat());
        clearChatButton.addActionListener(e -> {
            coach.clearMemory();
            sourceBadgeLabel.setText("Context Reset");
            resetChatStream("Conversation memory cleared! Ask Mochi any financial or campus life question.");
        });

        balancedBtn.addActionListener(e -> selectStrategy(RepaymentCoach.STRATEGY_BALANCED));
        aggressiveBtn.addActionListener(e -> selectStrategy(RepaymentCoach.STRATEGY_AGGRESSIVE));
        gentleBtn.addActionListener(e -> selectStrategy(RepaymentCoach.STRATEGY_GENTLE));

        addHierarchyListener(e -> {
            if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && isShowing()) {
                loadUserLoans(false);
                fillFromTransactions(false);
                SwingUtilities.invokeLater(() -> pageScroll.getVerticalScrollBar().setValue(0));
            }
        });

        loadUserLoans(false);
        updateMetricsPreview();
        SwingUtilities.invokeLater(() -> pageScroll.getVerticalScrollBar().setValue(0));
    }

    @Override
    public void setBorder(Border border) {
        if (border instanceof EmptyBorder) {
            super.setBorder(border);
        }
    }

    private void initComponents() {
        loanCombo = createCleanComboBox(new String[]{"Manual / No saved loan"}, 380, 34);
        monthField = createCleanTextField(new SimpleDateFormat("yyyy-MM").format(new Date()), CARD_WHITE, 92, 34);
        monthField.setHorizontalAlignment(JTextField.CENTER);
        syncAllButton = createActionButton("Sync Data", false, 110, 34);

        incomeField = createCleanTextField("1200.00", SOFT_BG, 160, 35);
        expenseField = createCleanTextField("800.00", SOFT_BG, 160, 35);
        surplusField = createCleanTextField("400.00", SOFT_BG, 160, 35);
        balanceField = createCleanTextField("18450.00", SOFT_BG, 160, 35);
        rateField = createCleanTextField("1.0", SOFT_BG, 160, 35);
        minPayField = createCleanTextField("180.00", SOFT_BG, 160, 35);

        questionField = createCleanTextField("", CARD_WHITE, 300, 38);
        questionField.setToolTipText("Message Mochi...");

        planButton = createActionButton("Full Strategy Plan", true, 155, 32);
        askButton = createActionButton("Send", true, 92, 38);
        clearChatButton = createActionButton("Reset Context", false, 115, 32);

        balancedBtn = createStrategyPill("Balanced (70%)", RepaymentCoach.STRATEGY_BALANCED, 138);
        aggressiveBtn = createStrategyPill("Aggressive (90%)", RepaymentCoach.STRATEGY_AGGRESSIVE, 146);
        gentleBtn = createStrategyPill("Gentle (45%)", RepaymentCoach.STRATEGY_GENTLE, 128);
    }

    // --------------------------------------------------
    // CARD 1: HEADER + COMPACT ONE-LINE SYNC BAR
    // --------------------------------------------------

    private JPanel createTopHeaderAndSyncCard() {
        RoundedPanel card = new RoundedPanel(CARD_WHITE, BORDER, 18);
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(16, 20, 16, 20));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 136));

        JPanel titleRow = createPlainPanel();
        titleRow.setLayout(new BorderLayout());

        JLabel title = new JLabel("Mochi AI Financial Coach");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setForeground(TEXT_DARK);

        JLabel subtitle = new JLabel("All-in-one cash flow, loan payoff, budgeting & personal student advisor");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subtitle.setForeground(TEXT_MUTED);

        JPanel titleStack = createPlainPanel();
        titleStack.setLayout(new BoxLayout(titleStack, BoxLayout.Y_AXIS));
        titleStack.add(title);
        titleStack.add(Box.createVerticalStrut(3));
        titleStack.add(subtitle);

        titleRow.add(titleStack, BorderLayout.WEST);

        // Compact Sync Strip (Month + Wide Loan Selector + Single Sync Button)
        RoundedPanel syncBar = new RoundedPanel(MINT_PALE, BORDER, 12);
        syncBar.setLayout(new BorderLayout(12, 0));
        syncBar.setBorder(new EmptyBorder(7, 14, 7, 14));

        JPanel leftControls = createPlainPanel();
        leftControls.setLayout(new BorderLayout(12, 0));

        JPanel monthGroup = createPlainPanel();
        monthGroup.setLayout(new FlowLayout(FlowLayout.LEFT, 6, 0));
        JLabel monthLbl = new JLabel("Month:");
        monthLbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        monthLbl.setForeground(TEXT_DARK);
        monthGroup.add(monthLbl);
        monthGroup.add(monthField);

        JPanel loanGroup = createPlainPanel();
        loanGroup.setLayout(new BorderLayout(8, 0));
        JLabel loanLbl = new JLabel("Loan:");
        loanLbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        loanLbl.setForeground(TEXT_DARK);
        loanGroup.add(loanLbl, BorderLayout.WEST);
        loanGroup.add(loanCombo, BorderLayout.CENTER);

        leftControls.add(monthGroup, BorderLayout.WEST);
        leftControls.add(loanGroup, BorderLayout.CENTER);

        syncBar.add(leftControls, BorderLayout.CENTER);
        syncBar.add(syncAllButton, BorderLayout.EAST);

        card.add(titleRow, BorderLayout.NORTH);
        card.add(syncBar, BorderLayout.CENTER);

        return card;
    }

    // --------------------------------------------------
    // CARD 2: UNIFIED FIGURES + STRATEGY + METRICS STRIP
    // --------------------------------------------------

    private JPanel createUnifiedSnapshotCard() {
        RoundedPanel card = new RoundedPanel(CARD_WHITE, BORDER, 18);
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(16, 20, 16, 20));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 290));

        // Top: Strategy Selector Bar
        JPanel topBar = createPlainPanel();
        topBar.setLayout(new BorderLayout());

        JLabel heading = new JLabel("FINANCIAL SNAPSHOT & STRATEGY");
        heading.setFont(new Font("SansSerif", Font.BOLD, 12));
        heading.setForeground(TEXT_DARK);

        JPanel pills = createPlainPanel();
        pills.setLayout(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        pills.add(balancedBtn);
        pills.add(aggressiveBtn);
        pills.add(gentleBtn);

        topBar.add(heading, BorderLayout.WEST);
        topBar.add(pills, BorderLayout.EAST);

        // Middle: Compact 2-Row x 3-Column Input Grid
        JPanel grid = createPlainPanel();
        grid.setLayout(new GridLayout(2, 3, 16, 10));

        grid.add(createFieldGroup("Monthly Income (RM)", incomeField));
        grid.add(createFieldGroup("Monthly Spending (RM)", expenseField));
        grid.add(createFieldGroup("Monthly Surplus (RM)", surplusField));

        grid.add(createFieldGroup("Loan Balance (RM)", balanceField));
        grid.add(createFieldGroup("Interest Rate (% / yr)", rateField));
        grid.add(createFieldGroup("Minimum Payment (RM)", minPayField));

        // Bottom: Integrated 3-Metric Preview Strip
        JPanel metricsStrip = createPlainPanel();
        metricsStrip.setLayout(new GridLayout(1, 3, 14, 0));
        metricsStrip.add(createMiniMetric("MONTHLY INTEREST", metricInterestVal, SOFT_BG));
        metricsStrip.add(createMiniMetric("SUGGESTED PAYMENT", metricPaymentVal, MINT_PALE));
        metricsStrip.add(createMiniMetric("EST. PAYOFF TIME", metricMonthsVal, GOLD_PALE));

        card.add(topBar, BorderLayout.NORTH);
        card.add(grid, BorderLayout.CENTER);
        card.add(metricsStrip, BorderLayout.SOUTH);

        return card;
    }

    private JPanel createFieldGroup(String labelText, JTextField field) {
        JPanel group = createPlainPanel();
        group.setLayout(new BorderLayout(0, 4));

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("SansSerif", Font.BOLD, 11));
        label.setForeground(TEXT_MUTED);

        group.add(label, BorderLayout.NORTH);
        group.add(field, BorderLayout.CENTER);

        return group;
    }

    private JPanel createMiniMetric(String titleText, JLabel valueLabel, Color bg) {
        RoundedPanel box = new RoundedPanel(bg, BORDER, 12);
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setBorder(new EmptyBorder(8, 10, 8, 10));

        JLabel title = new JLabel(titleText, SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 10));
        title.setForeground(TEXT_MUTED);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        valueLabel.setForeground(TEXT_DARK);
        valueLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        box.add(title);
        box.add(Box.createVerticalStrut(3));
        box.add(valueLabel);

        return box;
    }

    // --------------------------------------------------
    // CARD 3: UNIFIED MOCHI AI COACH STUDIO (SNUG CHAT BUBBLES)
    // --------------------------------------------------

    private JPanel createMochiStudioCard() {
        RoundedPanel card = new RoundedPanel(CARD_WHITE, BORDER, 18);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(new EmptyBorder(16, 20, 18, 20));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Header row
        JPanel topRow = createPlainPanel();
        topRow.setLayout(new BorderLayout());

        JPanel leftTitle = createPlainPanel();
        leftTitle.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 0));

        JLabel heading = new JLabel("MOCHI AI ADVISOR");
        heading.setFont(new Font("SansSerif", Font.BOLD, 13));
        heading.setForeground(TEXT_DARK);

        sourceBadgeLabel.setFont(new Font("SansSerif", Font.BOLD, 11));
        sourceBadgeLabel.setForeground(MINT_DARK);

        leftTitle.add(heading);
        leftTitle.add(sourceBadgeLabel);

        JPanel rightBtns = createPlainPanel();
        rightBtns.setLayout(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightBtns.add(clearChatButton);
        rightBtns.add(planButton);

        topRow.add(leftTitle, BorderLayout.WEST);
        topRow.add(rightBtns, BorderLayout.EAST);

        // Chat Bubble Stream Container
        chatStreamPanel = new ScrollablePagePanel();
        chatStreamPanel.setLayout(new BoxLayout(chatStreamPanel, BoxLayout.Y_AXIS));
        chatStreamPanel.setBackground(SOFT_BG);
        chatStreamPanel.setBorder(new EmptyBorder(12, 14, 12, 14));

        final Border scrollBorder = BorderFactory.createLineBorder(BORDER, 1);
        chatScroll = new JScrollPane(chatStreamPanel) {
            @Override
            public void setBorder(Border border) {
                super.setBorder(scrollBorder);
            }
        };
        chatScroll.setBorder(scrollBorder);
        chatScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        chatScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        chatScroll.getViewport().setBackground(SOFT_BG);
        chatScroll.setPreferredSize(new Dimension(640, 290));
        chatScroll.getVerticalScrollBar().setUnitIncrement(16);
        chatScroll.getVerticalScrollBar().setPreferredSize(new Dimension(6, 0));

        resetChatStream(WELCOME_MSG);

        // Bottom Integrated Prompt Bar
        JPanel bottomComposer = createPlainPanel();
        bottomComposer.setLayout(new BoxLayout(bottomComposer, BoxLayout.Y_AXIS));

        // Clean single-row 4-column quick prompt bar (no messy line wrapping)
        JPanel chipsRow = createPlainPanel();
        chipsRow.setLayout(new GridLayout(1, 4, 8, 0));
        chipsRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        chipsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));

        String[] chipLabels = {
            "Spending habits",
            "Save vs pay loan",
            "Exam stress tips",
            "Weekly budget plan"
        };
        String[] chipPrompts = {
            "Review my spending habits",
            "Should I save or pay off my loan first?",
            "I'm stressed about exams, any advice?",
            "Give me a weekly study & budget plan"
        };

        for (int i = 0; i < chipLabels.length; i++) {
            final String fullPrompt = chipPrompts[i];
            JButton chip = createChipButton(chipLabels[i]);
            chip.addActionListener(e -> {
                questionField.setText(fullPrompt);
                sendCustomChat();
            });
            chipsRow.add(chip);
        }

        JPanel inputBar = createPlainPanel();
        inputBar.setLayout(new BorderLayout(8, 0));
        inputBar.setAlignmentX(Component.LEFT_ALIGNMENT);
        inputBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        inputBar.add(questionField, BorderLayout.CENTER);
        inputBar.add(askButton, BorderLayout.EAST);

        bottomComposer.add(chipsRow);
        bottomComposer.add(Box.createVerticalStrut(8));
        bottomComposer.add(inputBar);

        card.add(topRow, BorderLayout.NORTH);
        card.add(chatScroll, BorderLayout.CENTER);
        card.add(bottomComposer, BorderLayout.SOUTH);

        return card;
    }

    private void resetChatStream(String initialMochiText) {
        chatStreamPanel.removeAll();
        thinkingBubbleRow = null;
        addChatBubble("Mochi", initialMochiText, false);
    }

    private void addChatBubble(String sender, String message, boolean isUser) {
        JPanel row = createPlainPanel();
        row.setLayout(new BorderLayout());
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setBorder(new EmptyBorder(4, 2, 8, 2));

        String cleanMsg = message.trim();
        Font msgFont = new Font("SansSerif", Font.PLAIN, 13);
        FontMetrics fm = getFontMetrics(msgFont);

        String[] rawLines = cleanMsg.split("\n");
        int maxLinePx = 24;
        for (int i = 0; i < rawLines.length; i++) {
            int w = fm.stringWidth(rawLines[i]);
            if (w > maxLinePx) {
                maxLinePx = w;
            }
        }

        String escaped = escapeHtml(cleanMsg).replace("\n", "<br>");
        String textColorHex = isUser ? "#FFFFFF" : "#415348";
        String bodyStyle = (maxLinePx > MAX_BUBBLE_WIDTH)
                ? "width: " + MAX_BUBBLE_WIDTH + "px; font-family: SansSerif; font-size: 13px; color: " + textColorHex + "; margin: 0;"
                : "font-family: SansSerif; font-size: 13px; color: " + textColorHex + "; margin: 0;";

        JLabel msgLabel = new JLabel("<html><body style='" + bodyStyle + "'>" + escaped + "</body></html>");
        msgLabel.setBorder(BorderFactory.createEmptyBorder());

        Color bubbleBg = isUser ? MINT_DARK : CARD_WHITE;
        Color bubbleBorder = isUser ? MINT_DARK : BORDER;

        RoundedPanel bubble = new RoundedPanel(bubbleBg, bubbleBorder, 16);
        bubble.setLayout(new BorderLayout());
        bubble.setBorder(new EmptyBorder(9, 14, 9, 14));
        bubble.add(msgLabel, BorderLayout.CENTER);

        JPanel stack = createPlainPanel();
        stack.setLayout(new BorderLayout(0, 3));

        JLabel senderLbl = new JLabel(sender);
        senderLbl.setFont(new Font("SansSerif", Font.BOLD, 10));
        senderLbl.setForeground(TEXT_MUTED);
        senderLbl.setHorizontalAlignment(isUser ? SwingConstants.RIGHT : SwingConstants.LEFT);
        senderLbl.setBorder(new EmptyBorder(0, 4, 0, 4));

        stack.add(senderLbl, BorderLayout.NORTH);
        stack.add(bubble, BorderLayout.CENTER);

        if (isUser) {
            row.add(stack, BorderLayout.EAST);
        } else {
            JPanel leftCluster = createPlainPanel();
            leftCluster.setLayout(new BorderLayout(8, 0));

            JPanel avatarWrap = createPlainPanel();
            avatarWrap.setLayout(new BorderLayout());
            avatarWrap.setBorder(new EmptyBorder(15, 0, 0, 0));
            avatarWrap.add(createMochiAvatar(), BorderLayout.NORTH);

            leftCluster.add(avatarWrap, BorderLayout.WEST);
            leftCluster.add(stack, BorderLayout.CENTER);
            row.add(leftCluster, BorderLayout.WEST);
        }

        // Prevent BoxLayout from stretching row vertically
        Dimension pref = row.getPreferredSize();
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, pref.height));

        chatStreamPanel.add(row);
        chatStreamPanel.revalidate();
        chatStreamPanel.repaint();
        scrollChatToBottom();
    }

    private JComponent createMochiAvatar() {
        JPanel avatar = new JPanel() {
            @Override
            public void setBorder(Border border) {
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(MINT_PALE);
                g2.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
                g2.setColor(MINT_DARK);
                g2.setStroke(new BasicStroke(1.2f));
                g2.drawOval(0, 0, getWidth() - 1, getHeight() - 1);

                g2.setFont(new Font("SansSerif", Font.BOLD, 12));
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth("M")) / 2;
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString("M", x, y);
                g2.dispose();
            }
        };
        avatar.setOpaque(false);
        avatar.setPreferredSize(new Dimension(28, 28));
        return avatar;
    }

    private String escapeHtml(String s) {
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }

    private void showThinkingBubble(boolean show) {
        if (thinkingBubbleRow != null) {
            chatStreamPanel.remove(thinkingBubbleRow);
            thinkingBubbleRow = null;
        }
        if (show) {
            JPanel row = createPlainPanel();
            row.setLayout(new BorderLayout());
            row.setAlignmentX(Component.LEFT_ALIGNMENT);
            row.setBorder(new EmptyBorder(4, 38, 6, 2));

            RoundedPanel bubble = new RoundedPanel(CARD_WHITE, BORDER, 14);
            bubble.setLayout(new BorderLayout());
            bubble.setBorder(new EmptyBorder(7, 13, 7, 13));

            JLabel lbl = new JLabel("Mochi is typing...");
            lbl.setFont(new Font("SansSerif", Font.ITALIC, 12));
            lbl.setForeground(TEXT_MUTED);
            bubble.add(lbl, BorderLayout.CENTER);

            row.add(bubble, BorderLayout.WEST);
            Dimension pref = row.getPreferredSize();
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, pref.height));

            thinkingBubbleRow = row;
            chatStreamPanel.add(thinkingBubbleRow);
        }
        chatStreamPanel.revalidate();
        chatStreamPanel.repaint();
        scrollChatToBottom();
    }

    private void scrollChatToBottom() {
        SwingUtilities.invokeLater(() -> {
            if (chatScroll != null) {
                JScrollBar bar = chatScroll.getVerticalScrollBar();
                bar.setValue(bar.getMaximum());
            }
        });
    }

    // --------------------------------------------------
    // DATA SYNC & LOAN LOADING
    // --------------------------------------------------

    public void setTransactionManager(TransactionManager transactionManager) {
        this.transactionManager = transactionManager;
        fillFromTransactions(false);
    }

    private void syncAllFromRecords(boolean showFeedback) {
        loadUserLoans(false);
        fillFromTransactions(showFeedback);
        updateMetricsPreview();
    }

    private void loadUserLoans(boolean showFeedback) {
        loanCount = 0;
        File file = new File(LOANS_FILE);

        if (file.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = br.readLine()) != null && loanCount < MAX_LOANS) {
                    line = line.trim();
                    if (line.isEmpty()) {
                        continue;
                    }
                    String[] parts = line.split("\\|", -1);
                    if (parts.length >= 7 && parts[1].trim().equals(userId)) {
                        String loanId = parts[0].trim();
                        String type = parts[2].trim();
                        double principal = parseSafeDouble(parts[3], 0.0);
                        double rate = parseSafeDouble(parts[4], 0.0);
                        int months = (int) parseSafeDouble(parts[5], 12.0);
                        double balance = parseSafeDouble(parts[6], principal);

                        loanLabels[loanCount] = String.format(Locale.US,
                                "%s - %s (RM %.2f)", loanId, type, balance);
                        loanBalances[loanCount] = balance;
                        loanRates[loanCount] = rate;
                        loanMinPayments[loanCount] = estimateMinMonthlyPayment(type, principal, rate, months, balance);
                        loanCount++;
                    }
                }
            } catch (IOException ignored) {
            }
        }

        if (loanCount == 0) {
            loanCombo.setModel(new DefaultComboBoxModel<>(new String[]{"Manual / No saved loan"}));
            loanCombo.setEnabled(false);
        } else {
            String[] items = new String[loanCount];
            for (int i = 0; i < loanCount; i++) {
                items[i] = loanLabels[i];
            }
            loanCombo.setModel(new DefaultComboBoxModel<>(items));
            loanCombo.setEnabled(true);
            loanCombo.setSelectedIndex(0);
            applySelectedLoan();
        }
    }

    private void applySelectedLoan() {
        int idx = loanCombo.getSelectedIndex();
        if (idx < 0 || idx >= loanCount) {
            return;
        }
        balanceField.setText(String.format(Locale.US, "%.2f", loanBalances[idx]));
        rateField.setText(String.format(Locale.US, "%.2f", loanRates[idx]));
        minPayField.setText(String.format(Locale.US, "%.2f", loanMinPayments[idx]));
        updateMetricsPreview();
    }

    private void fillFromTransactions(boolean showErrors) {
        if (transactionManager == null) {
            return;
        }
        String month = monthField.getText().trim();
        if (month.length() != 7 || month.charAt(4) != '-') {
            if (showErrors) {
                MintDialog.showMessageDialog(this,
                        "Month must follow yyyy-MM format (e.g. 2026-12).",
                        "Invalid Month", MintDialog.WARNING_MESSAGE);
            }
            return;
        }
        Transaction[] list = transactionManager.getTransactionsByUser(userId);
        double income = 0;
        double expense = 0;
        int found = 0;
        for (int i = 0; i < list.length; i++) {
            Transaction t = list[i];
            if (t.getDate().startsWith(month)) {
                found++;
                if (t instanceof Income) {
                    income += t.getAmount();
                } else if (t instanceof Expense) {
                    expense += t.getAmount();
                }
            }
        }
        if (found == 0) {
            if (showErrors) {
                MintDialog.showMessageDialog(this,
                        "No transactions found for " + month + ". Keeping current numbers.",
                        "Sync Notice", MintDialog.INFORMATION_MESSAGE);
            }
            return;
        }
        incomeField.setText(String.format(Locale.US, "%.2f", income));
        expenseField.setText(String.format(Locale.US, "%.2f", expense));
        surplusField.setText(String.format(Locale.US, "%.2f", income - expense));
        updateMetricsPreview();
    }

    private double estimateMinMonthlyPayment(String type, double principal,
                                             double annualRate, int months, double balance) {
        if (balance <= 0) {
            return 0.0;
        }
        if (type.toUpperCase().contains("CREDIT")) {
            return Math.max(50.0, balance * 0.05);
        }
        int term = months > 0 ? months : 12;
        double base = principal > 0 ? principal : balance;
        double r = annualRate / 100.0 / 12.0;
        if (r <= 0) {
            return base / term;
        }
        double factor = Math.pow(1 + r, term);
        return Math.min(balance, base * (r * factor) / (factor - 1));
    }

    private double parseSafeDouble(String text, double fallback) {
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    // --------------------------------------------------
    // INTERACTIVE STRATEGY & OPEN CHAT LOGIC
    // --------------------------------------------------

    private void selectStrategy(String strategyCode) {
        this.selectedStrategy = strategyCode;
        balancedBtn.repaint();
        aggressiveBtn.repaint();
        gentleBtn.repaint();
        updateMetricsPreview();
        generatePlan();
    }

    private void updateMetricsPreview() {
        try {
            double surplus = Double.parseDouble(surplusField.getText().trim());
            double balance = Math.max(0, Double.parseDouble(balanceField.getText().trim()));
            double rate = Math.max(0, Double.parseDouble(rateField.getText().trim()));
            double minPay = Math.max(0, Double.parseDouble(minPayField.getText().trim()));

            double interest = balance * rate / 100.0 / 12.0;
            double share = coach.getShareForStrategy(selectedStrategy);
            double targetPay = coach.computeSuggestedPayment(surplus, minPay, share);
            int months = coach.monthsToPayoff(balance, rate, targetPay);

            metricInterestVal.setText(String.format(Locale.US, "RM %.2f", interest));
            metricPaymentVal.setText(String.format(Locale.US, "RM %.2f", targetPay));
            if (balance <= 0) {
                metricMonthsVal.setText("Debt Free");
            } else if (months < 0) {
                metricMonthsVal.setText("Increase Pay");
            } else {
                metricMonthsVal.setText(months + " Months");
            }
        } catch (NumberFormatException ignored) {
        }
    }

    private void generatePlan() {
        try {
            final double income = readNumber(incomeField, "Monthly income", false);
            final double expense = readNumber(expenseField, "Monthly spending", false);
            final double surplus = readNumber(surplusField, "Monthly surplus", true);
            final double balance = readNumber(balanceField, "Loan balance", false);
            final double rate = readNumber(rateField, "Interest rate", false);
            final double minPay = readNumber(minPayField, "Minimum payment", false);

            updateMetricsPreview();
            addChatBubble("You", "Generate my " + selectedStrategy + " repayment strategy plan", true);
            setBusy(true);

            AIRunner.run(
                    () -> coach.adviseWithStrategy(
                            userId, income, expense, surplus, balance, rate, minPay, selectedStrategy),
                    result -> {
                        String badge = coach.lastReplyWasAI()
                                ? "Live AI  |  " + selectedStrategy
                                : "Smart Offline  |  " + selectedStrategy;
                        sourceBadgeLabel.setText(badge);
                        setBusy(false);
                        addChatBubble("Mochi  •  " + selectedStrategy, result, false);
                    });
        } catch (InvalidInputException e) {
            MintDialog.showMessageDialog(this, e.getMessage(), "Invalid Input",
                    MintDialog.WARNING_MESSAGE);
        }
    }

    private void sendCustomChat() {
        try {
            final double income = readNumber(incomeField, "Monthly income", false);
            final double expense = readNumber(expenseField, "Monthly spending", false);
            final double surplus = readNumber(surplusField, "Monthly surplus", true);
            final double balance = readNumber(balanceField, "Loan balance", false);
            final double rate = readNumber(rateField, "Interest rate", false);
            final double minPay = readNumber(minPayField, "Minimum payment", false);
            final String msg = questionField.getText().trim();

            if (msg.isEmpty()) {
                generatePlan();
                return;
            }

            questionField.setText("");
            updateMetricsPreview();
            addChatBubble("You", msg, true);
            setBusy(true);

            AIRunner.run(
                    () -> coach.chatWithMochi(
                            userId, msg, income, expense, surplus, balance, rate, minPay, selectedStrategy),
                    result -> {
                        String badge = coach.lastReplyWasAI() ? "Live AI Coach" : "Smart Offline Coach";
                        sourceBadgeLabel.setText(badge);
                        setBusy(false);
                        addChatBubble("Mochi", result, false);
                    });
        } catch (InvalidInputException e) {
            MintDialog.showMessageDialog(this, e.getMessage(), "Invalid Input",
                    MintDialog.WARNING_MESSAGE);
        }
    }

    private void setBusy(boolean busy) {
        planButton.setEnabled(!busy);
        askButton.setEnabled(!busy);
        if (busy) {
            sourceBadgeLabel.setText("Thinking...");
        }
        showThinkingBubble(busy);
    }

    private double readNumber(JTextField field, String label, boolean allowNegative)
            throws InvalidInputException {
        String text = field.getText().trim();
        double value;
        try {
            value = Double.parseDouble(text);
        } catch (NumberFormatException e) {
            throw new InvalidInputException(label + " must be a number.");
        }
        if (!allowNegative && value < 0) {
            throw new InvalidInputException(label + " cannot be negative.");
        }
        return value;
    }

    // --------------------------------------------------
    // CLEAN COMPONENT FACTORIES (PROTECTED FROM MintTheme)
    // --------------------------------------------------

    private JPanel createPlainPanel() {
        JPanel p = new JPanel() {
            @Override
            public void setBorder(Border border) {
            }
        };
        p.setOpaque(false);
        return p;
    }

    private JTextField createCleanTextField(String initialText, Color bg, int width, int height) {
        final Border fixedBorder = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                new EmptyBorder(5, 10, 5, 10));

        JTextField field = new JTextField(initialText) {
            @Override
            public void setBorder(Border border) {
                super.setBorder(fixedBorder);
            }
        };
        field.setFont(new Font("SansSerif", Font.PLAIN, 13));
        field.setForeground(TEXT_DARK);
        field.setBackground(bg);
        field.setCaretColor(TEXT_DARK);
        field.setPreferredSize(new Dimension(width, height));
        field.setBorder(fixedBorder);
        return field;
    }

    private JComboBox<String> createCleanComboBox(String[] items, int width, int height) {
        final Border fixedBorder = BorderFactory.createLineBorder(BORDER, 1);

        JComboBox<String> box = new JComboBox<String>(items) {
            @Override
            public void setBorder(Border border) {
                super.setBorder(fixedBorder);
            }
        };
        box.setFont(new Font("SansSerif", Font.PLAIN, 12));
        box.setForeground(TEXT_DARK);
        box.setBackground(CARD_WHITE);
        box.setOpaque(true);
        box.setFocusable(false);
        box.setPreferredSize(new Dimension(width, height));
        box.setBorder(fixedBorder);

        box.setUI(new BasicComboBoxUI() {
            @Override
            public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
                g.setColor(CARD_WHITE);
                g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
            }

            @Override
            protected JButton createArrowButton() {
                JButton arrow = new JButton() {
                    @Override
                    public void setBorder(Border border) {
                        super.setBorder(BorderFactory.createEmptyBorder());
                    }

                    @Override
                    protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(CARD_WHITE);
                        g2.fillRect(0, 0, getWidth(), getHeight());
                        g2.setColor(MINT_DARK);
                        g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                        int x = getWidth() / 2;
                        int y = getHeight() / 2;
                        g2.drawLine(x - 4, y - 2, x, y + 2);
                        g2.drawLine(x, y + 2, x + 4, y - 2);
                        g2.dispose();
                    }
                };
                arrow.setPreferredSize(new Dimension(30, height));
                arrow.setBorder(BorderFactory.createEmptyBorder());
                arrow.setContentAreaFilled(false);
                arrow.setFocusPainted(false);
                arrow.setOpaque(false);
                return arrow;
            }
        });

        box.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                                                          int index, boolean isSelected, boolean cellHasFocus) {
                JLabel lbl = (JLabel) super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);
                lbl.setBorder(new EmptyBorder(5, 10, 5, 10));
                lbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
                lbl.setBackground(isSelected ? MINT_PALE : CARD_WHITE);
                lbl.setForeground(TEXT_DARK);
                return lbl;
            }
        });

        return box;
    }

    private JButton createActionButton(String text, boolean primary, int width, int height) {
        JButton btn = new JButton(text) {
            @Override
            public void setUI(ButtonUI ui) {
                super.setUI(new BasicButtonUI());
            }

            @Override
            public void setBorder(Border border) {
                super.setBorder(BorderFactory.createEmptyBorder());
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                Color fill;
                if (!isEnabled()) {
                    fill = new Color(210, 222, 214);
                } else if (primary) {
                    fill = getModel().isRollover() ? MINT_ACCENT : MINT_DARK;
                } else {
                    fill = getModel().isRollover() ? MINT_HOVER : CARD_WHITE;
                }

                g2.setColor(fill);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);

                if (!primary) {
                    g2.setColor(BORDER);
                    g2.setStroke(new BasicStroke(1f));
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                }

                g2.setFont(getFont());
                g2.setColor(primary ? Color.WHITE : TEXT_DARK);
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(getText(), x, y);
                g2.dispose();
            }
        };
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setPreferredSize(new Dimension(width, height));
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setOpaque(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JButton createStrategyPill(String text, final String strategyCode, int width) {
        JButton btn = new JButton(text) {
            @Override
            public void setUI(ButtonUI ui) {
                super.setUI(new BasicButtonUI());
            }

            @Override
            public void setBorder(Border border) {
                super.setBorder(BorderFactory.createEmptyBorder());
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                boolean active = strategyCode.equals(selectedStrategy);
                Color fill = active ? MINT_DARK : (getModel().isRollover() ? MINT_HOVER : SOFT_BG);

                g2.setColor(fill);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);

                g2.setColor(active ? MINT_DARK : BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);

                g2.setFont(getFont());
                g2.setColor(active ? Color.WHITE : TEXT_DARK);
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(getText(), x, y);
                g2.dispose();
            }
        };
        btn.setFont(new Font("SansSerif", Font.BOLD, 11));
        btn.setPreferredSize(new Dimension(width, 28));
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setOpaque(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JButton createChipButton(String text) {
        JButton chip = new JButton(text) {
            @Override
            public void setUI(ButtonUI ui) {
                super.setUI(new BasicButtonUI());
            }

            @Override
            public void setBorder(Border border) {
                super.setBorder(new EmptyBorder(4, 8, 4, 8));
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2.setColor(getModel().isRollover() ? MINT_HOVER : MINT_PALE);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);

                g2.setColor(BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);

                g2.setFont(getFont());
                g2.setColor(TEXT_DARK);
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(getText(), x, y);
                g2.dispose();
            }
        };
        chip.setFont(new Font("SansSerif", Font.PLAIN, 11));
        chip.setBorder(new EmptyBorder(4, 8, 4, 8));
        chip.setContentAreaFilled(false);
        chip.setFocusPainted(false);
        chip.setOpaque(false);
        chip.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        chip.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                chip.repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                chip.repaint();
            }
        });
        return chip;
    }

    private static class RoundedPanel extends JPanel {
        private final Color bg;
        private final Color borderColor;
        private final int radius;

        RoundedPanel(Color bg, Color borderColor, int radius) {
            this.bg = bg;
            this.borderColor = borderColor;
            this.radius = radius;
            setOpaque(false);
        }

        @Override
        public void setBorder(Border border) {
            if (border instanceof EmptyBorder) {
                super.setBorder(border);
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            g2.setColor(borderColor);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class ScrollablePagePanel extends JPanel implements Scrollable {
        ScrollablePagePanel() {
            setOpaque(false);
        }

        @Override
        public void setBorder(Border border) {
            if (border instanceof EmptyBorder) {
                super.setBorder(border);
            }
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 18;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 72;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }
}