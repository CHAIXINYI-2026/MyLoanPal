package myloanpal;

import java.awt.AlphaComposite;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.HierarchyEvent;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.border.Border;

// Macaron blue liquid-glass styled panel for managing monthly budgets and savings goals.
public class BudgetSavingsPanel extends JPanel {
    private static final Color BG_MACARON_TOP = new Color(214, 238, 255);
    private static final Color BG_MACARON_BOTTOM = new Color(188, 224, 252);
    private static final Color GLASS_SURFACE = new Color(255, 255, 255, 190);
    private static final Color GLASS_ITEM = new Color(240, 249, 255, 215);
    private static final Color GLASS_BORDER = new Color(255, 255, 255, 235);
    private static final Color GLASS_EDGE_SOFT = new Color(147, 197, 253, 140);

    private static final Color TEXT_DEEP_BLUE = new Color(15, 42, 74);
    private static final Color TEXT_MIST_BLUE = new Color(71, 101, 130);
    private static final Color MACARON_BLUE = new Color(79, 156, 245);
    private static final Color MACARON_MINT = new Color(45, 180, 155);
    private static final Color CORAL_ALERT = new Color(224, 92, 108);

    private final TransactionManager manager;
    private final String userId;

    private final JTextField categoryField = createGlassInputField("Food");
    private final JTextField limitField = createGlassInputField("200.00");
    private final JTextField goalNameField = createGlassInputField("Emergency Fund");
    private final JTextField targetAmountField = createGlassInputField("500.00");
    private final JTextField savingsAmountField = createGlassInputField("50.00");

    private final JLabel totalSavingsValueLabel = createKpiValueLabel("RM 0.00", MACARON_MINT);
    private final JLabel budgetHealthValueLabel = createKpiValueLabel("All On Track", MACARON_BLUE);

    private final JPanel cardsContainer = new JPanel();

    private final JButton saveBudgetButton = createLiquidButton("Save Budget", MACARON_BLUE, Color.WHITE, MACARON_BLUE);
    private final JButton depositButton = createLiquidButton("Deposit", MACARON_MINT, Color.WHITE, MACARON_MINT);
    private final JButton withdrawButton = createLiquidButton("Withdraw", GLASS_ITEM, CORAL_ALERT, CORAL_ALERT);
    private final JButton saveAllButton = createLiquidButton("Save Changes", GLASS_SURFACE, TEXT_DEEP_BLUE, GLASS_EDGE_SOFT);

    public BudgetSavingsPanel(TransactionManager manager, String userId) {
        this.manager = manager;
        this.userId = userId;

        setLayout(new BorderLayout(0, 14));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        add(buildHeaderSection(), BorderLayout.NORTH);
        add(buildBodySplit(), BorderLayout.CENTER);
        add(buildFooterBar(), BorderLayout.SOUTH);

        saveBudgetButton.addActionListener(e -> handleSaveBudget());
        depositButton.addActionListener(e -> handleDeposit());
        withdrawButton.addActionListener(e -> handleWithdraw());
        saveAllButton.addActionListener(e -> handleSaveAll());

        addHierarchyListener(e -> {
            if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && isShowing()) {
                refreshStatus();
            }
        });

        refreshStatus();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        GradientPaint bgGrad = new GradientPaint(0, 0, BG_MACARON_TOP, w, h, BG_MACARON_BOTTOM);
        g2.setPaint(bgGrad);
        g2.fillRect(0, 0, w, h);

