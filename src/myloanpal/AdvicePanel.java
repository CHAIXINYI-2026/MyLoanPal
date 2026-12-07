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
import java.awt.RenderingHints;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicScrollBarUI;

/**
 * The "Repayment Advice" page — styled to match Mochi Pet Room & Transactions.
 */
public class AdvicePanel extends JPanel {

    private RepaymentCoach coach;
    private String userId;
    private TransactionManager transactionManager;

    private JTextField incomeField = new JTextField("1200.00");
    private JTextField expenseField = new JTextField("800.00");
    private JTextField surplusField = new JTextField("400.00");
    private JTextField balanceField = new JTextField("18450.00");
    private JTextField rateField = new JTextField("1.0");
    private JTextField minPayField = new JTextField("180.00");

    private JTextField monthField =
            new JTextField(new SimpleDateFormat("yyyy-MM").format(new Date()));

    private JTextArea resultArea = new JTextArea(6, 40);

    private JButton adviceButton = new JButton("Get Repayment Advice");
    private JButton fillButton = new JButton("Fill from Transactions");

    // Unified Mint Theme Palette
    private final Color PAGE_BG = new Color(238, 246, 238);
    private final Color CARD_WHITE = Color.WHITE;
    private final Color MINT_DARK = new Color(91, 132, 103);
    private final Color MINT_PALE = new Color(232, 242, 233);
    private final Color SOFT_BG = new Color(247, 250, 247);
    private final Color TEXT_DARK = new Color(65, 83, 72);
    private final Color TEXT_MUTED = new Color(130, 147, 136);
    private final Color BORDER = new Color(211, 226, 214);

    public AdvicePanel(RepaymentCoach coach, String userId) {
        this.coach = coach;
        this.userId = userId;

        setLayout(new BorderLayout());
        setBackground(PAGE_BG);
        setBorder(new EmptyBorder(18, 22, 18, 22));

        JPanel page = new JPanel();
        page.setOpaque(false);
        page.setLayout(new BoxLayout(page, BoxLayout.Y_AXIS));

        page.add(createHeaderCard());
        page.add(Box.createVerticalStrut(14));

        page.add(createAutoFillCard());
        page.add(Box.createVerticalStrut(14));

        page.add(createFiguresCard());
        page.add(Box.createVerticalStrut(14));

        page.add(createAdviceCard());
        page.add(Box.createVerticalStrut(16));

        page.add(createBottomActionRow());

        JScrollPane pageScroll = new JScrollPane(page);
        pageScroll.setBorder(null);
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

        adviceButton.addActionListener(e -> getAdvice());
        fillButton.addActionListener(e -> fillFromTransactions());
    }

    // --------------------------------------------------
    // 1. HEADER CARD
    // --------------------------------------------------

