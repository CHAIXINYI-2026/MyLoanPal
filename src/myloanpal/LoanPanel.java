package myloanpal;

import java.awt.*;
import java.time.LocalDate;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicScrollBarUI;

public class LoanPanel extends JPanel {

    private LoanManager loanManager;
    private PaymentManager paymentManager;
    private String userId;

    private JPanel loansContainer;

    private JLabel totalLoansValue;
    private JLabel monthlyTotalValue;
    private JLabel outstandingValue;

    // =========================
    // MINT GREEN THEME PALETTE
    // =========================
    private final Color OUTER_BG = new Color(238, 246, 238);
    private final Color CONTAINER_BG = new Color(244, 249, 244);
    private final Color CARD_WHITE = Color.WHITE;
    private final Color ACTION_TILE_BG = new Color(236, 244, 237);
    private final Color ACTION_TILE_HOVER = new Color(224, 237, 226);
    private final Color MINT_DARK = new Color(84, 126, 97);
    private final Color MINT_PALE = new Color(231, 243, 233);
    private final Color STATUS_TEXT = new Color(46, 133, 78);
    private final Color TEXT_DARK = new Color(42, 58, 48);
    private final Color TEXT_MUTED = new Color(122, 138, 128);
    private final Color BORDER_LIGHT = new Color(220, 232, 222);

