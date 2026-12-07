package myloanpal;

import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.RowFilter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.basic.BasicComboBoxUI;

public class TransactionPanel extends JPanel {

    private TransactionManager manager;
    private String userId;
    private PetCoordinator coordinator;

    // Transaction inputs
    private JComboBox<String> typeBox =
            new JComboBox<>(new String[]{"EXPENSE", "INCOME"});

    private JTextField dateField =
            new JTextField(new SimpleDateFormat("yyyy-MM-dd").format(new Date()));

    private static final String[] CATEGORIES = {
        "Food", "Transport", "Education", "Shopping",
        "Entertainment", "Bills", "Others"
    };
    
    private static final String[] EXPENSE_CATEGORIES = {
        "Food", "Transport", "Education", "Shopping",
        "Entertainment", "Bills", "Others"
    };

    private static final String[] INCOME_CATEGORIES = {
        "Allowance", "Scholarship", "Part-time",
        "Freelance", "Bonus", "Others"
    };

    private JComboBox<String> categoryBox =
            new JComboBox<>(EXPENSE_CATEGORIES);


    private JTextField amountField = new JTextField("15.00");
    private JTextField noteField = new JTextField("");
    private JTextField searchField = new JTextField();

    // Buttons
    private JButton addButton = new JButton("+ Add Transaction");
    private JButton saveButton = new JButton("Save All");
    private JButton deleteButton = new JButton("Delete Selected");

    // Labels
    private JLabel petMessage =
            new JLabel("Mochi is ready to help you!");

    private JLabel incomeLabel = new JLabel("RM 0.00");
    private JLabel expenseLabel = new JLabel("RM 0.00");
    private JLabel balanceLabel = new JLabel("RM 0.00");

    // Table
    private DefaultTableModel tableModel;
    private JTable transactionTable;
    private TableRowSorter<DefaultTableModel> sorter;
    private Transaction[] displayedTransactions;

    private JPanel contentPanel;
    private JPanel tableCard;
    private JScrollPane tableScroll;

    // Colors
    private final Color BG = new Color(238, 246, 238);
    private final Color WHITE = Color.WHITE;
    private final Color GREEN = new Color(125, 169, 137);
    private final Color DARK_GREEN = new Color(55, 82, 65);
    private final Color LIGHT_GREEN = new Color(225, 239, 226);
    private final Color MUTED = new Color(125, 140, 130);
    private final Color SOFT_BG = new Color(247, 250, 247);
    private final Color INCOME_GREEN = new Color(75, 145, 90);
    private final Color EXPENSE_RED = new Color(209, 111, 106);
    private final Color CORAL = new Color(230, 160, 154);
    private final Color GRID_GREEN = new Color(215, 230, 217);