    private JPanel createHeaderCard() {
        RoundedPanel header = new RoundedPanel(CARD_WHITE, BORDER, 20);
        header.setLayout(new BorderLayout());
        header.setBorder(new EmptyBorder(22, 24, 22, 24));
        header.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE, 105));

        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Repayment Advice");
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        title.setForeground(TEXT_DARK);

        JLabel subtitle = new JLabel(
                "Personalized loan payoff strategy based on your monthly cash flow");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setForeground(TEXT_MUTED);

        titleBox.add(title);
        titleBox.add(Box.createVerticalStrut(5));
        titleBox.add(subtitle);

        header.add(titleBox, BorderLayout.CENTER);

        return header;
    }

    // --------------------------------------------------
    // 2. AUTO-FILL FROM TRANSACTIONS CARD
    // --------------------------------------------------

    private JPanel createAutoFillCard() {
        RoundedPanel card = new RoundedPanel(MINT_PALE, BORDER, 18);
        card.setLayout(new BorderLayout(16, 0));
        card.setBorder(new EmptyBorder(14, 20, 14, 20));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));

        JPanel leftInfo = new JPanel();
        leftInfo.setOpaque(false);
        leftInfo.setLayout(new BoxLayout(leftInfo, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Sync with Monthly Transactions");
        title.setFont(new Font("SansSerif", Font.BOLD, 13));
        title.setForeground(TEXT_DARK);

        JLabel hint = new JLabel("Enter a month (yyyy-MM) to auto-fill income, spending & surplus");
        hint.setFont(new Font("SansSerif", Font.PLAIN, 12));
        hint.setForeground(MINT_DARK);

        leftInfo.add(title);
        leftInfo.add(Box.createVerticalStrut(3));
        leftInfo.add(hint);

        JPanel rightControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightControls.setOpaque(false);

        styleTextField(monthField);
        monthField.setPreferredSize(new Dimension(120, 38));
        monthField.setHorizontalAlignment(JTextField.CENTER);

        styleActionButton(fillButton, false, 185, 38);

        rightControls.add(monthField);
        rightControls.add(fillButton);

        card.add(leftInfo, BorderLayout.CENTER);
        card.add(rightControls, BorderLayout.EAST);

        return card;
    }

    // --------------------------------------------------
    // 3. YOUR FIGURES CARD (2-Column Clean Grid)
    // --------------------------------------------------

    private JPanel createFiguresCard() {
        RoundedPanel card = new RoundedPanel(CARD_WHITE, BORDER, 20);
        card.setLayout(new BorderLayout(10, 14));
        card.setBorder(new EmptyBorder(18, 22, 20, 22));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 285));

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);

        JLabel heading = new JLabel("YOUR FIGURES");
        heading.setFont(new Font("SansSerif", Font.BOLD, 13));
        heading.setForeground(TEXT_DARK);

        JLabel subHint = new JLabel("Adjust any number below before generating advice");
        subHint.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subHint.setForeground(TEXT_MUTED);

        topRow.add(heading, BorderLayout.WEST);
        topRow.add(subHint, BorderLayout.EAST);

        JPanel grid = new JPanel(new GridLayout(3, 2, 22, 12));
        grid.setOpaque(false);

        grid.add(createFieldGroup("Monthly Income (RM)", incomeField));
        grid.add(createFieldGroup("Loan Balance (RM)", balanceField));

        grid.add(createFieldGroup("Average Monthly Spending (RM)", expenseField));
        grid.add(createFieldGroup("Annual Interest Rate (%)", rateField));

        grid.add(createFieldGroup("Monthly Surplus (RM)", surplusField));
        grid.add(createFieldGroup("Minimum Monthly Payment (RM)", minPayField));

        card.add(topRow, BorderLayout.NORTH);
        card.add(grid, BorderLayout.CENTER);

        return card;
    }

    private JPanel createFieldGroup(String labelText, JTextField field) {
        JPanel group = new JPanel(new BorderLayout(0, 5));
        group.setOpaque(false);

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("SansSerif", Font.BOLD, 12));
        label.setForeground(TEXT_DARK);

        styleTextField(field);

        group.add(label, BorderLayout.NORTH);
        group.add(field, BorderLayout.CENTER);

        return group;
    }

    // --------------------------------------------------
    // 4. ADVICE RESULT CARD
    // --------------------------------------------------

    private JPanel createAdviceCard() {
        RoundedPanel card = new RoundedPanel(CARD_WHITE, BORDER, 20);
        card.setLayout(new BorderLayout(10, 12));
        card.setBorder(new EmptyBorder(18, 22, 20, 22));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel headingRow = new JPanel(new BorderLayout());
        headingRow.setOpaque(false);

        JLabel heading = new JLabel("MOCHI'S REPAYMENT ADVICE  ♡");
        heading.setFont(new Font("SansSerif", Font.BOLD, 14));
        heading.setForeground(TEXT_DARK);

        JLabel hint = new JLabel("Powered by Mochi Financial Coach");
        hint.setFont(new Font("SansSerif", Font.PLAIN, 12));
        hint.setForeground(TEXT_MUTED);

        headingRow.add(heading, BorderLayout.WEST);
        headingRow.add(hint, BorderLayout.EAST);

        resultArea.setEditable(false);
        resultArea.setLineWrap(true);
        resultArea.setWrapStyleWord(true);
        resultArea.setFont(new Font("SansSerif", Font.PLAIN, 14));
        resultArea.setForeground(TEXT_DARK);
        resultArea.setBackground(SOFT_BG);
        resultArea.setBorder(new EmptyBorder(14, 16, 14, 16));
        resultArea.setText(
                "Click \"Get Repayment Advice\" below to calculate monthly interest "
                + "and see a realistic repayment plan tailored to your budget! ♡");

        JScrollPane resultScroll = new JScrollPane(resultArea);
        resultScroll.setBorder(BorderFactory.createLineBorder(BORDER));
        resultScroll.getViewport().setBackground(SOFT_BG);
        resultScroll.setPreferredSize(new Dimension(700, 175));
        resultScroll.getVerticalScrollBar().setUnitIncrement(12);
        resultScroll.getVerticalScrollBar().setPreferredSize(new Dimension(6, 0));

        card.add(headingRow, BorderLayout.NORTH);
        card.add(resultScroll, BorderLayout.CENTER);

        return card;
    }

    // --------------------------------------------------
    // 5. BOTTOM ACTION BUTTON ROW
    // --------------------------------------------------

    private JPanel createBottomActionRow() {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));

        styleActionButton(adviceButton, true, 240, 44);
        row.add(adviceButton);

        return row;
    }

    // --------------------------------------------------
    // STYLING HELPERS
    // --------------------------------------------------

    private void styleTextField(JTextField field) {
        field.setFont(new Font("SansSerif", Font.PLAIN, 14));
        field.setForeground(TEXT_DARK);
        field.setBackground(SOFT_BG);
        field.setCaretColor(MINT_DARK);
        field.setPreferredSize(new Dimension(180, 38));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                new EmptyBorder(6, 12, 6, 12)));
    }

    private void styleActionButton(JButton button, boolean primary, int width, int height) {
        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setRolloverEnabled(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(width, height));
        button.setMinimumSize(new Dimension(width, height));
        button.setMaximumSize(new Dimension(width, height));

        button.setUI(new BasicButtonUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                JButton b = (JButton) c;
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                Color bgColor;
                Color textColor;

                if (!b.isEnabled()) {
                    bgColor = new Color(214, 223, 216);
                    textColor = new Color(115, 132, 120);
                } else if (primary) {
                    bgColor = MINT_DARK;
                    textColor = Color.WHITE;
                } else {
                    bgColor = CARD_WHITE;
                    textColor = MINT_DARK;
                }

                g2.setColor(bgColor);
                g2.fillRoundRect(0, 0, b.getWidth(), b.getHeight(), 14, 14);

                if (!primary && b.isEnabled()) {
                    g2.setColor(BORDER);
                    g2.setStroke(new BasicStroke(1f));
                    g2.drawRoundRect(0, 0, b.getWidth() - 1, b.getHeight() - 1, 14, 14);
                }

                g2.setFont(b.getFont());
                FontMetrics fm = g2.getFontMetrics();
                String text = b.getText();
                int x = (b.getWidth() - fm.stringWidth(text)) / 2;
                int y = (b.getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                g2.setColor(textColor);
                g2.drawString(text, x, y);

                g2.dispose();
            }
        });
    }

    // --------------------------------------------------
    // LOGIC (UNCHANGED)
    // --------------------------------------------------

    /** Reads the figures, asks the coach, and shows the answer. */
    private void getAdvice() {
        try {
            final double income = readNumber(incomeField, "Monthly income", false);
            final double expense = readNumber(expenseField, "Monthly spending", false);
            final double surplus = readNumber(surplusField, "Monthly surplus", true);
            final double balance = readNumber(balanceField, "Loan balance", false);
            final double rate = readNumber(rateField, "Interest rate", false);
            final double minPay = readNumber(minPayField, "Minimum payment", false);

            adviceButton.setEnabled(false);
            resultArea.setText("Mochi is calculating your repayment strategy... ♡");
            AIRunner.run(
                    () -> coach.advise(userId, income, expense, surplus, balance, rate, minPay),
                    result -> {
                        String source = coach.lastReplyWasAI() ? "AI advice" : "offline advice";
                        resultArea.setText(result + "\n\n(" + source + ")");
                        adviceButton.setEnabled(true);
                    });
        } catch (InvalidInputException e) {
            MintDialog.showMessageDialog(this, e.getMessage(), "Invalid Input",
                    MintDialog.WARNING_MESSAGE);
        }
    }

    /** Reads one number from a text field, or throws InvalidInputException. */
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

    /** Gives the page access to the student's transactions. */
    public void setTransactionManager(TransactionManager transactionManager) {
        this.transactionManager = transactionManager;
    }

    /** Fills income, spending and surplus from the student's transactions in the chosen month. */
    private void fillFromTransactions() {
        try {
            if (transactionManager == null) {
                throw new InvalidInputException("The transactions are not connected to this page.");
            }
            String month = monthField.getText().trim();
            if (month.length() != 7 || month.charAt(4) != '-') {
                throw new InvalidInputException("Month must follow yyyy-MM format, for example 2026-12.");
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
                throw new InvalidInputException("No transactions found for " + month
                        + ". Add some on the Transactions tab first.");
            }
            incomeField.setText(String.format(Locale.US, "%.2f", income));
            expenseField.setText(String.format(Locale.US, "%.2f", expense));
            surplusField.setText(String.format(Locale.US, "%.2f", income - expense));
        } catch (InvalidInputException e) {
            MintDialog.showMessageDialog(this, e.getMessage(), "Cannot Fill Figures",
                    MintDialog.WARNING_MESSAGE);
        }
    }

    // --------------------------------------------------
    // ROUNDED CARD COMPONENT
    // --------------------------------------------------

    private static class RoundedPanel extends JPanel {

        private final Color fill;
        private final Color outline;
        private final int arc;

        RoundedPanel(Color fill, Color outline, int arc) {
            this.fill = fill;
            this.outline = outline;
            this.arc = arc;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);

            g2.setColor(outline);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);

            g2.dispose();
            super.paintComponent(g);
        }
    }
}