    // =========================
    // CONSTRUCTOR
    // =========================
    public LoanPanel(
            LoanManager loanManager,
            PaymentManager paymentManager,
            String userId) {

        this.loanManager = loanManager;
        this.paymentManager = paymentManager;
        this.userId = userId;

        setLayout(new BorderLayout());
        setBackground(OUTER_BG);
        setBorder(new EmptyBorder(14, 18, 14, 18));

        // Main scrollable content panel
        JPanel mainPanel = new ScrollablePanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(CONTAINER_BG);
        mainPanel.setBorder(new EmptyBorder(22, 24, 26, 24));

        // 1. HEADER ("My Loans ♡" + Subtitle)
        JPanel header = createPlainPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel title = new JLabel("My Loans ♡");
        title.setFont(new Font("SansSerif", Font.BOLD, 25));
        title.setForeground(TEXT_DARK);

        JLabel subtitle = new JLabel("Manage your loans and repayments");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setForeground(TEXT_MUTED);

        header.add(title);
        header.add(Box.createVerticalStrut(5));
        header.add(subtitle);

        mainPanel.add(header);
        mainPanel.add(Box.createVerticalStrut(18));

        // 2. TOP 3 SUMMARY STAT CARDS
        JPanel statsPanel = createPlainPanel();
        statsPanel.setLayout(new GridLayout(1, 3, 14, 0));
        statsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        statsPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 135));

        totalLoansValue = new JLabel("0");
        monthlyTotalValue = new JLabel("RM0");
        outstandingValue = new JLabel("RM0");

        statsPanel.add(createStatCard(IconType.WALLET, "Total Loans", totalLoansValue));
        statsPanel.add(createStatCard(IconType.CALENDAR, "Monthly", monthlyTotalValue));
        statsPanel.add(createStatCard(IconType.CARD, "Outstanding", outstandingValue));

        mainPanel.add(statsPanel);
        mainPanel.add(Box.createVerticalStrut(18));

        // 3. LOAN ACCOUNTS CONTAINER
        loansContainer = createPlainPanel();
        loansContainer.setLayout(new BoxLayout(loansContainer, BoxLayout.Y_AXIS));
        loansContainer.setAlignmentX(Component.LEFT_ALIGNMENT);

        mainPanel.add(loansContainer);
        mainPanel.add(Box.createVerticalStrut(10));

        // 4. QUICK ACTIONS HEADING
        JLabel actionHeading = new JLabel("Quick Actions");
        actionHeading.setFont(new Font("SansSerif", Font.BOLD, 17));
        actionHeading.setForeground(TEXT_DARK);
        actionHeading.setAlignmentX(Component.LEFT_ALIGNMENT);

        mainPanel.add(actionHeading);
        mainPanel.add(Box.createVerticalStrut(12));

        // 5. QUICK ACTION BUTTONS (3x3 Mint Tiles)
        JPanel actionPanel = createPlainPanel();
        actionPanel.setLayout(new GridLayout(3, 3, 14, 14));
        actionPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        actionPanel.setPreferredSize(new Dimension(800, 275));
        actionPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 275));

        actionPanel.add(createActionTile(IconType.ADD, "Add Loan", this::addLoan));
        actionPanel.add(createActionTile(IconType.WALLET, "Repayment", this::makeRepayment));
        actionPanel.add(createActionTile(IconType.CALCULATOR, "Calculator", this::loanCalculator));

        actionPanel.add(createActionTile(IconType.CALENDAR, "Schedule", this::showSchedule));
        actionPanel.add(createActionTile(IconType.HISTORY, "History", this::showPaymentHistory));
        actionPanel.add(createActionTile(IconType.SUMMARY, "Summary", this::showLoanSummary));

        actionPanel.add(createActionTile(IconType.EDIT, "Edit", this::editLoan));
        actionPanel.add(createActionTile(IconType.DELETE, "Delete", this::deleteLoan));
        actionPanel.add(createActionTile(IconType.REFRESH, "Refresh", this::refreshLoans));

        mainPanel.add(actionPanel);

        // Wrap mainPanel inside a soft rounded container card
        RoundedPanel outerFrame = new RoundedPanel(CONTAINER_BG, BORDER_LIGHT, 20);
        outerFrame.setLayout(new BorderLayout());

        JScrollPane scrollPane = new JScrollPane(mainPanel) {
            @Override
            public void setBorder(Border border) {
                super.setBorder(null);
            }
        };
        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.getVerticalScrollBar().setUnitIncrement(18);
        scrollPane.getViewport().setScrollMode(JViewport.SIMPLE_SCROLL_MODE);
        styleScrollBar(scrollPane);

        outerFrame.add(scrollPane, BorderLayout.CENTER);
        add(outerFrame, BorderLayout.CENTER);

        refreshLoans();
        SwingUtilities.invokeLater(() -> scrollPane.getVerticalScrollBar().setValue(0));
    }

    @Override
    public void setBorder(Border border) {
        if (border instanceof EmptyBorder) {
            super.setBorder(border);
        }
    }

    private JPanel createPlainPanel() {
        JPanel p = new JPanel() {
            @Override
            public void setBorder(Border border) {
                if (border instanceof EmptyBorder) {
                    super.setBorder(border);
                }
            }
        };
        p.setOpaque(false);
        return p;
    }

    // =========================
    // TOP STAT CARD
    // =========================
    private JPanel createStatCard(IconType iconType, String heading, JLabel valueLabel) {
        RoundedPanel card = new RoundedPanel(CARD_WHITE, BORDER_LIGHT, 16);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(16, 18, 16, 18));

        VectorIcon icon = new VectorIcon(iconType, MINT_DARK, 18);
        icon.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel name = new JLabel(heading);
        name.setFont(new Font("SansSerif", Font.PLAIN, 12));
        name.setForeground(TEXT_MUTED);
        name.setAlignmentX(Component.LEFT_ALIGNMENT);

        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 21));
        valueLabel.setForeground(TEXT_DARK);
        valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(icon);
        card.add(Box.createVerticalStrut(10));
        card.add(name);
        card.add(Box.createVerticalStrut(4));
        card.add(valueLabel);

        return card;
    }

    // =========================
    // QUICK ACTION TILE BUTTON (带悬停深色边框 + 右侧小箭头)
    // =========================
    private JButton createActionTile(IconType iconType, String labelText, Runnable action) {
        JButton button = new JButton() {
            private boolean hovered = false;

            {
                addMouseListener(new java.awt.event.MouseAdapter() {
                    @Override
                    public void mouseEntered(java.awt.event.MouseEvent e) {
                        hovered = true;
                        repaint();
                    }

                    @Override
                    public void mouseExited(java.awt.event.MouseEvent e) {
                        hovered = false;
                        repaint();
                    }
                });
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

                int w = getWidth();
                int h = getHeight();

                // 1. 填充背景色（悬停时加深薄荷绿）
                g2.setColor(hovered ? new Color(216, 233, 220) : ACTION_TILE_BG);
                g2.fillRoundRect(1, 1, w - 2, h - 2, 16, 16);

                // 2. 绘制边框（悬停时变为深薄荷绿实线边框）
                g2.setColor(hovered ? MINT_DARK : BORDER_LIGHT);
                g2.setStroke(new BasicStroke(hovered ? 1.6f : 1.0f));
                g2.drawRoundRect(1, 1, w - 2, h - 2, 16, 16);

                // 3. 右侧添加小箭头指示器（悬停时颜色加深并向右微移 2px）
                int arrowX = w - (hovered ? 16 : 18);
                int arrowY = h / 2;
                g2.setColor(hovered ? MINT_DARK : TEXT_MUTED);
                g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(arrowX - 4, arrowY - 4, arrowX, arrowY);
                g2.drawLine(arrowX, arrowY, arrowX - 4, arrowY + 4);

                g2.dispose();
                super.paintComponent(g);
            }
        };

        button.setLayout(new BoxLayout(button, BoxLayout.Y_AXIS));
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setRolloverEnabled(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(new EmptyBorder(14, 14, 14, 24));

        VectorIcon icon = new VectorIcon(iconType, MINT_DARK, 20);
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel nameLabel = new JLabel(labelText);
        nameLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        nameLabel.setForeground(TEXT_DARK);
        nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        button.add(Box.createVerticalGlue());
        button.add(icon);
        button.add(Box.createVerticalStrut(8));
        button.add(nameLabel);
        button.add(Box.createVerticalGlue());

        button.addActionListener(e -> action.run());
        return button;
    }
    // =========================
    // REFRESH LOANS
    // =========================
    public void refreshLoans() {
        loansContainer.removeAll();

        int count = 0;
        double totalOutstanding = 0;
        double totalMonthly = 0;

        for (int i = 0; i < loanManager.getCount(); i++) {
            Loan loan = loanManager.get(i);
            if (loan.getUserId().equals(userId)) {
                count++;
                totalOutstanding += loan.getBalance();
                if (loan.getBalance() > 0) {
                    totalMonthly += loan.calculateMonthlyPayment();
                }

                boolean isFirst = (count == 1);
                loansContainer.add(createLoanCard(loan, isFirst));
                loansContainer.add(Box.createVerticalStrut(12));
            }
        }

        totalLoansValue.setText(String.valueOf(count));
        monthlyTotalValue.setText(formatCompactRM(totalMonthly));
        outstandingValue.setText(formatCompactRM(totalOutstanding));

        if (count == 0) {
            RoundedPanel emptyCard = new RoundedPanel(CARD_WHITE, BORDER_LIGHT, 16);
            emptyCard.setLayout(new GridBagLayout());
            emptyCard.setAlignmentX(Component.LEFT_ALIGNMENT);
            emptyCard.setPreferredSize(new Dimension(700, 120));
            emptyCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));

            JLabel empty = new JLabel("No loans yet. Click 'Add Loan' below to get started!");
            empty.setFont(new Font("SansSerif", Font.PLAIN, 13));
            empty.setForeground(TEXT_MUTED);

            emptyCard.add(empty);
            loansContainer.add(emptyCard);
            loansContainer.add(Box.createVerticalStrut(12));
        }

        loansContainer.revalidate();
        loansContainer.repaint();
    }

    private String formatCompactRM(double amount) {
        if (Math.abs(amount - Math.round(amount)) < 0.01) {
            return String.format("RM%,d", Math.round(amount));
        }
        return String.format("RM%,.2f", amount);
    }

    private String formatLoanDisplayName(String rawType) {
        if (rawType == null) {
            return "";
        }
        return rawType.replaceAll("([a-z])([A-Z])", "$1 $2");
    }

    // =========================
    // INDIVIDUAL LOAN CARD
    // =========================
    private JPanel createLoanCard(Loan loan, boolean showSectionHeader) {
        RoundedPanel card = new RoundedPanel(CARD_WHITE, BORDER_LIGHT, 16);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(18, 20, 20, 20));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        if (showSectionHeader) {
            JLabel sectionHeader = new JLabel("Loan Details");
            sectionHeader.setFont(new Font("SansSerif", Font.BOLD, 16));
            sectionHeader.setForeground(TEXT_DARK);
            sectionHeader.setAlignmentX(Component.LEFT_ALIGNMENT);
            card.add(sectionHeader);
            card.add(Box.createVerticalStrut(12));
        }

        // Top Row: Loan Type + Active Pill Badge
        JPanel top = createPlainPanel();
        top.setLayout(new BorderLayout());
        top.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel type = new JLabel(formatLoanDisplayName(loan.getLoanType()));
        type.setFont(new Font("SansSerif", Font.BOLD, 15));
        type.setForeground(TEXT_DARK);

        boolean paidOff = loan.getBalance() <= 0;
        JLabel status = new JLabel(paidOff ? "Paid" : "Active") {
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
                g2.setColor(MINT_PALE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        status.setFont(new Font("SansSerif", Font.BOLD, 11));
        status.setForeground(STATUS_TEXT);
        status.setOpaque(false);
        status.setBorder(new EmptyBorder(4, 12, 4, 12));

        top.add(type, BorderLayout.WEST);
        top.add(status, BorderLayout.EAST);

        // Loan ID line
        JLabel idLabel = new JLabel("Loan ID: " + loan.getLoanId());
        idLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        idLabel.setForeground(TEXT_MUTED);
        idLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Large Remaining Balance
        JLabel balance = new JLabel(String.format("RM %,.2f", loan.getBalance()));
        balance.setFont(new Font("SansSerif", Font.BOLD, 24));
        balance.setForeground(MINT_DARK);
        balance.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Subtitle below balance
        JLabel remainingHint = new JLabel("Remaining balance");
        remainingHint.setFont(new Font("SansSerif", Font.PLAIN, 12));
        remainingHint.setForeground(TEXT_MUTED);
        remainingHint.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Progress calculation
        double principal = loan.getPrincipal();
        double paid = Math.max(0, principal - loan.getBalance());
        int progress = (principal > 0) ? (int) Math.round((paid / principal) * 100) : 0;
        progress = Math.max(0, Math.min(100, progress));

        // Custom Rounded Progress Bar
        RoundedProgressBar progressBar = new RoundedProgressBar(progress, MINT_DARK, MINT_PALE);
        progressBar.setAlignmentX(Component.LEFT_ALIGNMENT);
        progressBar.setPreferredSize(new Dimension(100, 8));
        progressBar.setMinimumSize(new Dimension(100, 8));
        progressBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 8));

        // Bottom Footer Row: "35% paid" (left) and "Monthly RM 250" (right)
        JPanel bottomRow = createPlainPanel();
        bottomRow.setLayout(new BorderLayout());
        bottomRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel paidLabel = new JLabel(progress + "% paid");
        paidLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        paidLabel.setForeground(TEXT_MUTED);

        JLabel monthlyLabel = new JLabel("Monthly " + formatCompactRM(loan.calculateMonthlyPayment()));
        monthlyLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        monthlyLabel.setForeground(TEXT_MUTED);

        bottomRow.add(paidLabel, BorderLayout.WEST);
        bottomRow.add(monthlyLabel, BorderLayout.EAST);

        card.add(top);
        card.add(Box.createVerticalStrut(4));
        card.add(idLabel);
        card.add(Box.createVerticalStrut(10));
        card.add(balance);
        card.add(Box.createVerticalStrut(2));
        card.add(remainingHint);
        card.add(Box.createVerticalStrut(10));
        card.add(progressBar);
        card.add(Box.createVerticalStrut(10));
        card.add(bottomRow);

        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, card.getPreferredSize().height + 10));

        return card;
    }

    // =========================
    // DIALOG FORM STYLING HELPERS
    // =========================
    private JPanel createStyledFormPanel(int rows, int cols) {
        JPanel form = new JPanel(new GridLayout(rows, cols, 12, 10)) {
            @Override
            public void setBorder(Border border) {
                if (border instanceof EmptyBorder) {
                    super.setBorder(border);
                }
            }
        };
        form.setOpaque(false);
        form.setBorder(new EmptyBorder(4, 4, 4, 4));
        return form;
    }

    private JLabel createFormLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(TEXT_DARK);
        return lbl;
    }

    private JTextField createDialogTextField(String initialValue) {
        JTextField tf = new JTextField(initialValue);
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tf.setForeground(TEXT_DARK);
        tf.setBackground(new Color(246, 250, 247));
        tf.setCaretColor(MINT_DARK);
        tf.setPreferredSize(new Dimension(170, 34));
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_LIGHT, 1),
                new EmptyBorder(4, 10, 4, 10)));
        return tf;
    }

    private JComboBox<String> createDialogComboBox(String[] items) {
        JComboBox<String> box = new JComboBox<>(items);
        box.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        box.setForeground(TEXT_DARK);
        box.setBackground(new Color(246, 250, 247));
        box.setPreferredSize(new Dimension(190, 34));
        box.setBorder(BorderFactory.createLineBorder(BORDER_LIGHT, 1));
        return box;
    }

    private JScrollPane createDialogScrollArea(JTextArea area) {
        area.setEditable(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 12));
        area.setForeground(TEXT_DARK);
        area.setBackground(new Color(246, 250, 247));
        area.setBorder(new EmptyBorder(10, 12, 10, 12));
        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER_LIGHT, 1));
        scroll.getViewport().setBackground(new Color(246, 250, 247));
        styleScrollBar(scroll);
        return scroll;
    }

    // =========================
    // ADD LOAN
    // =========================
    private void addLoan() {
        String[] types = {"Education Loan", "Car Loan", "Credit Card Debt"};
        JComboBox<String> typeBox = createDialogComboBox(types);
        JTextField amountField = createDialogTextField("");
        JTextField rateField = createDialogTextField("");
        JTextField monthsField = createDialogTextField("");

        JPanel form = createStyledFormPanel(4, 2);
        form.add(createFormLabel("Loan Type:"));
        form.add(typeBox);
        form.add(createFormLabel("Loan Amount (RM):"));
        form.add(amountField);
        form.add(createFormLabel("Annual Interest Rate (%):"));
        form.add(rateField);
        form.add(createFormLabel("Duration (Months):"));
        form.add(monthsField);

        int result = MintDialog.showCustomConfirmDialog(
                this, form, "Add New Loan", MintDialog.OK_CANCEL_OPTION);

        if (result != MintDialog.OK_OPTION) {
            return;
        }

        try {
            double amount = Double.parseDouble(amountField.getText().trim());
            double rate = Double.parseDouble(rateField.getText().trim());
            int months = Integer.parseInt(monthsField.getText().trim());

            if (amount <= 0 || rate < 0 || months <= 0) {
                MintDialog.showMessageDialog(
                        this,
                        "Amount and duration must be positive. Rate cannot be negative.",
                        "Invalid Input",
                        MintDialog.WARNING_MESSAGE);
                return;
            }

            String loanId = generateLoanId();
            String selectedType = (String) typeBox.getSelectedItem();
            Loan loan;

            if ("Education Loan".equals(selectedType)) {
                loan = new EducationLoan(loanId, userId, amount, rate, months, amount);
            } else if ("Car Loan".equals(selectedType)) {
                loan = new CarLoan(loanId, userId, amount, rate, months, amount);
            } else {
                loan = new CreditCardDebt(loanId, userId, amount, rate, months, amount);
            }

            if (loanManager.add(loan)) {
                loanManager.save();
                refreshLoans();
                MintDialog.showMessageDialog(
                        this,
                        "Loan added successfully!\nLoan ID: " + loanId,
                        "Loan Added",
                        MintDialog.INFORMATION_MESSAGE);
            } else {
                MintDialog.showMessageDialog(this, "Loan list is full.", "Limit Reached", MintDialog.WARNING_MESSAGE);
            }
        } catch (NumberFormatException e) {
            MintDialog.showMessageDialog(this, "Please enter valid numbers.", "Invalid Input", MintDialog.WARNING_MESSAGE);
        }
    }

    private String generateLoanId() {
        int maxId = 0;
        for (int i = 0; i < loanManager.getCount(); i++) {
            String id = loanManager.get(i).getLoanId();
            try {
                if (id.startsWith("L")) {
                    int number = Integer.parseInt(id.substring(1));
                    if (number > maxId) {
                        maxId = number;
                    }
                }
            } catch (NumberFormatException e) {
                // Ignore invalid IDs
            }
        }
        return String.format("L%02d", maxId + 1);
    }

    // =========================
    // REPAYMENT SCHEDULE
    // =========================
    private void showSchedule() {
        Loan[] userLoans = new Loan[loanManager.getCount()];
        String[] options = new String[loanManager.getCount()];
        int count = 0;

        for (int i = 0; i < loanManager.getCount(); i++) {
            Loan loan = loanManager.get(i);
            if (loan.getUserId().equals(userId)) {
                userLoans[count] = loan;
                options[count] = loan.getLoanId() + " - " + formatLoanDisplayName(loan.getLoanType());
                count++;
            }
        }

        if (count == 0) {
            MintDialog.showMessageDialog(this, "No loans available.", "No Loans", MintDialog.WARNING_MESSAGE);
            return;
        }

        String[] choices = new String[count];
        System.arraycopy(options, 0, choices, 0, count);

        JComboBox<String> loanBox = createDialogComboBox(choices);
        JPanel selectPanel = createStyledFormPanel(1, 2);
        selectPanel.add(createFormLabel("Select Loan:"));
        selectPanel.add(loanBox);

        int result = MintDialog.showCustomConfirmDialog(
                this, selectPanel, "Repayment Schedule", MintDialog.OK_CANCEL_OPTION);

        if (result != MintDialog.OK_OPTION) {
            return;
        }

        Loan loan = userLoans[loanBox.getSelectedIndex()];
        int months = loan.getMonths();

        if (months <= 0 || months > 1200) {
            MintDialog.showMessageDialog(this, "Invalid loan duration.", "Error", MintDialog.WARNING_MESSAGE);
            return;
        }

        RepaymentSchedule schedule = new RepaymentSchedule(months);
        double balance = loan.getPrincipal();
        double rate = loan.getAnnualRate() / 100.0 / 12.0;
        double monthlyPayment = loan.calculateMonthlyPayment();

        for (int i = 1; i <= months; i++) {
            double interest = balance * rate;
            double payment = Math.min(monthlyPayment, balance + interest);
            double principalPart = payment - interest;
            balance = Math.max(0, balance - principalPart);
            schedule.addRow(i, payment, interest, principalPart, balance);
        }

        JTextArea area = new JTextArea(16, 62);
        area.append("Loan ID: " + loan.getLoanId() + " (" + formatLoanDisplayName(loan.getLoanType()) + ")\n\n");
        area.append(String.format("%-8s %-12s %-12s %-12s %-12s%n",
                "Month", "Payment", "Interest", "Principal", "Balance"));
        area.append("------------------------------------------------------------\n");

        for (int i = 0; i < schedule.getCount(); i++) {
            area.append(String.format("%-8d RM%-10.2f RM%-10.2f RM%-10.2f RM%-10.2f%n",
                    schedule.getMonth(i),
                    schedule.getPayment(i),
                    schedule.getInterest(i),
                    schedule.getPrincipal(i),
                    schedule.getBalance(i)));
        }

        MintDialog.showCustomMessageDialog(
                this, createDialogScrollArea(area), "Repayment Schedule - " + loan.getLoanId());
    }

    // =========================
    // MAKE REPAYMENT
    // =========================
    private void makeRepayment() {
        Loan[] userLoans = new Loan[loanManager.getCount()];
        String[] options = new String[loanManager.getCount()];
        int count = 0;

        for (int i = 0; i < loanManager.getCount(); i++) {
            Loan loan = loanManager.get(i);
            if (loan.getUserId().equals(userId) && loan.getBalance() > 0) {
                userLoans[count] = loan;
                options[count] = loan.getLoanId() + " - RM " + String.format("%.2f", loan.getBalance());
                count++;
            }
        }

        if (count == 0) {
            MintDialog.showMessageDialog(this, "No unpaid loans found.", "All Paid", MintDialog.INFORMATION_MESSAGE);
            return;
        }

        String[] choices = new String[count];
        System.arraycopy(options, 0, choices, 0, count);

        JComboBox<String> loanBox = createDialogComboBox(choices);
        JTextField amountField = createDialogTextField("");

        JPanel form = createStyledFormPanel(2, 2);
        form.add(createFormLabel("Select Loan:"));
        form.add(loanBox);
        form.add(createFormLabel("Repayment Amount (RM):"));
        form.add(amountField);

        int result = MintDialog.showCustomConfirmDialog(
                this, form, "Make Repayment", MintDialog.OK_CANCEL_OPTION);

        if (result != MintDialog.OK_OPTION) {
            return;
        }

        Loan loan = userLoans[loanBox.getSelectedIndex()];
        try {
            double amount = Double.parseDouble(amountField.getText().trim());
            if (amount <= 0 || amount > loan.getBalance()) {
                MintDialog.showMessageDialog(
                        this,
                        "Please enter an amount between RM 0.01 and RM " + String.format("%.2f", loan.getBalance()) + ".",
                        "Invalid Amount",
                        MintDialog.WARNING_MESSAGE);
                return;
            }

            double newBalance = loan.getBalance() - amount;
            if (newBalance < 0.01) {
                newBalance = 0;
            }

            String date = LocalDate.now().toString();
            Payment payment = new Payment(loan.getLoanId(), date, amount, "ONTIME");

            if (paymentManager.add(payment)) {
                loan.setBalance(newBalance);
                paymentManager.save();
                loanManager.save();
                refreshLoans();

                MintDialog.showMessageDialog(
                        this,
                        "Repayment successful!\nPaid: RM " + String.format("%.2f", amount)
                        + "\nRemaining Balance: RM " + String.format("%.2f", newBalance),
                        "Payment Recorded",
                        MintDialog.INFORMATION_MESSAGE);
            } else {
                MintDialog.showMessageDialog(this, "Payment list is full.", "Limit Reached", MintDialog.WARNING_MESSAGE);
            }
        } catch (NumberFormatException e) {
            MintDialog.showMessageDialog(this, "Please enter a valid number.", "Invalid Input", MintDialog.WARNING_MESSAGE);
        }
    }

    // =========================
    // PAYMENT HISTORY
    // =========================
    private void showPaymentHistory() {
        JTextArea area = new JTextArea(15, 52);
        area.append(String.format("%-15s %-12s %-15s %-10s%n",
                "Date", "Loan ID", "Amount (RM)", "Status"));
        area.append("----------------------------------------------------------\n");

        int count = 0;
        for (int i = 0; i < paymentManager.getCount(); i++) {
            Payment payment = paymentManager.get(i);
            Loan loan = loanManager.findById(payment.getLoanId());
            if (loan != null && loan.getUserId().equals(userId)) {
                area.append(String.format("%-15s %-12s %-15.2f %-10s%n",
                        payment.getDate(),
                        payment.getLoanId(),
                        payment.getAmount(),
                        payment.getStatus()));
                count++;
            }
        }

        if (count == 0) {
            MintDialog.showMessageDialog(this, "No payment history found.", "Payment History", MintDialog.INFORMATION_MESSAGE);
            return;
        }

        MintDialog.showCustomMessageDialog(this, createDialogScrollArea(area), "Payment History");
    }

    // =========================
    // LOAN SUMMARY
    // =========================
    private void showLoanSummary() {
        int totalLoans = 0;
        double totalPrincipal = 0;
        double totalPaid = 0;
        double totalOutstanding = 0;

        for (int i = 0; i < loanManager.getCount(); i++) {
            Loan loan = loanManager.get(i);
            if (loan.getUserId().equals(userId)) {
                totalLoans++;
                totalPrincipal += loan.getPrincipal();
                totalOutstanding += loan.getBalance();
            }
        }

        for (int i = 0; i < paymentManager.getCount(); i++) {
            Payment payment = paymentManager.get(i);
            Loan loan = loanManager.findById(payment.getLoanId());
            if (loan != null && loan.getUserId().equals(userId)) {
                totalPaid += payment.getAmount();
            }
        }

        String summary = "Total Loans: " + totalLoans + "\n"
                + "Total Principal: RM " + String.format("%,.2f", totalPrincipal) + "\n"
                + "Total Paid: RM " + String.format("%,.2f", totalPaid) + "\n"
                + "Total Outstanding: RM " + String.format("%,.2f", totalOutstanding);

        MintDialog.showMessageDialog(this, summary, "Loan Summary", MintDialog.INFORMATION_MESSAGE);
    }

    // =========================
    // EDIT LOAN
    // =========================
    private void editLoan() {
        Loan[] myLoans = new Loan[loanManager.getCount()];
        int count = 0;

        for (int i = 0; i < loanManager.getCount(); i++) {
            Loan loan = loanManager.get(i);
            if (loan.getUserId().equals(userId)) {
                myLoans[count] = loan;
                count++;
            }
        }

        if (count == 0) {
            MintDialog.showMessageDialog(this, "No loans found.", "No Loans", MintDialog.WARNING_MESSAGE);
            return;
        }

        String[] loanOptions = new String[count];
        for (int i = 0; i < count; i++) {
            loanOptions[i] = myLoans[i].getLoanId() + " - " + formatLoanDisplayName(myLoans[i].getLoanType());
        }

        JComboBox<String> loanBox = createDialogComboBox(loanOptions);
        JTextField rateField = createDialogTextField(String.valueOf(myLoans[0].getAnnualRate()));
        JTextField monthsField = createDialogTextField(String.valueOf(myLoans[0].getMonths()));

        loanBox.addActionListener(e -> {
            Loan picked = myLoans[loanBox.getSelectedIndex()];
            rateField.setText(String.valueOf(picked.getAnnualRate()));
            monthsField.setText(String.valueOf(picked.getMonths()));
        });

        JPanel panel = createStyledFormPanel(3, 2);
        panel.add(createFormLabel("Select Loan:"));
        panel.add(loanBox);
        panel.add(createFormLabel("Annual Interest Rate (%):"));
        panel.add(rateField);
        panel.add(createFormLabel("Duration (Months):"));
        panel.add(monthsField);

        int result = MintDialog.showCustomConfirmDialog(
                this, panel, "Edit Loan", MintDialog.OK_CANCEL_OPTION);

        if (result != MintDialog.OK_OPTION) {
            return;
        }

        try {
            Loan selectedLoan = myLoans[loanBox.getSelectedIndex()];
            double rate = Double.parseDouble(rateField.getText().trim());
            int months = Integer.parseInt(monthsField.getText().trim());

            if (rate < 0 || months <= 0) {
                MintDialog.showMessageDialog(
                        this,
                        "Interest rate must be 0 or above, and months must be above 0.",
                        "Invalid Input",
                        MintDialog.WARNING_MESSAGE);
                return;
            }

            selectedLoan.setAnnualRate(rate);
            selectedLoan.setMonths(months);
            loanManager.save();
            refreshLoans();
            MintDialog.showMessageDialog(this, "Loan updated successfully!", "Updated", MintDialog.INFORMATION_MESSAGE);
        } catch (NumberFormatException e) {
            MintDialog.showMessageDialog(this, "Please enter valid numbers.", "Invalid Input", MintDialog.WARNING_MESSAGE);
        }
    }

    // =========================
    // DELETE LOAN
    // =========================
    private void deleteLoan() {
        Loan[] myLoans = new Loan[loanManager.getCount()];
        int count = 0;

        for (int i = 0; i < loanManager.getCount(); i++) {
            Loan loan = loanManager.get(i);
            if (loan.getUserId().equals(userId)) {
                myLoans[count] = loan;
                count++;
            }
        }

        if (count == 0) {
            MintDialog.showMessageDialog(this, "No loans found.", "No Loans", MintDialog.WARNING_MESSAGE);
            return;
        }

        String[] options = new String[count];
        for (int i = 0; i < count; i++) {
            options[i] = myLoans[i].getLoanId() + " - " + formatLoanDisplayName(myLoans[i].getLoanType());
        }

        JComboBox<String> loanBox = createDialogComboBox(options);
        JPanel selectPanel = createStyledFormPanel(1, 2);
        selectPanel.add(createFormLabel("Select Loan:"));
        selectPanel.add(loanBox);

        int choice = MintDialog.showCustomConfirmDialog(
                this, selectPanel, "Delete Loan", MintDialog.OK_CANCEL_OPTION);

        if (choice != MintDialog.OK_OPTION) {
            return;
        }

        Loan selectedLoan = myLoans[loanBox.getSelectedIndex()];
        int confirm = MintDialog.showConfirmDialog(
                this,
                "Delete " + selectedLoan.getLoanId() + " and all its payment records?",
                "Confirm Delete",
                MintDialog.YES_NO_OPTION);

        if (confirm != MintDialog.YES_OPTION) {
            return;
        }

        for (int i = 0; i < loanManager.getCount(); i++) {
            if (loanManager.get(i) == selectedLoan) {
                loanManager.delete(i);
                break;
            }
        }

        paymentManager.deleteByLoanId(selectedLoan.getLoanId());
        loanManager.save();
        paymentManager.save();
        refreshLoans();
        MintDialog.showMessageDialog(this, "Loan deleted successfully!", "Deleted", MintDialog.INFORMATION_MESSAGE);
    }

    // =========================
    // LOAN CALCULATOR
    // =========================
    private void loanCalculator() {
        JTextField amountField = createDialogTextField("");
        JTextField rateField = createDialogTextField("");
        JTextField monthsField = createDialogTextField("");

        JPanel panel = createStyledFormPanel(3, 2);
        panel.add(createFormLabel("Loan Amount (RM):"));
        panel.add(amountField);
        panel.add(createFormLabel("Annual Interest Rate (%):"));
        panel.add(rateField);
        panel.add(createFormLabel("Duration (Months):"));
        panel.add(monthsField);

        int result = MintDialog.showCustomConfirmDialog(
                this, panel, "Loan Calculator", MintDialog.OK_CANCEL_OPTION);

        if (result != MintDialog.OK_OPTION) {
            return;
        }

        try {
            double amount = Double.parseDouble(amountField.getText().trim());
            double rate = Double.parseDouble(rateField.getText().trim());
            int months = Integer.parseInt(monthsField.getText().trim());

            if (amount <= 0 || rate < 0 || months <= 0) {
                MintDialog.showMessageDialog(this, "Please enter valid positive values.", "Invalid Input", MintDialog.WARNING_MESSAGE);
                return;
            }

            double monthlyRate = rate / 100 / 12;
            double monthlyPayment;

            if (monthlyRate == 0) {
                monthlyPayment = amount / months;
            } else {
                monthlyPayment = amount * monthlyRate / (1 - Math.pow(1 + monthlyRate, -months));
            }

            double totalPayment = monthlyPayment * months;
            double totalInterest = totalPayment - amount;

            MintDialog.showMessageDialog(
                    this,
                    String.format(
                            "Monthly Payment: RM %,.2f\n"
                            + "Total Payment: RM %,.2f\n"
                            + "Total Interest: RM %,.2f",
                            monthlyPayment,
                            totalPayment,
                            totalInterest),
                    "Calculation Result",
                    MintDialog.INFORMATION_MESSAGE);
        } catch (NumberFormatException e) {
            MintDialog.showMessageDialog(this, "Please enter valid numbers.", "Invalid Input", MintDialog.WARNING_MESSAGE);
        }
    }

    // =========================
    // CUSTOM UI HELPERS
    // =========================
    private void styleScrollBar(JScrollPane scroll) {
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(6, 0));
        scroll.getVerticalScrollBar().setUI(new BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                this.thumbColor = new Color(195, 214, 200);
                this.trackColor = CONTAINER_BG;
            }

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
    }

    private enum IconType {
        WALLET, CALENDAR, CARD, ADD, CALCULATOR, HISTORY, SUMMARY, EDIT, DELETE, REFRESH
    }

    private static class VectorIcon extends JComponent {
        private final IconType type;
        private final Color strokeColor;
        private final int size;

        VectorIcon(IconType type, Color strokeColor, int size) {
            this.type = type;
            this.strokeColor = strokeColor;
            this.size = size;
            setPreferredSize(new Dimension(size + 2, size + 2));
            setMaximumSize(new Dimension(size + 2, size + 2));
            setMinimumSize(new Dimension(size + 2, size + 2));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(strokeColor);
            g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            int x = 1;
            int y = 1;
            int s = size;

            switch (type) {
                case WALLET:
                    g2.drawRoundRect(x + 1, y + 3, s - 2, s - 5, 4, 4);
                    g2.drawLine(x + 1, y + 7, x + s - 1, y + 7);
                    g2.drawRoundRect(x + s - 7, y + 10, 6, 4, 2, 2);
                    break;
                case CALENDAR:
                    g2.drawRoundRect(x + 2, y + 3, s - 4, s - 4, 4, 4);
                    g2.drawLine(x + 2, y + 8, x + s - 2, y + 8);
                    g2.drawLine(x + 6, y + 1, x + 6, y + 5);
                    g2.drawLine(x + s - 6, y + 1, x + s - 6, y + 5);
                    break;
                case CARD:
                    g2.drawRoundRect(x + 1, y + 4, s - 2, s - 7, 4, 4);
                    g2.drawLine(x + 1, y + 8, x + s - 1, y + 8);
                    g2.drawLine(x + 4, y + 12, x + 9, y + 12);
                    break;
                case ADD:
                    g2.drawOval(x + 1, y + 1, s - 2, s - 2);
                    g2.drawLine(x + s / 2, y + 5, x + s / 2, y + s - 5);
                    g2.drawLine(x + 5, y + s / 2, x + s - 5, y + s / 2);
                    break;
                case CALCULATOR:
                    g2.drawRoundRect(x + 3, y + 1, s - 6, s - 2, 4, 4);
                    g2.drawRect(x + 6, y + 4, s - 12, 4);
                    g2.fillOval(x + 6, y + 11, 2, 2);
                    g2.fillOval(x + s / 2 - 1, y + 11, 2, 2);
                    g2.fillOval(x + s - 8, y + 11, 2, 2);
                    g2.fillOval(x + 6, y + 15, 2, 2);
                    g2.fillOval(x + s / 2 - 1, y + 15, 2, 2);
                    g2.fillOval(x + s - 8, y + 15, 2, 2);
                    break;
                case HISTORY:
                    g2.drawArc(x + 2, y + 2, s - 4, s - 4, 45, 290);
                    g2.drawLine(x + 2, y + 4, x + 2, y + 8);
                    g2.drawLine(x + 2, y + 8, x + 6, y + 8);
                    g2.drawLine(x + s / 2, y + 6, x + s / 2, y + s / 2);
                    g2.drawLine(x + s / 2, y + s / 2, x + s / 2 + 4, y + s / 2 + 2);
                    break;
                case SUMMARY:
                    g2.drawOval(x + 2, y + 2, s - 4, s - 4);
                    g2.drawLine(x + s / 2, y + 2, x + s / 2, y + s / 2);
                    g2.drawLine(x + s / 2, y + s / 2, x + s - 2, y + s / 2);
                    break;
                case EDIT:
                    g2.drawLine(x + 3, y + s - 3, x + 7, y + s - 3);
                    g2.drawLine(x + 3, y + s - 3, x + 3, y + s - 7);
                    g2.drawLine(x + 3, y + s - 7, x + s - 6, y + 2);
                    g2.drawLine(x + 7, y + s - 3, x + s - 2, y + 6);
                    g2.drawLine(x + s - 6, y + 2, x + s - 2, y + 6);
                    break;
                case DELETE:
                    g2.drawLine(x + 3, y + 5, x + s - 3, y + 5);
                    g2.drawRect(x + 7, y + 2, s - 14, 3);
                    g2.drawRoundRect(x + 5, y + 5, s - 10, s - 7, 3, 3);
                    g2.drawLine(x + 8, y + 9, x + 8, y + s - 5);
                    g2.drawLine(x + s - 8, y + 9, x + s - 8, y + s - 5);
                    break;
                case REFRESH:
                    g2.drawArc(x + 2, y + 2, s - 4, s - 4, 30, 130);
                    g2.drawArc(x + 2, y + 2, s - 4, s - 4, 210, 130);
                    g2.drawLine(x + s - 4, y + 3, x + s - 4, y + 7);
                    g2.drawLine(x + s - 4, y + 7, x + s - 8, y + 7);
                    g2.drawLine(x + 4, y + s - 3, x + 4, y + s - 7);
                    g2.drawLine(x + 4, y + s - 7, x + 8, y + s - 7);
                    break;
            }
            g2.dispose();
        }
    }

    private static class RoundedProgressBar extends JComponent {
        private final int percent;
        private final Color fill;
        private final Color track;

        RoundedProgressBar(int percent, Color fill, Color track) {
            this.percent = percent;
            this.fill = fill;
            this.track = track;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            g2.setColor(track);
            g2.fillRoundRect(0, 0, w, h, h, h);

            if (percent > 0) {
                int fillW = Math.max(h, (int) Math.round((w * percent) / 100.0));
                g2.setColor(fill);
                g2.fillRoundRect(0, 0, fillW, h, h, h);
            }
            g2.dispose();
        }
    }

    private class ScrollablePanel extends JPanel implements Scrollable {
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
            return 20;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 100;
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

    private class RoundedPanel extends JPanel {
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
        public void setBorder(Border border) {
            if (border instanceof EmptyBorder) {
                super.setBorder(border);
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);

            g2.setColor(outline);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);

            g2.dispose();
            super.paintComponent(g);
        }
    }
}