        // Soft liquid orbs for layered glass depth
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.42f));
        g2.setColor(new Color(224, 244, 255));
        g2.fillOval(-70, -60, 280, 220);

        g2.setColor(new Color(165, 216, 255));
        g2.fillOval(w - 240, 40, 290, 240);

        g2.setColor(new Color(190, 245, 235));
        g2.fillOval(w / 3, h - 150, 320, 210);

        g2.dispose();
        super.paintComponent(g);
    }

    private JPanel buildHeaderSection() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 12));
        wrapper.setOpaque(false);

        JPanel titleBlock = new JPanel(new BorderLayout(0, 3));
        titleBlock.setOpaque(false);

        JLabel titleLabel = new JLabel("Budget & Savings");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 21));
        titleLabel.setForeground(TEXT_DEEP_BLUE);

        JLabel subtitleLabel = new JLabel("Macaron blue glass overview for your monthly spending limits and savings goals.");
        subtitleLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitleLabel.setForeground(TEXT_MIST_BLUE);

        titleBlock.add(titleLabel, BorderLayout.NORTH);
        titleBlock.add(subtitleLabel, BorderLayout.SOUTH);
        wrapper.add(titleBlock, BorderLayout.NORTH);

        JPanel kpiRow = new JPanel(new GridLayout(1, 2, 14, 0));
        kpiRow.setOpaque(false);
        kpiRow.add(createGlassKpiCard("TOTAL SAVINGS BALANCE", totalSavingsValueLabel, "Combined balance across savings goals"));
        kpiRow.add(createGlassKpiCard("BUDGET STATUS", budgetHealthValueLabel, "Live status for this month's budgets"));
        wrapper.add(kpiRow, BorderLayout.CENTER);

        return wrapper;
    }

    private JPanel createGlassKpiCard(String caption, JLabel valueLabel, String note) {
        GlassPanel card = new GlassPanel(GLASS_SURFACE, 14);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel capLabel = new JLabel(caption);
        capLabel.setFont(new Font("SansSerif", Font.BOLD, 11));
        capLabel.setForeground(TEXT_MIST_BLUE);
        capLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel noteLabel = new JLabel(note);
        noteLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        noteLabel.setForeground(TEXT_MIST_BLUE);
        noteLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(capLabel);
        card.add(Box.createVerticalStrut(4));
        card.add(valueLabel);
        card.add(Box.createVerticalStrut(4));
        card.add(noteLabel);
        return card;
    }

    private JPanel buildBodySplit() {
        JPanel split = new JPanel(new GridLayout(1, 2, 16, 0));
        split.setOpaque(false);
        split.add(buildLeftFormCard());
        split.add(buildRightOverviewCard());
        return split;
    }

    private JPanel buildLeftFormCard() {
        GlassPanel card = new GlassPanel(GLASS_SURFACE, 16);
        card.setLayout(new BorderLayout(0, 12));

        JLabel cardTitle = new JLabel("Quick Controls");
        cardTitle.setFont(new Font("SansSerif", Font.BOLD, 15));
        cardTitle.setForeground(TEXT_DEEP_BLUE);
        card.add(cardTitle, BorderLayout.NORTH);

        JPanel formGrid = new JPanel(new GridBagLayout());
        formGrid.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 0, 6, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        addFormRow(formGrid, gbc, 0, "Category", categoryField);
        addFormRow(formGrid, gbc, 1, "Monthly Limit (RM)", limitField);
        addFormRow(formGrid, gbc, 2, "Savings Goal", goalNameField);
        addFormRow(formGrid, gbc, 3, "Target Amount (RM)", targetAmountField);
        addFormRow(formGrid, gbc, 4, "Deposit / Withdraw (RM)", savingsAmountField);

        card.add(formGrid, BorderLayout.CENTER);

        JPanel btnArea = new JPanel(new GridLayout(2, 2, 8, 8));
        btnArea.setOpaque(false);
        btnArea.add(saveBudgetButton);
        btnArea.add(depositButton);
        btnArea.add(withdrawButton);
        btnArea.add(new JLabel());

        card.add(btnArea, BorderLayout.SOUTH);
        return card;
    }

    private void addFormRow(JPanel parent, GridBagConstraints gbc, int row, String labelText, JTextField field) {
        gbc.gridy = row * 2;
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lbl.setForeground(TEXT_MIST_BLUE);
        parent.add(lbl, gbc);

        gbc.gridy = row * 2 + 1;
        parent.add(field, gbc);
    }

    private JPanel buildRightOverviewCard() {
        GlassPanel card = new GlassPanel(GLASS_SURFACE, 16);
        card.setLayout(new BorderLayout(0, 10));

        JLabel cardTitle = new JLabel("Goals & Budgets");
        cardTitle.setFont(new Font("SansSerif", Font.BOLD, 15));
        cardTitle.setForeground(TEXT_DEEP_BLUE);
        card.add(cardTitle, BorderLayout.NORTH);

        cardsContainer.setLayout(new BoxLayout(cardsContainer, BoxLayout.Y_AXIS));
        cardsContainer.setOpaque(false);

        JScrollPane scroll = new JScrollPane(cardsContainer);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(14);
        card.add(scroll, BorderLayout.CENTER);

        return card;
    }

    private JPanel buildFooterBar() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);

        JLabel tip = new JLabel("Tip: Switching back to this tab refreshes your latest expense totals.");
        tip.setFont(new Font("SansSerif", Font.PLAIN, 12));
        tip.setForeground(TEXT_MIST_BLUE);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        right.setOpaque(false);
        right.add(saveAllButton);

        footer.add(tip, BorderLayout.WEST);
        footer.add(right, BorderLayout.EAST);
        return footer;
    }

    private JTextField createGlassInputField(String defaultValue) {
        JTextField tf = new JTextField(defaultValue);
        tf.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tf.setForeground(TEXT_DEEP_BLUE);
        tf.setBackground(new Color(255, 255, 255, 225));
        tf.setPreferredSize(new Dimension(180, 32));
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GLASS_EDGE_SOFT, 1),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
        return tf;
    }

    private JLabel createKpiValueLabel(String text, Color color) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 20));
        lbl.setForeground(color);
        return lbl;
    }

    private JButton createLiquidButton(String text, Color bg, Color fg, Color borderColor) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(120, 34));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor, 1),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)
        ));
        return btn;
    }

    private JPanel createProgressRowCard(String title, String rightSummary, double percent, boolean isOverBudget) {
        GlassPanel itemCard = new GlassPanel(GLASS_ITEM, 10);
        itemCard.setLayout(new BoxLayout(itemCard, BoxLayout.Y_AXIS));
        itemCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        itemCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));

        JPanel topLine = new JPanel(new BorderLayout());
        topLine.setOpaque(false);
        topLine.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("SansSerif", Font.BOLD, 13));
        titleLbl.setForeground(TEXT_DEEP_BLUE);

        JLabel rightLbl = new JLabel(rightSummary);
        rightLbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
        rightLbl.setForeground(isOverBudget ? CORAL_ALERT : TEXT_MIST_BLUE);

        topLine.add(titleLbl, BorderLayout.WEST);
        topLine.add(rightLbl, BorderLayout.EAST);

        int barVal = (int) Math.max(0, Math.min(100, Math.round(percent)));
        JProgressBar bar = new JProgressBar(0, 100);
        bar.setValue(barVal);
        bar.setStringPainted(false);
        bar.setPreferredSize(new Dimension(100, 7));
        bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 7));
        bar.setBackground(new Color(209, 233, 252));
        bar.setForeground(isOverBudget ? CORAL_ALERT : MACARON_MINT);
        bar.setBorderPainted(false);
        bar.setAlignmentX(Component.LEFT_ALIGNMENT);

        itemCard.add(topLine);
        itemCard.add(Box.createVerticalStrut(7));
        itemCard.add(bar);
        return itemCard;
    }

    private JLabel createSectionHeading(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 11));
        lbl.setForeground(TEXT_MIST_BLUE);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private JLabel createEmptyHint(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("SansSerif", Font.ITALIC, 12));
        lbl.setForeground(TEXT_MIST_BLUE);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private void handleSaveBudget() {
        String category = categoryField.getText().trim();
        String limitStr = limitField.getText().trim();

        if (category.isEmpty()) {
            showWarning("Missing Category", "Please enter a budget category such as Food.");
            return;
        }

        double limit;
        try {
            limit = Double.parseDouble(limitStr);
        } catch (NumberFormatException ex) {
            showWarning("Invalid Limit", "Please enter a valid number for the budget limit.");
            return;
        }

        try {
            manager.setOrUpdateBudget(userId, category, limit);
            manager.recalculateBudgetsForUser(userId);
            refreshStatus();

            Budget target = findBudgetByCategory(category);
            if (target != null) {
                target.checkBudgetExceeded();
            }
            JOptionPane.showMessageDialog(this,
                    "Budget for \"" + category + "\" is now set to RM " + String.format("%.2f", limit) + ".",
                    "Budget Saved", JOptionPane.INFORMATION_MESSAGE);
        } catch (InvalidInputException ex) {
            showWarning("Invalid Input", ex.getMessage());
        } catch (BudgetExceededException ex) {
            showWarning("Budget Exceeded",
                    "Spending has already passed this limit.\n" + ex.getMessage());
        }
    }

    private Budget findBudgetByCategory(String category) {
        for (Budget b : manager.getBudgetsByUser(userId)) {
            if (b.getCategory().equalsIgnoreCase(category)) {
                return b;
            }
        }
        return null;
    }

    private void handleDeposit() {
        Double amount = parsePositiveAmount(savingsAmountField.getText().trim());
        if (amount == null) {
            return;
        }
        try {
            SavingsPool pool = getOrCreateSavingsPool();
            pool.deposit(amount);
            refreshStatus();
        } catch (InvalidInputException ex) {
            showWarning("Invalid Input", ex.getMessage());
        }
    }

    private void handleWithdraw() {
        Double amount = parsePositiveAmount(savingsAmountField.getText().trim());
        if (amount == null) {
            return;
        }
        try {
            SavingsPool pool = getOrCreateSavingsPool();
            pool.withdraw(amount);
            refreshStatus();
        } catch (InvalidInputException ex) {
            showWarning("Invalid Input", ex.getMessage());
        } catch (InsufficientBalanceException ex) {
            showWarning("Insufficient Balance",
                    "Not enough funds in your savings goal.\n" + ex.getMessage());
        }
    }

    private Double parsePositiveAmount(String text) {
        try {
            double val = Double.parseDouble(text);
            if (val <= 0) {
                showWarning("Invalid Amount", "Amount must be greater than 0.");
                return null;
            }
            return val;
        } catch (NumberFormatException ex) {
            showWarning("Invalid Number", "Please enter a valid number.");
            return null;
        }
    }

    private SavingsPool getOrCreateSavingsPool() throws InvalidInputException {
        SavingsPool[] pools = manager.getSavingsPoolsByUser(userId);
        if (pools.length > 0) {
            return pools[0];
        }

        String goalName = goalNameField.getText().trim();
        if (goalName.isEmpty()) {
            goalName = "Emergency Fund";
        }

        double target;
        try {
            target = Double.parseDouble(targetAmountField.getText().trim());
        } catch (NumberFormatException ex) {
            throw new InvalidInputException("Savings target must be a valid number.");
        }

        SavingsPool created = new SavingsPool(userId, goalName, target, 0.0);
        manager.addSavingsPool(created);
        return created;
    }

    private void handleSaveAll() {
        if (manager != null) {
            manager.saveAll();
            JOptionPane.showMessageDialog(this,
                    "All changes have been saved to data/.",
                    "Saved", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void showWarning(String title, String message) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.WARNING_MESSAGE);
    }

    public void refreshStatus() {
        if (manager == null) {
            return;
        }

        SavingsPool[] pools = manager.getSavingsPoolsByUser(userId);
        double totalSaved = 0.0;
        for (SavingsPool p : pools) {
            totalSaved += p.getCurrentAmount();
        }
        totalSavingsValueLabel.setText(String.format("RM %.2f", totalSaved));

        Budget[] budgets = manager.getBudgetsByUser(userId);
        int exceededCount = 0;
        for (Budget b : budgets) {
            if (b.isExceeded()) {
                exceededCount++;
            }
        }
        if (exceededCount > 0) {
            budgetHealthValueLabel.setText(exceededCount + " Exceeded");
            budgetHealthValueLabel.setForeground(CORAL_ALERT);
        } else {
            budgetHealthValueLabel.setText("All On Track");
            budgetHealthValueLabel.setForeground(MACARON_BLUE);
        }

        cardsContainer.removeAll();
        cardsContainer.add(createSectionHeading("SAVINGS GOALS"));
        cardsContainer.add(Box.createVerticalStrut(6));

        if (pools.length == 0) {
            cardsContainer.add(createEmptyHint("No savings goal yet. Enter an amount and click Deposit."));
        } else {
            for (SavingsPool p : pools) {
                String summary = String.format("RM %.2f / %.2f (%.0f%%)",
                        p.getCurrentAmount(), p.getTargetAmount(), p.getProgressPercentage());
                cardsContainer.add(createProgressRowCard(p.getGoalName(), summary, p.getProgressPercentage(), false));
                cardsContainer.add(Box.createVerticalStrut(8));
            }
        }

        cardsContainer.add(Box.createVerticalStrut(10));
        cardsContainer.add(createSectionHeading("MONTHLY BUDGETS"));
        cardsContainer.add(Box.createVerticalStrut(6));

        if (budgets.length == 0) {
            cardsContainer.add(createEmptyHint("No budgets set yet. Set a category and limit on the left."));
        } else {
            for (Budget b : budgets) {
                boolean over = b.isExceeded();
                String summary = String.format("RM %.2f / %.2f%s",
                        b.getSpentAmount(), b.getLimitAmount(), over ? " · Over" : "");
                cardsContainer.add(createProgressRowCard(b.getCategory(), summary, b.getUsagePercentage(), over));
                cardsContainer.add(Box.createVerticalStrut(8));
            }
        }

        cardsContainer.revalidate();
        cardsContainer.repaint();
    }

    // Translucent liquid-glass container with bright top/side highlight and soft border.
    private static class GlassPanel extends JPanel {
        private final Color fillColor;
        private final int pad;

        GlassPanel(Color fillColor, int pad) {
            this.fillColor = fillColor;
            this.pad = pad;
            setOpaque(false);
            Border innerPad = BorderFactory.createEmptyBorder(pad, pad + 2, pad, pad + 2);
            Border outerRing = BorderFactory.createLineBorder(GLASS_EDGE_SOFT, 1);
            setBorder(BorderFactory.createCompoundBorder(outerRing, innerPad));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            g2.setColor(fillColor);
            g2.fillRoundRect(0, 0, w - 1, h - 1, 16, 16);

            // Top glass specular sheen
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.45f));
            g2.setColor(GLASS_BORDER);
            g2.drawLine(8, 1, w - 9, 1);

            g2.dispose();
            super.paintComponent(g);
        }
    }
}