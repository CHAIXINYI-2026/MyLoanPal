package myloanpal;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Dialog;
import java.awt.Window;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.ImageIcon;
import javax.swing.RootPaneContainer;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.JScrollBar;
import javax.swing.border.AbstractBorder;
import java.awt.event.HierarchyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * Budget and savings page for MyLoanPal.
 * Uses a light background, white cards and soft mint accents.
 */
public class BudgetSavingsPanel extends JPanel {

    // Main colours - matched with MintTheme.
    private static final Color PAGE_BG = new Color(250, 252, 250);
    private static final Color CARD_WHITE = Color.WHITE;
    private static final Color INPUT_BG = new Color(248, 251, 248);
    private static final Color MINT = new Color(180, 211, 187);
    private static final Color MINT_DARK = new Color(125, 158, 135);
    private static final Color MINT_PALE = new Color(232, 241, 233);
    private static final Color TEXT_DARK = new Color(70, 86, 77);
    private static final Color TEXT_MUTED = new Color(135, 149, 139);
    private static final Color BORDER = new Color(220, 231, 221);
    private static final Color CORAL = new Color(225, 125, 120);
    private static final Color BLUE_SOFT = new Color(166, 190, 211);

    private static final DateTimeFormatter MONTH_FORMAT =
            DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH);

    private final TransactionManager manager;
    private final String userId;

    private final JComboBox<YearMonth> monthBox = new JComboBox<>();
    private final JLabel totalBudgetValue = createValueLabel("RM 0.00");
    private final JLabel totalSpentValue = createValueLabel("RM 0.00");
    private final JLabel remainingValue = createValueLabel("RM 0.00");
    private final JLabel usageValue = createValueLabel("0%");
    private final JProgressBar overallProgress = createProgressBar();

    private final JPanel budgetListPanel = new JPanel();
    private final JPanel savingsListPanel = new JPanel();

    // Monthly Budget form
    private final JComboBox<String> budgetCategoryBox = new JComboBox<>(new String[] {
        "Food", "Transport", "Study & Books", "Utilities & Rent", "Entertainment", "Other"
    });
    private final JTextField budgetLimitField = createInput("e.g. 200.00");

    // Savings Goal form
    private final JTextField goalNameField = createInput("e.g. Holiday Fund");
    private final JTextField goalTargetField = createInput("e.g. 1000.00");

    // Deposit / Withdraw form
    private final JComboBox<String> savingsPoolBox = new JComboBox<>();
    private final JTextField savingsActionAmountField = createInput("e.g. 50.00");

    private boolean updatingPoolBox = false;

    // Prevent two Add Budget / Add Goal windows from opening at the same time.
    private static javax.swing.JDialog activeEntryDialog;

    public BudgetSavingsPanel(TransactionManager manager, String userId) {
        this.manager = manager;
        this.userId = userId;

        setLayout(new BorderLayout());
        setBackground(PAGE_BG);
        setOpaque(true);

        JPanel pageContent = new JPanel();
        pageContent.setLayout(new BoxLayout(pageContent, BoxLayout.Y_AXIS));
        pageContent.setBackground(PAGE_BG);
        pageContent.setBorder(BorderFactory.createEmptyBorder(20, 24, 24, 24));

        pageContent.add(buildHeader());
        pageContent.add(Box.createVerticalStrut(18));
        pageContent.add(buildMonthlyOverview());
        pageContent.add(Box.createVerticalStrut(18));
        pageContent.add(buildBudgetCategories());
        pageContent.add(Box.createVerticalStrut(18));
        pageContent.add(buildSavingsGoals());
        pageContent.add(Box.createVerticalStrut(18));
        pageContent.add(buildMochiReminder());
        pageContent.add(Box.createVerticalStrut(22));
        pageContent.add(buildManagementSection());

        JScrollPane pageScroll = new JScrollPane(pageContent,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        pageScroll.setBorder(null);
        pageScroll.setBackground(PAGE_BG);
        pageScroll.getViewport().setBackground(PAGE_BG);
        pageScroll.getVerticalScrollBar().setUnitIncrement(18);
        pageScroll.getHorizontalScrollBar().setEnabled(false);
        add(pageScroll, BorderLayout.CENTER);

        monthBox.addActionListener(e -> refreshStatus());
        savingsPoolBox.addActionListener(e -> {
            if (!updatingPoolBox) {
                savingsActionAmountField.setText("");
            }
        });

        addHierarchyListener(e -> {
            if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && isShowing()) {
                refreshStatus();
            }
        });

        refreshStatus();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel titleBlock = new JPanel();
        titleBlock.setOpaque(false);
        titleBlock.setLayout(new BoxLayout(titleBlock, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Budget & Savings  ♡");
        title.setFont(new Font("SansSerif", Font.BOLD, 23));
        title.setForeground(TEXT_DARK);

        JLabel subtitle = new JLabel("Plan gently, save happily.");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setForeground(TEXT_MUTED);

        titleBlock.add(title);
        titleBlock.add(Box.createVerticalStrut(4));
        titleBlock.add(subtitle);
        header.add(titleBlock, BorderLayout.WEST);

        // Keep Save Changes on the same row as the main page title.
        JButton saveAll = createButton("Save Changes", TEXT_DARK, Color.WHITE);
        saveAll.addActionListener(e -> handleSaveAll());
        JPanel saveHolder = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 4));
        saveHolder.setOpaque(false);
        saveHolder.add(saveAll);
        header.add(saveHolder, BorderLayout.EAST);

        return header;
    }

    private JPanel buildMonthlyOverview() {
        RoundedCard card = new RoundedCard();
        card.setLayout(new BorderLayout(0, 15));
        card.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel heading = createSectionTitle("Monthly Overview");
        top.add(heading, BorderLayout.WEST);

        // Month selector: soft mint rounded field with a small custom arrow.
        monthBox.setFont(new Font("SansSerif", Font.PLAIN, 14));
        monthBox.setForeground(TEXT_DARK);
        monthBox.setBackground(Color.WHITE);
        monthBox.setPreferredSize(new Dimension(180, 42));
        monthBox.setMaximumRowCount(8);
        monthBox.setFocusable(false);
        monthBox.setBorder(new RoundedLineBorder(BORDER, 1, 18));
        monthBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(javax.swing.JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof YearMonth) {
                    setText(((YearMonth) value).format(MONTH_FORMAT));
                }
                setFont(new Font("SansSerif", Font.PLAIN, 14));
                setForeground(isSelected ? new Color(65, 105, 78) : TEXT_DARK);
                setBackground(isSelected ? MINT_PALE : Color.WHITE);
                setOpaque(true);
                setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
                return this;
            }
        });
        monthBox.setUI(createMintComboUI(38));
        monthBox.setOpaque(false);
        fillMonthChoices();
        JPanel monthHolder = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        monthHolder.setOpaque(false);
        monthHolder.add(monthBox);
        top.add(monthHolder, BorderLayout.EAST);
        card.add(top, BorderLayout.NORTH);

        JPanel stats = new JPanel(new GridLayout(2, 2, 12, 10));
        stats.setOpaque(false);
        stats.add(createMiniStat("TOTAL BUDGET", totalBudgetValue, MINT_DARK));
        stats.add(createMiniStat("TOTAL SPENT", totalSpentValue, CORAL));
        stats.add(createMiniStat("REMAINING BUDGET", remainingValue, TEXT_DARK));
        stats.add(createMiniStat("BUDGET USED", usageValue, MINT_DARK));

        JPanel center = new JPanel(new BorderLayout(0, 8));
        center.setOpaque(false);
        center.add(stats, BorderLayout.CENTER);
        overallProgress.setPreferredSize(new Dimension(100, 10));
        center.add(overallProgress, BorderLayout.SOUTH);
        card.add(center, BorderLayout.CENTER);
        return card;
    }

    private JPanel createMiniStat(String caption, JLabel value, Color valueColor) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(INPUT_BG);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));

        JLabel label = new JLabel(caption);
        label.setFont(new Font("SansSerif", Font.BOLD, 10));
        label.setForeground(TEXT_MUTED);
        value.setForeground(valueColor);
        value.setFont(new Font("SansSerif", Font.BOLD, 19));
        panel.add(label);
        panel.add(Box.createVerticalStrut(5));
        panel.add(value);
        return panel;
    }

    private JPanel buildBudgetCategories() {
        RoundedCard card = new RoundedCard();
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);
        heading.add(createSectionTitle("Budget Categories"), BorderLayout.WEST);
        JButton addButton = createButton("+ Add Budget", MINT_DARK, Color.WHITE);
        addButton.addActionListener(e -> showBudgetDialog());
        heading.add(addButton, BorderLayout.EAST);
        card.add(heading, BorderLayout.NORTH);

        budgetListPanel.setLayout(new BoxLayout(budgetListPanel, BoxLayout.Y_AXIS));
        budgetListPanel.setOpaque(false);
        card.add(budgetListPanel, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildSavingsGoals() {
        RoundedCard card = new RoundedCard();
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);
        heading.add(createSectionTitle("My Savings Goals  ♡"), BorderLayout.WEST);
        JButton addButton = createButton("+ Add Goal", MINT_DARK, Color.WHITE);
        addButton.addActionListener(e -> showGoalDialog());
        heading.add(addButton, BorderLayout.EAST);
        card.add(heading, BorderLayout.NORTH);

        savingsListPanel.setLayout(new BoxLayout(savingsListPanel, BoxLayout.Y_AXIS));
        savingsListPanel.setOpaque(false);
        card.add(savingsListPanel, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildMochiReminder() {
        JPanel reminder = new JPanel(new BorderLayout(12, 0));
        reminder.setBackground(new Color(238, 246, 238));
        reminder.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                BorderFactory.createEmptyBorder(15, 18, 15, 18)));
        reminder.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel heart = new JLabel("♡");
        heart.setFont(new Font("SansSerif", Font.BOLD, 27));
        heart.setForeground(MINT_DARK);
        reminder.add(heart, BorderLayout.WEST);

        JPanel words = new JPanel();
        words.setOpaque(false);
        words.setLayout(new BoxLayout(words, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Mochi's Reminder");
        title.setFont(new Font("SansSerif", Font.BOLD, 14));
        title.setForeground(TEXT_DARK);
        JLabel message = new JLabel("Small savings today can make big dreams tomorrow!");
        message.setFont(new Font("SansSerif", Font.PLAIN, 12));
        message.setForeground(TEXT_MUTED);
        words.add(title);
        words.add(Box.createVerticalStrut(4));
        words.add(message);
        reminder.add(words, BorderLayout.CENTER);
        return reminder;
    }

    private JPanel buildManagementSection() {
        JPanel section = new JPanel();
        section.setOpaque(false);
        section.setLayout(new BoxLayout(section, BoxLayout.Y_AXIS));
        section.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel title = createSectionTitle("Manage Your Budget & Savings");
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        section.add(title);
        section.add(Box.createVerticalStrut(12));

        section.add(buildSavingsActionForm());
        return section;
    }

    private JPanel buildSavingsActionForm() {
        RoundedCard card = new RoundedCard();
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(BorderFactory.createEmptyBorder(17, 19, 17, 19));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.add(createSectionTitle("Deposit / Withdraw"));
        heading.add(Box.createVerticalStrut(3));
        heading.add(createSmallText("Choose which savings goal you want to update."));
        card.add(heading, BorderLayout.NORTH);

        savingsPoolBox.setFont(new Font("SansSerif", Font.PLAIN, 12));
        savingsPoolBox.setBackground(INPUT_BG);
        savingsPoolBox.setForeground(TEXT_DARK);
        savingsPoolBox.setPreferredSize(new Dimension(180, 36));
        savingsPoolBox.setBorder(new RoundedLineBorder(BORDER, 1, 12));
        styleComboOptions(savingsPoolBox, 13);
        savingsPoolBox.setUI(createMintComboUI(34));
        savingsPoolBox.setFocusable(false);
        savingsPoolBox.setMaximumRowCount(6);

        JPanel fields = new JPanel(new GridLayout(1, 2, 12, 0));
        fields.setOpaque(false);
        fields.add(createLabeledComponent("Savings Goal", savingsPoolBox));
        fields.add(createLabeledField("Amount (RM)", savingsActionAmountField));
        card.add(fields, BorderLayout.CENTER);

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttonRow.setOpaque(false);
        JButton deposit = createButton("Deposit", MINT_DARK, Color.WHITE);
        JButton withdraw = createButton("Withdraw", new Color(250, 246, 245), CORAL);
        withdraw.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(235, 205, 202), 1),
                BorderFactory.createEmptyBorder(7, 16, 7, 16)));
        deposit.addActionListener(e -> handleDeposit());
        withdraw.addActionListener(e -> handleWithdraw());
        buttonRow.add(deposit);
        buttonRow.add(withdraw);
        card.add(buttonRow, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildSaveBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);
        bar.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel note = createSmallText("Remember to save your changes.");
        JButton saveAll = createButton("Save Changes", TEXT_DARK, Color.WHITE);
        saveAll.addActionListener(e -> handleSaveAll());
        bar.add(note, BorderLayout.WEST);
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        right.setOpaque(false);
        right.add(saveAll);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    private JPanel createLabeledField(String label, JTextField field) {
        return createLabeledComponent(label, field);
    }

    private JPanel createLabeledComponent(String label, Component component) {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        JLabel lbl = createSmallText(label);
        lbl.setForeground(TEXT_DARK);
        panel.add(lbl);
        panel.add(Box.createVerticalStrut(6));
        component.setPreferredSize(new Dimension(180, 36));
        panel.add(component);
        return panel;
    }

    private JTextField createInput(String hint) {
        JTextField field = new JTextField();
        field.setToolTipText(hint);
        field.setFont(new Font("SansSerif", Font.PLAIN, 13));
        field.setForeground(TEXT_DARK);
        field.setBackground(INPUT_BG);
        field.setCaretColor(TEXT_DARK);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                BorderFactory.createEmptyBorder(7, 10, 7, 10)));
        field.setPreferredSize(new Dimension(180, 36));
        return field;
    }

    private JButton createButton(String text, Color background, Color foreground) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 12));
        button.setForeground(foreground);
        button.setBackground(background);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(background.equals(MINT_DARK) ? MINT_DARK : BORDER, 1),
                BorderFactory.createEmptyBorder(7, 16, 7, 16)));
        button.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        return button;
    }

    private JLabel createSectionTitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 16));
        label.setForeground(TEXT_DARK);
        return label;
    }

    private JLabel createSmallText(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.PLAIN, 12));
        label.setForeground(TEXT_MUTED);
        return label;
    }

    private JLabel createValueLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 19));
        label.setForeground(TEXT_DARK);
        return label;
    }

    private JProgressBar createProgressBar() {
        JProgressBar bar = new RoundedProgressBar();
        bar.setValue(0);
        bar.setStringPainted(false);
        bar.setBorderPainted(false);
        bar.setOpaque(false);
        bar.setBackground(MINT_PALE);
        bar.setForeground(MINT_DARK);
        bar.setPreferredSize(new Dimension(100, 11));
        return bar;
    }

    private void fillMonthChoices() {
        monthBox.removeAllItems();
        YearMonth firstMonth = YearMonth.of(2026, 1);
        YearMonth current = YearMonth.now();
        for (YearMonth month = firstMonth; !month.isAfter(current); month = month.plusMonths(1)) {
            monthBox.addItem(month);
        }
        monthBox.setSelectedItem(current.isBefore(firstMonth) ? firstMonth : current);
    }

    private String getSelectedMonthKey() {
        YearMonth selected = (YearMonth) monthBox.getSelectedItem();
        return selected == null ? YearMonth.now().toString() : selected.toString();
    }

    private double getSpentForMonth(String monthKey) {
        if (manager == null) return 0.0;
        double total = 0.0;
        Transaction[] transactions = manager.getTransactionsByUser(userId);
        for (int i = 0; i < transactions.length; i++) {
            Transaction tx = transactions[i];
            if (tx instanceof Expense && tx.getDate().startsWith(monthKey)) {
                total += tx.getAmount();
            }
        }
        return total;
    }

    private double getCategorySpentForMonth(String category, String monthKey) {
        if (manager == null) return 0.0;
        double total = 0.0;
        Transaction[] transactions = manager.getTransactionsByUser(userId);
        for (int i = 0; i < transactions.length; i++) {
            Transaction tx = transactions[i];
            if (tx instanceof Expense
                    && tx.getCategory().equalsIgnoreCase(category)
                    && tx.getDate().startsWith(monthKey)) {
                total += tx.getAmount();
            }
        }
        return total;
    }
    
    private void syncExpenseCategories() {
    String[] lines = FileManager.readLines("data/categories.txt");
    if (lines == null || lines.length == 0) return;
    Object current = budgetCategoryBox.getSelectedItem();
    budgetCategoryBox.removeAllItems();
    for (String line : lines) {
        if (line == null || line.trim().isEmpty()) continue;
        String[] parts = line.split("\\|", -1);
        if (parts.length >= 2 && "EXPENSE".equalsIgnoreCase(parts[0].trim())) {
            budgetCategoryBox.addItem(parts[1].trim());
        }
    }
    if (budgetCategoryBox.getItemCount() == 0) {
        String[] defaults = {"Food", "Transport", "Study & Books", "Utilities & Rent", "Entertainment", "Other"};
        for (String d : defaults) budgetCategoryBox.addItem(d);
    }
    if (current != null) budgetCategoryBox.setSelectedItem(current);
}

    public void refreshStatus() {
        if (manager == null) return;
          syncExpenseCategories();

        String monthKey = getSelectedMonthKey();
        Budget[] budgets = manager.getBudgetsByUser(userId);
        double totalBudget = 0.0;
        for (int i = 0; i < budgets.length; i++) {
            totalBudget += budgets[i].getLimitAmount();
        }

        double totalSpent = getSpentForMonth(monthKey);
        double remaining = totalBudget - totalSpent;
        double percent = totalBudget > 0 ? totalSpent / totalBudget * 100.0 : 0.0;

        totalBudgetValue.setText(formatMoney(totalBudget));
        totalSpentValue.setText(formatMoney(totalSpent));
        remainingValue.setText(formatMoney(remaining));
        remainingValue.setForeground(remaining < 0 ? CORAL : TEXT_DARK);
        usageValue.setText(String.format("%.0f%%", percent));
        overallProgress.setValue((int) Math.max(0, Math.min(100, Math.round(percent))));
        overallProgress.setForeground(percent > 100 ? CORAL : MINT_DARK);

        refreshBudgetCards(budgets, monthKey);
        refreshSavingsCards();
        refreshSavingsPoolChoices();
    }

    private void refreshBudgetCards(Budget[] budgets, String monthKey) {
        budgetListPanel.removeAll();
        if (budgets.length == 0) {
            budgetListPanel.add(createEmptyHint("No budget categories yet. Click + Add Budget to create one."));
        } else {
            for (int i = 0; i < budgets.length; i++) {
                Budget budget = budgets[i];
                double spent = getCategorySpentForMonth(budget.getCategory(), monthKey);
                addBudgetRow(budget.getCategory(), spent, budget.getLimitAmount());
                if (i < budgets.length - 1) budgetListPanel.add(Box.createVerticalStrut(12));
            }
        }
        budgetListPanel.revalidate();
        budgetListPanel.repaint();
    }

    private void addBudgetRow(String category, double spent, double limit) {
        boolean over = spent > limit;
        double percentage = limit > 0 ? spent / limit * 100.0 : 0.0;
        double remaining = limit - spent;

        Color progressColor;
        if (over) {
            progressColor = CORAL;
        } else if (percentage >= 85.0) {
            progressColor = new Color(220, 181, 105); // Soft warm gold
        } else {
            progressColor = MINT_DARK;
        }

        JPanel row = new JPanel();
        row.setLayout(new BoxLayout(row, BoxLayout.Y_AXIS));
        row.setBackground(Color.WHITE);
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));

        JPanel top = new JPanel(new BorderLayout(10, 0));
        top.setOpaque(false);

        // A small hand-drawn pastel illustration badge for each category.
        CategoryIllustration categoryIcon = new CategoryIllustration(category);

        JLabel name = new JLabel(category);
        name.setFont(new Font("SansSerif", Font.BOLD, 13));
        name.setForeground(TEXT_DARK);
        JPanel nameGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        nameGroup.setOpaque(false);
        nameGroup.add(categoryIcon);
        nameGroup.add(name);

        JLabel amount = new JLabel(formatMoney(spent) + " / " + formatMoney(limit));
        amount.setFont(new Font("SansSerif", Font.BOLD, 12));
        amount.setForeground(over ? CORAL : TEXT_MUTED);
        top.add(nameGroup, BorderLayout.WEST);
        top.add(amount, BorderLayout.EAST);

        JProgressBar bar = createProgressBar();
        bar.setValue((int) Math.max(0, Math.min(100, Math.round(percentage))));
        bar.setForeground(progressColor);
        bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 12));
        bar.setPreferredSize(new Dimension(100, 12));

        String usageText = String.format(Locale.US, "%.0f%% used", percentage);
        String remainingText;
        if (over) {
            remainingText = formatMoney(Math.abs(remaining)) + " over budget";
        } else {
            remainingText = formatMoney(remaining) + " remaining";
        }

        JLabel percentLabel = createSmallText(usageText);
        percentLabel.setForeground(over ? CORAL : (percentage >= 85.0
                ? new Color(184, 145, 72) : TEXT_MUTED));
        JLabel remainingLabel = createSmallText(remainingText);
        remainingLabel.setForeground(over ? CORAL : TEXT_MUTED);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(percentLabel, BorderLayout.WEST);
        bottom.add(remainingLabel, BorderLayout.EAST);

        row.add(top);
        row.add(Box.createVerticalStrut(9));
        row.add(bar);
        row.add(Box.createVerticalStrut(6));
        row.add(bottom);
        budgetListPanel.add(row);
    }

    // Small vector illustrations are drawn directly in Java, so no image files are needed.
    private static class CategoryIllustration extends JPanel {
        private final String category;
        private final Color badgeColor;

        CategoryIllustration(String category) {
            this.category = category == null ? "" : category.toLowerCase(Locale.ROOT);
            this.badgeColor = iconBackground(this.category);
            setOpaque(false);
            setPreferredSize(new Dimension(42, 42));
            setMinimumSize(new Dimension(42, 42));
            setMaximumSize(new Dimension(42, 42));
        }

        private static Color iconBackground(String value) {
            if (value.contains("food") || value.contains("meal") || value.contains("drink")) return new Color(250, 240, 222);
            if (value.contains("transport") || value.contains("travel")) return new Color(231, 241, 248);
            if (value.contains("education") || value.contains("book")) return new Color(239, 235, 249);
            if (value.contains("shop") || value.contains("cloth")) return new Color(250, 234, 237);
            if (value.contains("entertain") || value.contains("game")) return new Color(248, 239, 224);
            if (value.contains("bill") || value.contains("utilit")) return new Color(232, 242, 233);
            return new Color(241, 239, 231);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            g.setColor(badgeColor);
            g.fillRoundRect(1, 1, w - 2, h - 2, 14, 14);

            Color dark = new Color(75, 111, 86);
            Color mid = new Color(125, 158, 135);
            Color light = new Color(255, 255, 255);
            g.setStroke(new java.awt.BasicStroke(2.0f, java.awt.BasicStroke.CAP_ROUND,
                    java.awt.BasicStroke.JOIN_ROUND));
            g.setColor(dark);

            if (category.contains("food") || category.contains("meal") || category.contains("drink")) {
                // Bowl with steam.
                g.drawArc(10, 17, 22, 16, 180, 180);
                g.drawLine(10, 25, 32, 25);
                g.drawLine(15, 15, 13, 10);
                g.drawLine(21, 14, 21, 8);
                g.drawLine(27, 15, 29, 10);
                g.setColor(mid);
                g.fillArc(12, 20, 18, 10, 180, 180);
            } else if (category.contains("transport") || category.contains("travel")) {
                // Compact little bus.
                g.drawRoundRect(8, 11, 26, 21, 5, 5);
                g.setColor(light);
                g.fillRoundRect(12, 14, 8, 7, 2, 2);
                g.fillRoundRect(22, 14, 8, 7, 2, 2);
                g.setColor(mid);
                g.fillRoundRect(11, 24, 20, 4, 2, 2);
                g.setColor(dark);
                g.fillOval(12, 29, 6, 6);
                g.fillOval(25, 29, 6, 6);
            } else if (category.contains("education") || category.contains("book")) {
                // Open book.
                g.drawRoundRect(8, 11, 13, 22, 3, 3);
                g.drawRoundRect(21, 11, 13, 22, 3, 3);
                g.drawLine(21, 12, 21, 32);
                g.setColor(mid);
                g.drawLine(11, 17, 18, 17);
                g.drawLine(24, 17, 31, 17);
                g.drawLine(11, 22, 18, 22);
                g.drawLine(24, 22, 31, 22);
            } else if (category.contains("shop") || category.contains("cloth")) {
                // Shopping bag with handles.
                g.drawRoundRect(10, 16, 22, 18, 4, 4);
                g.drawArc(15, 9, 12, 15, 0, 180);
                g.setColor(mid);
                g.drawLine(15, 22, 27, 22);
            } else if (category.contains("entertain") || category.contains("game")) {
                // Ticket with notched-looking ends and a star.
                g.drawRoundRect(8, 14, 26, 17, 4, 4);
                g.drawLine(21, 15, 21, 30);
                g.setColor(mid);
                g.drawLine(14, 20, 17, 20);
                g.drawLine(14, 25, 17, 25);
                g.drawLine(25, 20, 28, 20);
                g.drawLine(25, 25, 28, 25);
            } else if (category.contains("bill") || category.contains("utilit")) {
                // Little house.
                g.drawLine(8, 20, 21, 9);
                g.drawLine(21, 9, 34, 20);
                g.drawRoundRect(12, 19, 18, 15, 2, 2);
                g.setColor(mid);
                g.drawRoundRect(19, 25, 6, 9, 1, 1);
            } else {
                // Simple flower for custom categories.
                g.setColor(mid);
                g.fillOval(17, 8, 9, 9);
                g.fillOval(9, 16, 9, 9);
                g.fillOval(25, 16, 9, 9);
                g.fillOval(17, 24, 9, 9);
                g.setColor(new Color(230, 187, 105));
                g.fillOval(18, 17, 8, 8);
            }

            g.dispose();
        }
    }

    private void refreshSavingsCards() {
        savingsListPanel.removeAll();
        SavingsPool[] pools = manager.getSavingsPoolsByUser(userId);
        if (pools.length == 0) {
            savingsListPanel.add(createEmptyHint("No savings goals yet. Click + Add Goal to create your first goal."));
        } else {
            for (int i = 0; i < pools.length; i++) {
                addSavingsRow(pools[i]);
                if (i < pools.length - 1) savingsListPanel.add(Box.createVerticalStrut(12));
            }
        }
        savingsListPanel.revalidate();
        savingsListPanel.repaint();
    }

    private void addSavingsRow(SavingsPool pool) {
        JPanel row = new JPanel();
        row.setLayout(new BoxLayout(row, BoxLayout.Y_AXIS));
        row.setBackground(INPUT_BG);
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 88));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel name = new JLabel("♡  " + pool.getGoalName());
        name.setFont(new Font("SansSerif", Font.BOLD, 13));
        name.setForeground(TEXT_DARK);
        JLabel amount = new JLabel(formatMoney(pool.getCurrentAmount()) + " / "
                + formatMoney(pool.getTargetAmount()));
        amount.setFont(new Font("SansSerif", Font.PLAIN, 12));
        amount.setForeground(TEXT_MUTED);
        top.add(name, BorderLayout.WEST);
        top.add(amount, BorderLayout.EAST);

        double percentage = pool.getProgressPercentage();
        JProgressBar bar = createProgressBar();
        bar.setValue((int) Math.max(0, Math.min(100, Math.round(percentage))));
        bar.setForeground(BLUE_SOFT);
        bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 9));
        bar.setPreferredSize(new Dimension(100, 9));

        JLabel percentLabel = createSmallText(String.format("%.0f%% completed", percentage));
        row.add(top);
        row.add(Box.createVerticalStrut(8));
        row.add(bar);
        row.add(Box.createVerticalStrut(4));
        row.add(percentLabel);
        savingsListPanel.add(row);
    }

    private JLabel createEmptyHint(String text) {
        JLabel label = createSmallText(text);
        label.setFont(new Font("SansSerif", Font.ITALIC, 12));
        label.setBorder(BorderFactory.createEmptyBorder(5, 2, 5, 2));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private void refreshSavingsPoolChoices() {
        SavingsPool[] pools = manager.getSavingsPoolsByUser(userId);
        updatingPoolBox = true;
        savingsPoolBox.removeAllItems();
        for (int i = 0; i < pools.length; i++) {
            savingsPoolBox.addItem(pools[i].getGoalName());
        }
        if (pools.length > 0) savingsPoolBox.setSelectedIndex(0);
        updatingPoolBox = false;
    }

    private SavingsPool getSelectedSavingsPool() {
        SavingsPool[] pools = manager.getSavingsPoolsByUser(userId);
        int selected = savingsPoolBox.getSelectedIndex();
        if (selected < 0 || selected >= pools.length) return null;
        return pools[selected];
    }

    private void showBudgetDialog() {
        budgetCategoryBox.setSelectedItem("");
        budgetLimitField.setText("");
        showEntryDialog(true);
    }

    private void showGoalDialog() {
        goalNameField.setText("");
        goalTargetField.setText("");
        showEntryDialog(false);
    }

    private void showEntryDialog(final boolean budgetDialog) {
        final String dialogTitle = budgetDialog ? "Add Budget" : "Add Savings Goal";

        // Reuse the active entry dialog instead of opening a second one.
        // Close any extra visible copy left by an earlier page instance.
        Window[] openWindows = Window.getWindows();
        if (activeEntryDialog != null && activeEntryDialog.isShowing()) {
            for (int i = 0; i < openWindows.length; i++) {
                if (openWindows[i] instanceof javax.swing.JDialog) {
                    javax.swing.JDialog existing = (javax.swing.JDialog) openWindows[i];
                    if (existing != activeEntryDialog && existing.isShowing()
                            && dialogTitle.equals(existing.getTitle())) {
                        existing.dispose();
                    }
                }
            }
            activeEntryDialog.toFront();
            activeEntryDialog.requestFocus();
            return;
        }

        // Clean up any leftover dialog window from an earlier panel instance.
        for (int i = 0; i < openWindows.length; i++) {
            if (openWindows[i] instanceof javax.swing.JDialog) {
                javax.swing.JDialog existing = (javax.swing.JDialog) openWindows[i];
                if (existing.isShowing() && dialogTitle.equals(existing.getTitle())) {
                    existing.dispose();
                }
            }
        }

        Window owner = javax.swing.SwingUtilities.getWindowAncestor(this);
        final javax.swing.JDialog dialog = new javax.swing.JDialog(
                owner, dialogTitle, Dialog.ModalityType.APPLICATION_MODAL);
        activeEntryDialog = dialog;
        dialog.setUndecorated(true);
        dialog.setDefaultCloseOperation(javax.swing.JDialog.DISPOSE_ON_CLOSE);
        dialog.setResizable(false);

        final RootPaneContainer ownerRoot = owner instanceof RootPaneContainer
                ? (RootPaneContainer) owner : null;
        final Component oldGlass = ownerRoot == null ? null : ownerRoot.getGlassPane();
        if (ownerRoot != null) {
            JPanel dimLayer = new JPanel();
            dimLayer.setOpaque(true);
            dimLayer.setBackground(new Color(45, 55, 48, 78));
            ownerRoot.setGlassPane(dimLayer);
            dimLayer.setVisible(true);
        }
        dialog.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                if (activeEntryDialog == dialog) {
                    activeEntryDialog = null;
                }
                if (ownerRoot != null && oldGlass != null) {
                    ownerRoot.setGlassPane(oldGlass);
                    oldGlass.setVisible(false);
                }
            }
        });

        RoundedDialogPanel shell = new RoundedDialogPanel();
        shell.setLayout(new BorderLayout());
        shell.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel left = new JPanel();
        left.setBackground(new Color(239, 248, 241));
        left.setPreferredSize(new Dimension(205, 420));
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setBorder(BorderFactory.createEmptyBorder(22, 14, 18, 14));

        JLabel illustration = new JLabel();
        illustration.setAlignmentX(Component.CENTER_ALIGNMENT);
        String imagePath = budgetDialog
                ? "/myloanpal/images/budget_wallet.png"
                : "/myloanpal/images/savings_jar.png";
        java.net.URL imageUrl = getClass().getResource(imagePath);
        if (imageUrl != null) {
            ImageIcon original = new ImageIcon(imageUrl);
            java.awt.Image scaled = original.getImage().getScaledInstance(170, 175,
                    java.awt.Image.SCALE_SMOOTH);
            illustration.setIcon(new ImageIcon(scaled));
        } else {
            illustration.setText(budgetDialog ? "♡" : "✧");
            illustration.setFont(new Font("SansSerif", Font.BOLD, 56));
            illustration.setForeground(MINT_DARK);
        }
        left.add(Box.createVerticalGlue());
        left.add(illustration);
        left.add(Box.createVerticalStrut(18));
        JLabel tagline = new JLabel(budgetDialog
                ? "<html><center>Plan wisely,<br>spend better ♡</center></html>"
                : "<html><center>Small steps,<br>big dreams ♡</center></html>");
        tagline.setAlignmentX(Component.CENTER_ALIGNMENT);
        tagline.setHorizontalAlignment(SwingConstants.CENTER);
        tagline.setFont(new Font("SansSerif", Font.BOLD, 17));
        tagline.setForeground(new Color(77, 111, 88));
        left.add(tagline);
        left.add(Box.createVerticalGlue());

        JPanel right = new JPanel(new BorderLayout(0, 18));
        right.setBackground(Color.WHITE);
        right.setBorder(BorderFactory.createEmptyBorder(18, 24, 20, 14));

        JPanel titleArea = new JPanel(new BorderLayout(8, 0));
        titleArea.setOpaque(false);
        JPanel titleTexts = new JPanel();
        titleTexts.setOpaque(false);
        titleTexts.setLayout(new BoxLayout(titleTexts, BoxLayout.Y_AXIS));
        JLabel title = new JLabel(budgetDialog ? "Add Budget" : "Add Savings Goal");
        title.setFont(new Font("SansSerif", Font.BOLD, 21));
        title.setForeground(TEXT_DARK);
        java.net.URL titleImageUrl = getClass().getResource(imagePath);
        if (titleImageUrl != null) {
            ImageIcon titleImage = new ImageIcon(titleImageUrl);
            title.setIcon(new ImageIcon(titleImage.getImage().getScaledInstance(30, 30,
                    java.awt.Image.SCALE_SMOOTH)));
            title.setIconTextGap(10);
        }
        JLabel subtitle = createSmallText(budgetDialog
                ? "Set your monthly spending limit."
                : "Set a savings goal and reach it!");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 14));
        titleTexts.add(title);
        titleTexts.add(Box.createVerticalStrut(7));
        titleTexts.add(subtitle);
        titleArea.add(titleTexts, BorderLayout.CENTER);

        JButton close = new JButton("×");
        close.setFont(new Font("SansSerif", Font.PLAIN, 27));
        close.setForeground(TEXT_DARK);
        close.setContentAreaFilled(false);
        close.setBorderPainted(false);
        close.setFocusPainted(false);
        close.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        close.addActionListener(e -> dialog.dispose());
        titleArea.add(close, BorderLayout.EAST);
        right.add(titleArea, BorderLayout.NORTH);

        JPanel fields = new JPanel();
        fields.setOpaque(false);
        fields.setLayout(new BoxLayout(fields, BoxLayout.Y_AXIS));
        if (budgetDialog) {
            styleDialogCombo(budgetCategoryBox);
            fields.add(createDialogField("Category", budgetCategoryBox));
            fields.add(Box.createVerticalStrut(18));
            styleDialogInput(budgetLimitField);
            fields.add(createDialogField("Monthly Limit (RM)", budgetLimitField));
        } else {
            styleDialogInput(goalNameField);
            styleDialogInput(goalTargetField);
            fields.add(createDialogField("Goal Name", goalNameField));
            fields.add(Box.createVerticalStrut(18));
            fields.add(createDialogField("Target Amount (RM)", goalTargetField));
        }
        right.add(fields, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        JButton cancel = createDialogButton("Cancel", Color.WHITE, MINT_DARK, true);
        cancel.addActionListener(e -> dialog.dispose());
        JButton save = createDialogButton(budgetDialog ? "Save Budget" : "Create Goal",
                MINT_DARK, Color.WHITE, false);
        save.addActionListener(e -> {
            boolean saved;
            if (budgetDialog) {
                saved = handleSaveBudget();
            } else {
                saved = handleCreateGoal();
            }
            if (saved) dialog.dispose();
        });
        buttons.add(cancel);
        buttons.add(save);
        right.add(buttons, BorderLayout.SOUTH);

        shell.add(left, BorderLayout.WEST);
        shell.add(right, BorderLayout.CENTER);
        dialog.setContentPane(shell);
        dialog.getRootPane().setDefaultButton(save);
        dialog.setSize(790, 460);
        dialog.setLocationRelativeTo(owner != null ? owner : this);
        dialog.setVisible(true);
    }

    private JPanel createDialogField(String labelText, Component input) {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("SansSerif", Font.BOLD, 14));
        label.setForeground(TEXT_DARK);
        panel.add(label);
        panel.add(Box.createVerticalStrut(8));
        input.setPreferredSize(new Dimension(390, 44));
        input.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        panel.add(input);
        return panel;
    }

    private void styleDialogInput(JTextField field) {
        field.setFont(new Font("SansSerif", Font.PLAIN, 14));
        field.setForeground(TEXT_DARK);
        field.setBackground(new Color(250, 252, 250));
        field.setBorder(new RoundedLineBorder(new Color(214, 220, 216), 1, 14));
        field.setPreferredSize(new Dimension(390, 44));
    }

    private void styleDialogCombo(JComboBox<String> combo) {
        combo.setEditable(true); // Keep custom category entry available.
        combo.setFont(new Font("SansSerif", Font.PLAIN, 14));
        combo.setForeground(TEXT_DARK);
        combo.setBackground(Color.WHITE);
        combo.setOpaque(true);
        combo.setBorder(new RoundedLineBorder(new Color(214, 226, 216), 1, 14));
        combo.setPreferredSize(new Dimension(390, 44));
        combo.setMaximumRowCount(7);
        combo.setFocusable(false);
        combo.setUI(createMintComboUI(34));
        styleComboOptions(combo, 14);

        Component editor = combo.getEditor().getEditorComponent();
        editor.setFont(new Font("SansSerif", Font.PLAIN, 14));
        editor.setForeground(TEXT_DARK);
        editor.setBackground(Color.WHITE);
        if (editor instanceof JTextField) {
            JTextField textEditor = (JTextField) editor;
            textEditor.setBorder(BorderFactory.createEmptyBorder(5, 12, 5, 6));
            textEditor.setCaretColor(MINT_DARK);
            textEditor.setSelectionColor(MINT_PALE);
            textEditor.setSelectedTextColor(TEXT_DARK);
        }
    }

    // A consistent mint arrow and a custom popup scrollbar for every combo box.
    private BasicComboBoxUI createMintComboUI(final int arrowWidth) {
        return new BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                return new JButton() {
                    {
                        setPreferredSize(new Dimension(arrowWidth, 36));
                        setMinimumSize(new Dimension(arrowWidth, 30));
                        setMaximumSize(new Dimension(arrowWidth, 36));
                        setOpaque(false);
                        setContentAreaFilled(false);
                        setBorderPainted(false);
                        setFocusPainted(false);
                        setFocusable(false);
                    }

                    @Override
                    protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(new Color(239, 247, 240));
                        g2.fillRoundRect(1, 2, getWidth() - 3, getHeight() - 4, 10, 10);
                        g2.setColor(MINT_DARK);
                        g2.setStroke(new java.awt.BasicStroke(2.0f,
                                java.awt.BasicStroke.CAP_ROUND, java.awt.BasicStroke.JOIN_ROUND));
                        int cx = getWidth() / 2;
                        int cy = getHeight() / 2;
                        g2.drawLine(cx - 4, cy - 2, cx, cy + 2);
                        g2.drawLine(cx, cy + 2, cx + 4, cy - 2);
                        g2.dispose();
                    }
                };
            }

            @Override
            protected javax.swing.plaf.basic.ComboPopup createPopup() {
                return new BasicComboPopup(comboBox) {
                    @Override
                    protected JScrollPane createScroller() {
                        JScrollPane scroller = super.createScroller();
                        scroller.setBorder(BorderFactory.createLineBorder(BORDER, 1));
                        scroller.getViewport().setBackground(Color.WHITE);
                        JScrollBar bar = scroller.getVerticalScrollBar();
                        bar.setPreferredSize(new Dimension(9, 0));
                        bar.setBackground(new Color(242, 247, 243));
                        bar.setUI(new BasicScrollBarUI() {
                            @Override
                            protected void configureScrollBarColors() {
                                thumbColor = MINT;
                                thumbDarkShadowColor = MINT_DARK;
                                thumbHighlightColor = MINT_PALE;
                                trackColor = new Color(242, 247, 243);
                                trackHighlightColor = new Color(242, 247, 243);
                            }

                            @Override
                            protected JButton createDecreaseButton(int orientation) {
                                return createBlankScrollButton();
                            }

                            @Override
                            protected JButton createIncreaseButton(int orientation) {
                                return createBlankScrollButton();
                            }

                            @Override
                            protected void paintThumb(Graphics g, javax.swing.JComponent c,
                                    java.awt.Rectangle bounds) {
                                if (bounds.isEmpty() || !scrollbar.isEnabled()) return;
                                Graphics2D g2 = (Graphics2D) g.create();
                                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                        RenderingHints.VALUE_ANTIALIAS_ON);
                                g2.setColor(MINT_DARK);
                                g2.fillRoundRect(bounds.x + 2, bounds.y + 2,
                                        Math.max(3, bounds.width - 4), Math.max(8, bounds.height - 4),
                                        8, 8);
                                g2.dispose();
                            }

                            @Override
                            protected void paintTrack(Graphics g, javax.swing.JComponent c,
                                    java.awt.Rectangle bounds) {
                                Graphics2D g2 = (Graphics2D) g.create();
                                g2.setColor(new Color(242, 247, 243));
                                g2.fillRoundRect(bounds.x, bounds.y, bounds.width, bounds.height,
                                        8, 8);
                                g2.dispose();
                            }
                        });
                        return scroller;
                    }
                };
            }
        };
    }

    private JButton createBlankScrollButton() {
        JButton button = new JButton();
        button.setPreferredSize(new Dimension(0, 0));
        button.setMinimumSize(new Dimension(0, 0));
        button.setMaximumSize(new Dimension(0, 0));
        button.setVisible(false);
        return button;
    }

    // Gives every dropdown the same clean white-and-mint option list.
    private void styleComboOptions(JComboBox<?> combo, final int fontSize) {
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(javax.swing.JList<?> list,
                    Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setFont(new Font("SansSerif", Font.PLAIN, fontSize));
                setForeground(isSelected ? new Color(65, 105, 78) : TEXT_DARK);
                setBackground(isSelected ? MINT_PALE : Color.WHITE);
                setOpaque(true);
                setBorder(BorderFactory.createEmptyBorder(9, 13, 9, 13));
                return this;
            }
        });
    }

    private JButton createDialogButton(String text, Color background,
            Color foreground, boolean outline) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                boolean hover = getModel().isRollover();
                Color fill = outline ? Color.WHITE : (hover
                        ? new Color(108, 145, 119) : MINT_DARK);
                g2.setColor(fill);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 13, 13);
                g2.setColor(outline ? new Color(190, 213, 194) : MINT_DARK);
                g2.setStroke(new java.awt.BasicStroke(1.2f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 13, 13);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        button.setFont(new Font("SansSerif", Font.BOLD, 14));
        button.setForeground(outline ? MINT_DARK : Color.WHITE);
        button.setBackground(background);
        button.setFocusPainted(false);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setOpaque(false);
        button.setRolloverEnabled(true);
        button.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        return button;
    }

    private boolean handleSaveBudget() {
        String category = String.valueOf(budgetCategoryBox.getEditor().getItem()).trim();
        if (category.isEmpty()) {
            showWarning("Missing Category", "Please enter a budget category.");
            return false;
        }
        double limit;
        try {
            limit = Double.parseDouble(budgetLimitField.getText().trim());
        } catch (NumberFormatException ex) {
            showWarning("Invalid Limit", "Please enter a valid monthly limit.");
            return false;
        }
        try {
            manager.setOrUpdateBudget(userId, category, limit);
            refreshStatus();
            showInfo("Budget Saved", "Budget for \"" + category + "\" has been saved.");
            budgetCategoryBox.setSelectedItem("");
            budgetLimitField.setText("");
            return true;
        } catch (InvalidInputException ex) {
            showWarning("Invalid Input", ex.getMessage());
            return false;
        }
    }

    private boolean handleCreateGoal() {
        String name = goalNameField.getText().trim();
        if (name.isEmpty()) {
            showWarning("Missing Goal Name", "Please enter a name for your savings goal.");
            return false;
        }
        double target;
        try {
            target = Double.parseDouble(goalTargetField.getText().trim());
        } catch (NumberFormatException ex) {
            showWarning("Invalid Target", "Please enter a valid target amount.");
            return false;
        }
        try {
            SavingsPool pool = new SavingsPool(userId, name, target, 0.0);
            manager.addSavingsPool(pool);
            refreshStatus();
            showInfo("Goal Created", "Your savings goal \"" + name + "\" has been created.");
            goalNameField.setText("");
            goalTargetField.setText("");
            return true;
        } catch (InvalidInputException ex) {
            showWarning("Invalid Input", ex.getMessage());
            return false;
        }
    }

    private Double parseActionAmount() {
        double amount;
        try {
            amount = Double.parseDouble(savingsActionAmountField.getText().trim());
        } catch (NumberFormatException ex) {
            showWarning("Invalid Amount", "Please enter a valid amount.");
            return null;
        }
        if (amount <= 0 || Double.isInfinite(amount) || Double.isNaN(amount)) {
            showWarning("Invalid Amount", "Amount must be greater than 0.");
            return null;
        }
        return amount;
    }

    private void handleDeposit() {
        SavingsPool pool = getSelectedSavingsPool();
        if (pool == null) {
            showWarning("No Savings Goal", "Please create a savings goal first.");
            return;
        }
        Double amount = parseActionAmount();
        if (amount == null) return;
        try {
            pool.deposit(amount);
            refreshStatus();
            savingsActionAmountField.setText("");
            showInfo("Deposit Successful", formatMoney(amount) + " has been added to " + pool.getGoalName() + ".");
        } catch (InvalidInputException ex) {
            showWarning("Invalid Input", ex.getMessage());
        }
    }

    private void handleWithdraw() {
        SavingsPool pool = getSelectedSavingsPool();
        if (pool == null) {
            showWarning("No Savings Goal", "Please create a savings goal first.");
            return;
        }
        Double amount = parseActionAmount();
        if (amount == null) return;
        try {
            pool.withdraw(amount);
            refreshStatus();
            savingsActionAmountField.setText("");
            showInfo("Withdrawal Successful", formatMoney(amount) + " has been withdrawn from " + pool.getGoalName() + ".");
        } catch (InvalidInputException ex) {
            showWarning("Invalid Input", ex.getMessage());
        } catch (InsufficientBalanceException ex) {
            showWarning("Insufficient Balance", ex.getMessage());
        }
    }

    private void handleSaveAll() {
        if (manager == null) return;
        manager.saveAll();
        showInfo("Saved", "All changes have been saved to data/.");
    }

    private void showInfo(String title, String message) {
        MintDialog.showMessageDialog(this, message, title, MintDialog.INFORMATION_MESSAGE);
    }

    private void showWarning(String title, String message) {
        MintDialog.showMessageDialog(this, message, title, MintDialog.WARNING_MESSAGE);
    }

    private String formatMoney(double amount) {
        return String.format(Locale.US, "RM %.2f", amount);
    }

    // Slim progress bar with softly rounded ends, matching the mint dashboard.
    private static class RoundedProgressBar extends JProgressBar {
        RoundedProgressBar() {
            super(0, 100);
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            int barHeight = Math.max(8, getHeight() - 2);
            int y = (getHeight() - barHeight) / 2;
            int arc = barHeight;
            g2.setColor(MINT_PALE);
            g2.fillRoundRect(0, y, getWidth(), barHeight, arc, arc);
            int fillWidth = (int) Math.round(getWidth() * (getValue() / 100.0));
            if (fillWidth > 0) {
                g2.setColor(getForeground());
                g2.fillRoundRect(0, y, Math.min(getWidth(), fillWidth), barHeight, arc, arc);
            }
            g2.dispose();
        }
    }

    // White card with a subtle border and rounded corners.
    private static class RoundedLineBorder extends AbstractBorder {
        private final Color color;
        private final int thickness;
        private final int radius;

        RoundedLineBorder(Color color, int thickness, int radius) {
            this.color = color;
            this.thickness = thickness;
            this.radius = radius;
        }

        @Override
        public void paintBorder(Component component, Graphics graphics,
                int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new java.awt.BasicStroke(thickness));
            int inset = thickness / 2;
            g2.drawRoundRect(x + inset, y + inset,
                    width - thickness, height - thickness, radius, radius);
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component component) {
            return new Insets(4, 12, 4, 8);
        }
    }

    private static class RoundedDialogPanel extends JPanel {
        RoundedDialogPanel() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(0, 0, 0, 24));
            g2.fillRoundRect(4, 5, getWidth() - 9, getHeight() - 9, 26, 26);
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(0, 0, getWidth() - 8, getHeight() - 8, 26, 26);
            g2.setColor(new Color(224, 232, 225));
            g2.drawRoundRect(0, 0, getWidth() - 9, getHeight() - 9, 26, 26);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class RoundedCard extends JPanel {
        RoundedCard() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(CARD_WHITE);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
            g2.setColor(BORDER);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