    public TransactionPanel(TransactionManager manager, String userId) {

        this.manager = manager;
        this.userId = userId;

        setLayout(new BorderLayout());
        setBackground(BG);

        // MAIN CONTENT
        contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(BG);
        contentPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        // HEADER
        JPanel header = createCard();
        header.setLayout(new BorderLayout());
        header.setBorder(new EmptyBorder(30, 24, 30, 24));

        header.setPreferredSize(new Dimension(900, 155));
        header.setMinimumSize(new Dimension(0, 155));
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE, 155));

        JPanel titlePanel = new JPanel(new GridLayout(2, 1, 0, 5));
        titlePanel.setOpaque(false);

        JLabel title = createTitle("My Transactions");
        title.setFont(new Font("Segoe UI", Font.BOLD, 29));

        JLabel subtitle = new JLabel(
                "Track your income and expenses easily!");

        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitle.setForeground(MUTED);

        titlePanel.add(title);
        titlePanel.add(subtitle);
        
        styleDropdown(typeBox, 2);
        styleDropdown(categoryBox, EXPENSE_CATEGORIES.length);

        typeBox.addActionListener(e -> {
            String selectedType = (String) typeBox.getSelectedItem();
            if ("INCOME".equalsIgnoreCase(selectedType)) {
                categoryBox.setModel(new DefaultComboBoxModel<>(INCOME_CATEGORIES));
                categoryBox.setMaximumRowCount(INCOME_CATEGORIES.length);
            } else {
                categoryBox.setModel(new DefaultComboBoxModel<>(EXPENSE_CATEGORIES));
                categoryBox.setMaximumRowCount(EXPENSE_CATEGORIES.length);
            }
            categoryBox.setSelectedIndex(0);
        });

        styleButton(saveButton, GREEN, WHITE);

        header.add(titlePanel, BorderLayout.WEST);
        header.add(saveButton, BorderLayout.EAST);

        // NEW TRANSACTION FORM
        JPanel formCard = createCard();
        formCard.setLayout(new BorderLayout(10, 15));
        formCard.setBorder(new EmptyBorder(18, 20, 18, 20));
        
        // Reset form fields after adding a transaction
        typeBox.setSelectedIndex(0); 
        amountField.setText("");
        noteField.setText("");

        JLabel formTitle = createTitle("+ New Transaction");
        formTitle.setFont(new Font("Segoe UI", Font.BOLD, 21));

        formCard.add(formTitle, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(2, 5, 12, 12));
        form.setBackground(WHITE);

        form.add(createFormLabel("Type"));
        form.add(createFormLabel("Date (yyyy-MM-dd)"));
        form.add(createFormLabel("Category"));
        form.add(createFormLabel("Amount (RM)"));
        form.add(createFormLabel("Note"));

        styleInput(typeBox);
        styleInput(dateField);
        styleInput(categoryBox);
        styleInput(amountField);
        styleInput(noteField);

        styleDropdown(typeBox, 2);
        styleDropdown(categoryBox, 7);

        form.add(typeBox);
        form.add(dateField);
        form.add(categoryBox);
        form.add(amountField);
        form.add(noteField);

        JPanel formBottom = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 0, 0));
        formBottom.setOpaque(false);

        styleButton(addButton, GREEN, WHITE);
        formBottom.add(addButton);

        JPanel formContent = new JPanel(new BorderLayout(0, 15));
        formContent.setOpaque(false);

        formContent.add(form, BorderLayout.CENTER);
        formContent.add(formBottom, BorderLayout.SOUTH);

        formCard.add(formContent, BorderLayout.CENTER);

        formCard.setPreferredSize(new Dimension(900, 270));
        formCard.setMinimumSize(new Dimension(0, 270));
        formCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 270));

        // TRANSACTION TABLE
        tableCard = createCard();
        tableCard.setLayout(new BorderLayout(10, 15));
        tableCard.setBorder(new EmptyBorder(18, 20, 18, 20));

        // Table title and search area
        JPanel tableHeader = new JPanel(new BorderLayout(15, 0));
        tableHeader.setOpaque(false);

        JLabel tableTitle = createTitle("My Transactions");
        tableTitle.setFont(new Font("Segoe UI", Font.BOLD, 21));

        // Search field design
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        searchField.setForeground(MUTED);
        searchField.setOpaque(false);
        searchField.setBorder(BorderFactory.createEmptyBorder());
        searchField.setToolTipText("Search category or note");

        String placeholder = "Search by category or note...";
        searchField.setText(placeholder);

        searchField.addFocusListener(new java.awt.event.FocusAdapter() {

            @Override
            public void focusGained(java.awt.event.FocusEvent e) {

                if (searchField.getText().equals(placeholder)) {
                    searchField.setText("");
                    searchField.setForeground(DARK_GREEN);
                }
            }

            @Override
            public void focusLost(java.awt.event.FocusEvent e) {

                if (searchField.getText().isEmpty()) {
                    searchField.setText(placeholder);
                    searchField.setForeground(MUTED);
                }
            }
        });

        JComponent searchIcon = new JComponent() {

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                g2.setColor(new Color(125, 153, 133));
                g2.setStroke(new BasicStroke(1.8f));

                g2.drawOval(3, 4, 11, 11);
                g2.drawLine(13, 14, 19, 20);

                g2.dispose();
            }
        };

        searchIcon.setPreferredSize(new Dimension(22, 25));

        JPanel searchPanel = new JPanel(new BorderLayout(8, 0)) {

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                g2.setColor(new Color(247, 250, 247));
                g2.fillRoundRect(
                        0, 0, getWidth(), getHeight(), 14, 14);

                g2.setColor(new Color(205, 220, 207));
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(
                        0, 0, getWidth() - 1,
                        getHeight() - 1, 14, 14);

                g2.dispose();
                super.paintComponent(g);
            }
        };

        searchPanel.setOpaque(false);
        searchPanel.setBorder(new EmptyBorder(5, 12, 5, 12));

        searchPanel.add(searchIcon, BorderLayout.WEST);
        searchPanel.add(searchField, BorderLayout.CENTER);

        searchPanel.setPreferredSize(new Dimension(260, 43));
        searchPanel.setMinimumSize(new Dimension(260, 43));

        tableHeader.add(tableTitle, BorderLayout.WEST);
        tableHeader.add(searchPanel, BorderLayout.EAST);

        String[] columns = {
            "#", "Type", "Date", "Category", "Amount (RM)", "Note"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        transactionTable = new JTable(tableModel);

        transactionTable.setRowHeight(45);
        transactionTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        transactionTable.setForeground(DARK_GREEN);
        transactionTable.setBackground(WHITE);
        transactionTable.setGridColor(GRID_GREEN);
        transactionTable.setSelectionBackground(LIGHT_GREEN);
        transactionTable.setSelectionForeground(DARK_GREEN);

        transactionTable.setShowVerticalLines(true);
        transactionTable.setShowHorizontalLines(true);
        transactionTable.setIntercellSpacing(new Dimension(1, 1));
        transactionTable.setFillsViewportHeight(true);

        transactionTable.setAutoResizeMode(
                JTable.AUTO_RESIZE_ALL_COLUMNS);

        transactionTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        transactionTable.getTableHeader().setFont(
                new Font("Segoe UI", Font.BOLD, 13));

        transactionTable.getTableHeader().setBackground(LIGHT_GREEN);
        transactionTable.getTableHeader().setForeground(DARK_GREEN);
        transactionTable.getTableHeader().setPreferredSize(
                new Dimension(0, 45));

        transactionTable.getTableHeader().setReorderingAllowed(false);

        transactionTable.getTableHeader().setDefaultRenderer(
                new DefaultTableCellRenderer() {

            @Override
            public Component getTableCellRendererComponent(
                    JTable table,
                    Object value,
                    boolean isSelected,
                    boolean hasFocus,
                    int row,
                    int column) {

                JLabel label = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);

                label.setFont(new Font("Segoe UI", Font.BOLD, 13));
                label.setForeground(DARK_GREEN);
                label.setBackground(LIGHT_GREEN);
                label.setOpaque(true);

                label.setBorder(
                        BorderFactory.createMatteBorder(
                                0, 0, 1, 1, GRID_GREEN));

                label.setHorizontalAlignment(JLabel.CENTER);

                return label;
            }
        });

        transactionTable.getColumnModel().getColumn(0).setPreferredWidth(45);
        transactionTable.getColumnModel().getColumn(1).setPreferredWidth(90);
        transactionTable.getColumnModel().getColumn(2).setPreferredWidth(115);
        transactionTable.getColumnModel().getColumn(3).setPreferredWidth(145);
        transactionTable.getColumnModel().getColumn(4).setPreferredWidth(110);
        transactionTable.getColumnModel().getColumn(5).setPreferredWidth(200);

        transactionTable.setDefaultRenderer(
                Object.class, new DefaultTableCellRenderer() {

            @Override
            public Component getTableCellRendererComponent(
                    JTable table,
                    Object value,
                    boolean isSelected,
                    boolean hasFocus,
                    int row,
                    int column) {

                JLabel label = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);

                label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                label.setBorder(new EmptyBorder(0, 10, 0, 5));
                label.setOpaque(true);

                if (isSelected) {
                    label.setBackground(LIGHT_GREEN);
                    label.setForeground(DARK_GREEN);
                } else {
                    label.setBackground(WHITE);
                    label.setForeground(DARK_GREEN);
                }

                if (column == 0 && !isSelected) {
                    label.setForeground(MUTED);
                }

                if (column == 1 && !isSelected) {

                    if ("INCOME".equals(value)) {
                        label.setForeground(INCOME_GREEN);
                    } else if ("EXPENSE".equals(value)) {
                        label.setForeground(EXPENSE_RED);
                    }

                    label.setFont(new Font("Segoe UI", Font.BOLD, 12));
                }

                return label;
            }
        });

        sorter = new TableRowSorter<>(tableModel);
        transactionTable.setRowSorter(sorter);

        tableScroll = new JScrollPane(transactionTable);
        tableScroll.setBorder(
                BorderFactory.createLineBorder(GRID_GREEN));

        tableScroll.getViewport().setBackground(WHITE);

        tableScroll.setVerticalScrollBarPolicy(
                JScrollPane.VERTICAL_SCROLLBAR_NEVER);

        tableScroll.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        JPanel deletePanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 0, 0));
        deletePanel.setOpaque(false);

        styleButton(deleteButton, CORAL, WHITE);
        deletePanel.add(deleteButton);

        tableCard.add(tableHeader, BorderLayout.NORTH);
        tableCard.add(tableScroll, BorderLayout.CENTER);
        tableCard.add(deletePanel, BorderLayout.SOUTH);

        // BOTTOM SECTION
        JPanel bottom = new JPanel(new GridLayout(1, 2, 15, 0));
        bottom.setOpaque(false);

        JPanel petCard = createCard();
        petCard.setLayout(new BorderLayout(0, 12));
        petCard.setBorder(new EmptyBorder(18, 20, 18, 20));

        JLabel petTitle = createTitle("Mochi's Message");
        petTitle.setFont(new Font("Segoe UI", Font.BOLD, 19));

        petMessage.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        petMessage.setForeground(DARK_GREEN);

        petCard.add(petTitle, BorderLayout.NORTH);
        petCard.add(petMessage, BorderLayout.CENTER);

        JPanel summaryCard = createCard();
        summaryCard.setLayout(new GridLayout(4, 2, 10, 8));
        summaryCard.setBorder(new EmptyBorder(18, 20, 18, 20));

        JLabel summaryTitle = createTitle("This Month");
        summaryTitle.setFont(new Font("Segoe UI", Font.BOLD, 19));

        JLabel incomeText = new JLabel("Income");
        JLabel expenseText = new JLabel("Expense");
        JLabel balanceText = new JLabel("Balance");

        incomeText.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        expenseText.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        balanceText.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        incomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        expenseLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        balanceLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));

        incomeLabel.setForeground(INCOME_GREEN);
        expenseLabel.setForeground(EXPENSE_RED);
        balanceLabel.setForeground(DARK_GREEN);

        summaryCard.add(summaryTitle);
        summaryCard.add(new JLabel(""));
        summaryCard.add(incomeText);
        summaryCard.add(incomeLabel);
        summaryCard.add(expenseText);
        summaryCard.add(expenseLabel);
        summaryCard.add(balanceText);
        summaryCard.add(balanceLabel);

        bottom.add(petCard);
        bottom.add(summaryCard);

        bottom.setPreferredSize(new Dimension(900, 160));
        bottom.setMinimumSize(new Dimension(0, 160));
        bottom.setMaximumSize(new Dimension(Integer.MAX_VALUE, 160));

        // ALIGNMENT
        header.setAlignmentX(Component.LEFT_ALIGNMENT);
        formCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        tableCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        bottom.setAlignmentX(Component.LEFT_ALIGNMENT);

        // ADD ALL CONTENT
        contentPanel.add(header);
        contentPanel.add(Box.createVerticalStrut(18));
        contentPanel.add(formCard);
        contentPanel.add(Box.createVerticalStrut(18));
        contentPanel.add(tableCard);
        contentPanel.add(Box.createVerticalStrut(18));
        contentPanel.add(bottom);

        // MAIN SCROLL
        JScrollPane mainScroll = new JScrollPane(contentPanel);
        mainScroll.setBorder(null);

        mainScroll.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        mainScroll.setVerticalScrollBarPolicy(
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);

        mainScroll.getVerticalScrollBar().setUnitIncrement(18);
        mainScroll.getViewport().setBackground(BG);

        mainScroll.getVerticalScrollBar().setUI(
                new BasicScrollBarUI() {

            @Override
            protected JButton createDecreaseButton(int orientation) {
                return createEmptyButton();
            }

            @Override
            protected JButton createIncreaseButton(int orientation) {
                return createEmptyButton();
            }

            private JButton createEmptyButton() {
                JButton button = new JButton();
                button.setPreferredSize(new Dimension(0, 0));
                button.setMinimumSize(new Dimension(0, 0));
                button.setMaximumSize(new Dimension(0, 0));
                button.setVisible(false);
                return button;
            }
        });

        mainScroll.getVerticalScrollBar().setPreferredSize(
                new Dimension(8, 0));

        add(mainScroll, BorderLayout.CENTER);

        // BUTTON ACTIONS
        addButton.addActionListener(e -> handleAddTransaction());
        saveButton.addActionListener(e -> handleSaveAll());
        deleteButton.addActionListener(e -> handleDelete());

        // SEARCH FUNCTION
        searchField.getDocument().addDocumentListener(
                new DocumentListener() {

            @Override
            public void insertUpdate(DocumentEvent e) {
                searchTransactions();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                searchTransactions();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                searchTransactions();
            }
        });

        refreshList();
    }

    // STYLE DROPDOWN (Type & Category)
    private void styleDropdown(JComboBox<String> box, int maxRows) {

        box.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        box.setForeground(DARK_GREEN);
        box.setBackground(Color.WHITE);
        box.setOpaque(true);
        box.setFocusable(false);
        box.setMaximumRowCount(maxRows);
        box.setPreferredSize(new Dimension(150, 45));

        box.setBorder(
                BorderFactory.createLineBorder(LIGHT_GREEN, 1));

        box.setUI(new BasicComboBoxUI() {

            @Override
            public void paintCurrentValueBackground(
                    Graphics g,
                    Rectangle bounds,
                    boolean hasFocus) {

                g.setColor(Color.WHITE);
                g.fillRect(
                        bounds.x,
                        bounds.y,
                        bounds.width,
                        bounds.height);
            }

            @Override
            protected JButton createArrowButton() {

                JButton arrow = new JButton() {

                    @Override
                    protected void paintComponent(Graphics g) {

                        Graphics2D g2 = (Graphics2D) g.create();

                        g2.setRenderingHint(
                                RenderingHints.KEY_ANTIALIASING,
                                RenderingHints.VALUE_ANTIALIAS_ON);

                        g2.setColor(GREEN);
                        g2.setStroke(new BasicStroke(
                                1.8f,
                                BasicStroke.CAP_ROUND,
                                BasicStroke.JOIN_ROUND));

                        int x = getWidth() / 2;
                        int y = getHeight() / 2;

                        g2.drawLine(x - 4, y - 2, x, y + 2);
                        g2.drawLine(x, y + 2, x + 4, y - 2);

                        g2.dispose();
                    }
                };

                arrow.setPreferredSize(new Dimension(25, 40));
                arrow.setBorder(BorderFactory.createEmptyBorder());
                arrow.setContentAreaFilled(false);
                arrow.setFocusPainted(false);
                arrow.setOpaque(false);
                arrow.setBackground(new Color(0, 0, 0, 0));

                return arrow;
            }
        });

        box.setBackground(Color.WHITE);
        box.setOpaque(true);

        box.setRenderer(new DefaultListCellRenderer() {

            @Override
            public Component getListCellRendererComponent(
                    JList<?> list,
                    Object value,
                    int index,
                    boolean isSelected,
                    boolean cellHasFocus) {

                JLabel label = (JLabel)
                        super.getListCellRendererComponent(
                                list,
                                value,
                                index,
                                isSelected,
                                cellHasFocus);

                label.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                label.setOpaque(true);
                label.setForeground(DARK_GREEN);
                label.setBorder(new EmptyBorder(8, 10, 8, 10));

                if (isSelected && index >= 0) {
                    label.setBackground(LIGHT_GREEN);
                } else {
                    label.setBackground(Color.WHITE);
                }

                return label;
            }
        });
    }

    // CREATE CARD
    private JPanel createCard() {

        JPanel panel = new JPanel();
        panel.setBackground(WHITE);

        panel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(LIGHT_GREEN),
                        new EmptyBorder(5, 5, 5, 5)));

        return panel;
    }

    // CREATE TITLE
    private JLabel createTitle(String text) {

        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 18));
        label.setForeground(DARK_GREEN);

        return label;
    }

    // CREATE FORM LABEL
    private JLabel createFormLabel(String text) {

        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        label.setForeground(DARK_GREEN);

        return label;
    }

    // STYLE INPUTS
    private void styleInput(JComponent input) {

        input.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        input.setPreferredSize(new Dimension(150, 45));

        if (input instanceof JTextField) {

            ((JTextField) input).setBorder(
                    BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(LIGHT_GREEN),
                            new EmptyBorder(8, 12, 8, 12)));
        }
    }

    // STYLE BUTTONS
    private void styleButton(JButton button, Color bg, Color fg) {

        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBackground(bg);
        button.setForeground(fg);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(12, 22, 12, 22));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    // ADD TRANSACTION
    private void handleAddTransaction() {

        String type = (String) typeBox.getSelectedItem();
        String date = dateField.getText().trim();
        String category = (String) categoryBox.getSelectedItem();
        String amount = amountField.getText().trim();
        String note = noteField.getText().trim();

        try {

            manager.tryAddTransactionFromStrings(
                    type, date, category, amount, note, userId);

        } catch (InvalidInputException ex) {

            MintDialog.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Invalid Input",
                    MintDialog.WARNING_MESSAGE);

            return;
        }

        boolean overBudget = false;
        String budgetMessage = null;

        if ("EXPENSE".equals(type)) {

            try {
                checkUserBudgetExceeded(category);

            } catch (BudgetExceededException ex) {

                overBudget = true;
                budgetMessage = ex.getMessage();
            }
        }

        refreshList();
        noteField.setText("");

        String petText = reactPet(type, date, overBudget, category);
        petMessage.setText(petText);

        if (overBudget) {

            MintDialog.showMessageDialog(
                    this,
                    budgetMessage + "\n\n" + petText,
                    "Budget Exceeded",
                    MintDialog.WARNING_MESSAGE);
        }
    }

    // SEARCH TRANSACTIONS
    private void searchTransactions() {

        String keyword = searchField.getText().trim();

        if (keyword.equals("Search by category or note...")) {
            keyword = "";
        }

        if (keyword.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(
                    RowFilter.regexFilter(
                            "(?i)" +
                            java.util.regex.Pattern.quote(keyword),
                            3, 5));
        }
    }

    // DELETE TRANSACTION
    private void handleDelete() {

        int selectedRow = transactionTable.getSelectedRow();

        if (selectedRow == -1) {

            MintDialog.showMessageDialog(
                    this,
                    "Please select a transaction first.",
                    "No Selection",
                    MintDialog.INFORMATION_MESSAGE);

            return;
        }

        int modelRow =
                transactionTable.convertRowIndexToModel(selectedRow);

        Transaction selectedTransaction =
                displayedTransactions[modelRow];

        int confirm = MintDialog.showConfirmDialog(
                this,
                "Are you sure you want to delete this transaction?",
                "Confirm Delete",
                MintDialog.YES_NO_OPTION);

        if (confirm != MintDialog.YES_OPTION) {
            return;
        }

        Transaction[] allTransactions = manager.getAllTransactions();

        for (int i = 0; i < allTransactions.length; i++) {

            if (allTransactions[i] == selectedTransaction) {

                try {
                    manager.removeTransactionByIndex(i);
                } catch (InvalidInputException ex) {
                    MintDialog.showMessageDialog(this, ex.getMessage());
                }

                break;
            }
        }

        refreshList();

        petMessage.setText(
                "<html>Transaction removed! "
                + "Keep your records updated! 💚</html>");
    }

    // CHECK BUDGET
    private void checkUserBudgetExceeded(String category)
            throws BudgetExceededException {

        if (manager == null || category == null || category.isEmpty()) {
            return;
        }

        Budget[] budgets = manager.getBudgetsByUser(userId);

        for (int i = 0; i < budgets.length; i++) {

            if (budgets[i].getCategory().equalsIgnoreCase(category)) {
                budgets[i].checkBudgetExceeded();
            }
        }
    }

    // PET INTERACTION
    public void setPetCoordinator(PetCoordinator coordinator) {
        this.coordinator = coordinator;
    }

    // Get Mochi's message based on budget usage
    private String getBudgetMessage(String category) {

        Budget[] budgets = manager.getBudgetsByUser(userId);

        for (int i = 0; i < budgets.length; i++) {

            if (budgets[i].getCategory().equalsIgnoreCase(category)) {

                double percentage = budgets[i].getUsagePercentage();

                if (percentage >= 100) {
                    return "Oops! You've reached your budget limit! "
                            + "Be careful with your spending!";
                } else if (percentage >= 80) {
                    return "Careful! You're getting close to your budget!";
                } else if (percentage >= 50) {
                    return "You're halfway there! Watch your spending!";
                } else {
                    return "You're doing great! Keep it up!";
                }
            }
        }

        return "Remember to set a budget for this category!";
    }

    // Update Mochi's message after a transaction
    private String reactPet(String type, String date,
            boolean overBudget, String category) {

        String friendlyMessage;

        if ("EXPENSE".equals(type)) {
            friendlyMessage = getBudgetMessage(category);
        } else {
            friendlyMessage = "Yay! You received some money! "
                    + "Keep saving!";
        }

        if (coordinator == null) {
            return friendlyMessage;
        }

        String healthMessage;

        if ("EXPENSE".equals(type)) {
            healthMessage = coordinator.afterExpense(userId, overBudget);
        } else {
            healthMessage = coordinator.afterLoggedToday(userId, date);
        }

        return "<html><div style='width:320px;'>"
                + friendlyMessage
                + "<br><br><font color='#849489' size='3'>"
                + healthMessage
                + "</font></div></html>";
    }

    // SAVE DATA
    private void handleSaveAll() {

        if (manager != null) {

            manager.saveAll();

            MintDialog.showMessageDialog(
                    this,
                    "Saved all data to data/ folder.",
                    "Saved",
                    MintDialog.INFORMATION_MESSAGE);
        }
    }

    // UPDATE TABLE HEIGHT
    private void updateTableHeight() {

        if (tableScroll == null || tableCard == null) {
            return;
        }

        int visibleRows = Math.max(5, tableModel.getRowCount());
        int scrollHeight = (visibleRows * 45) + 45;

        tableScroll.setPreferredSize(
                new Dimension(0, scrollHeight));

        int cardHeight = scrollHeight + 125;

        tableCard.setPreferredSize(new Dimension(900, cardHeight));
        tableCard.setMinimumSize(new Dimension(0, cardHeight));
        tableCard.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, cardHeight));

        tableCard.revalidate();

        if (contentPanel != null) {
            contentPanel.revalidate();
            contentPanel.repaint();
        }
    }

    // REFRESH TABLE
    public void refreshList() {

        if (manager == null || tableModel == null) {
            return;
        }

        tableModel.setRowCount(0);

        displayedTransactions =
                manager.getTransactionsByUser(userId);

        for (int i = 0; i < displayedTransactions.length; i++) {

            Transaction tx = displayedTransactions[i];

            String type =
                    tx instanceof Income ? "INCOME" : "EXPENSE";

            tableModel.addRow(new Object[]{
                i + 1,
                type,
                tx.getDate(),
                tx.getCategory(),
                String.format("%.2f", tx.getAmount()),
                tx.getNote()
            });
        }

        updateTableHeight();
        updateMonthlySummary();
    }

    // MONTHLY SUMMARY
    private void updateMonthlySummary() {

        double income = 0;
        double expense = 0;

        String currentMonth =
                new SimpleDateFormat("yyyy-MM").format(new Date());

        Transaction[] transactions =
                manager.getTransactionsByUser(userId);

        for (int i = 0; i < transactions.length; i++) {

            Transaction tx = transactions[i];

            if (tx.getDate().startsWith(currentMonth)) {

                if (tx instanceof Income) {
                    income += tx.getAmount();
                } else if (tx instanceof Expense) {
                    expense += tx.getAmount();
                }
            }
        }

        incomeLabel.setText(String.format("RM %.2f", income));
        expenseLabel.setText(String.format("RM %.2f", expense));
        balanceLabel.setText(String.format("RM %.2f", income - expense));
    }
}