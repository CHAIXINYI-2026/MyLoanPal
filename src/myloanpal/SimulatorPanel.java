package myloanpal;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class SimulatorPanel extends JPanel {

    private final LoanManager loanManager;
    private final String userId;

    // Unified Mint Theme Palette (matching AdminPanel & LoanPanel)
    private final Color BG = new Color(238, 246, 238);
    private final Color OUTER_CARD_BG = new Color(233, 244, 235);
    private final Color WHITE = Color.WHITE;
    private final Color INPUT_BG = new Color(247, 251, 248);
    private final Color TABLE_HEADER_BG = new Color(224, 238, 227);
    private final Color ROW_ALT = new Color(248, 252, 249);
    private final Color MINT_PALE = new Color(232, 242, 233);
    private final Color GREEN = new Color(180, 211, 187);
    private final Color GREEN_DARK = new Color(84, 126, 97);
    private final Color DARK = new Color(42, 58, 48);
    private final Color MUTED = new Color(122, 138, 128);
    private final Color BORDER = new Color(211, 226, 214);

    private JComboBox<LoanOption> loanCombo;
    private int selectedMonths = 12;
    private int maxAllowedMonths = 12;
    private JLabel monthValueLabel;
    private JButton minusMonthBtn;
    private JButton plusMonthBtn;
    private JCheckBox currentBalanceBox;

    private JTable table;
    private DefaultTableModel tableModel;

    private JLabel paymentLabel;
    private JLabel interestLabel;
    private JLabel statusLabel;

    private JButton simulateButton;

    public SimulatorPanel(LoanManager loanManager, String userId) {
        this.loanManager = loanManager;
        this.userId = userId;

        setLayout(new BorderLayout());
        setBackground(BG);

        JPanel mainContent = new ScrollablePanel();
        mainContent.setLayout(new BoxLayout(mainContent, BoxLayout.Y_AXIS));
        mainContent.setBackground(BG);
        mainContent.setBorder(new EmptyBorder(24, 30, 26, 30));

        // ================= HEADER (Left-aligned) =================
        JPanel header = createPlainPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel title = new JLabel("Repayment Simulator");
        title.setFont(new Font("SansSerif", Font.BOLD, 26));
        title.setForeground(DARK);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("Plan and review your monthly loan repayments");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setForeground(MUTED);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        header.add(title);
        header.add(Box.createVerticalStrut(4));
        header.add(subtitle);

        // ================= LOAN SELECTION =================
        RoundedBox selectionOuter = new RoundedBox(OUTER_CARD_BG, BORDER, 22, 1.0f);
        selectionOuter.setLayout(new BoxLayout(selectionOuter, BoxLayout.Y_AXIS));
        selectionOuter.setBorder(new EmptyBorder(18, 20, 20, 20));
        selectionOuter.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel selectionTitle = new JLabel("Loan Selection");
        selectionTitle.setFont(new Font("SansSerif", Font.BOLD, 17));
        selectionTitle.setForeground(DARK);
        selectionTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        selectionOuter.add(selectionTitle);
        selectionOuter.add(Box.createVerticalStrut(14));

        // Inner White Card
        RoundedBox selectionInnerCard = new RoundedBox(WHITE, BORDER, 18, 1.0f);
        selectionInnerCard.setLayout(new BoxLayout(selectionInnerCard, BoxLayout.Y_AXIS));
        selectionInnerCard.setBorder(new EmptyBorder(18, 20, 18, 20));
        selectionInnerCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        // 1. SELECT YOUR LOAN
        JLabel selectLoanLbl = new JLabel("SELECT YOUR LOAN");
        selectLoanLbl.setFont(new Font("SansSerif", Font.BOLD, 11));
        selectLoanLbl.setForeground(MUTED);
        selectLoanLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        loanCombo = new JComboBox<>();
        loadUserLoans();
        styleLoanComboBox();
        loanCombo.setAlignmentX(Component.LEFT_ALIGNMENT);
        loanCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        loanCombo.setPreferredSize(new Dimension(600, 44));

        selectionInnerCard.add(selectLoanLbl);
        selectionInnerCard.add(Box.createVerticalStrut(8));
        selectionInnerCard.add(loanCombo);
        selectionInnerCard.add(Box.createVerticalStrut(16));

        // 2. SIMULATION PERIOD (- 12 Months +)
        JLabel periodLbl = new JLabel("SIMULATION PERIOD");
        periodLbl.setFont(new Font("SansSerif", Font.BOLD, 11));
        periodLbl.setForeground(MUTED);
        periodLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel stepperBox = createMonthStepper();
        stepperBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        stepperBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        stepperBox.setPreferredSize(new Dimension(600, 44));

        selectionInnerCard.add(periodLbl);
        selectionInnerCard.add(Box.createVerticalStrut(8));
        selectionInnerCard.add(stepperBox);
        selectionInnerCard.add(Box.createVerticalStrut(18));

        // Subtle Divider Line
        JSeparator divider = new JSeparator();
        divider.setForeground(new Color(230, 239, 232));
        divider.setBackground(new Color(230, 239, 232));
        divider.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        divider.setAlignmentX(Component.LEFT_ALIGNMENT);
        selectionInnerCard.add(divider);
        selectionInnerCard.add(Box.createVerticalStrut(14));

        // 3. Bottom Action Row (Interactive Mint Checkbox + Simulate Pill Button)
        JPanel actionRow = createPlainPanel();
        actionRow.setLayout(new BorderLayout());
        actionRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        actionRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        currentBalanceBox = new JCheckBox("Use current outstanding balance") {
            @Override
            public void setIcon(Icon defaultIcon) {
                if (defaultIcon instanceof MintCheckIcon) {
                    super.setIcon(defaultIcon);
                }
            }
        };
        currentBalanceBox.setFont(new Font("SansSerif", Font.PLAIN, 13));
        currentBalanceBox.setForeground(DARK);
        currentBalanceBox.setOpaque(false);
        currentBalanceBox.setFocusPainted(false);
        currentBalanceBox.setSelected(true);
        currentBalanceBox.setIconTextGap(9);
        currentBalanceBox.setCursor(new Cursor(Cursor.HAND_CURSOR));
        currentBalanceBox.setIcon(new MintCheckIcon());

        simulateButton = createSimulatePillButton("Simulate");

        actionRow.add(currentBalanceBox, BorderLayout.WEST);
        actionRow.add(simulateButton, BorderLayout.EAST);

        selectionInnerCard.add(actionRow);
        selectionOuter.add(selectionInnerCard);

        // ================= SUMMARY CARDS =================
        JPanel summaryPanel = createPlainPanel();
        summaryPanel.setLayout(new GridLayout(1, 2, 18, 0));
        summaryPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        summaryPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 108));

        JPanel paymentCard = createCard();
        JPanel interestCard = createCard();

        paymentCard.setLayout(new BoxLayout(paymentCard, BoxLayout.Y_AXIS));
        interestCard.setLayout(new BoxLayout(interestCard, BoxLayout.Y_AXIS));

        JLabel paymentTitle = new JLabel("TOTAL PAYMENT");
        JLabel interestTitle = new JLabel("TOTAL INTEREST");

        paymentTitle.setFont(new Font("SansSerif", Font.BOLD, 11));
        interestTitle.setFont(new Font("SansSerif", Font.BOLD, 11));
        paymentTitle.setForeground(MUTED);
        interestTitle.setForeground(MUTED);

        paymentLabel = new JLabel("RM 0.00");
        interestLabel = new JLabel("RM 0.00");

        paymentLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        interestLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        paymentLabel.setForeground(DARK);
        interestLabel.setForeground(DARK);

        paymentCard.add(paymentTitle);
        paymentCard.add(Box.createVerticalStrut(10));
        paymentCard.add(paymentLabel);

        interestCard.add(interestTitle);
        interestCard.add(Box.createVerticalStrut(10));
        interestCard.add(interestLabel);

        summaryPanel.add(paymentCard);
        summaryPanel.add(interestCard);

        // ================= UNIFIED MINT TABLE CARD =================
        String[] columns = {
            "Month",
            "Payment (RM)",
            "Interest (RM)",
            "Principal (RM)",
            "Balance (RM)"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        styleUnifiedMintTable(table);

        final Border fixedTableBorder = BorderFactory.createLineBorder(BORDER, 1);
        JScrollPane tableScroll = new JScrollPane(table) {
            @Override
            public void setBorder(Border border) {
                super.setBorder(fixedTableBorder);
            }
        };
        tableScroll.setBorder(fixedTableBorder);
        tableScroll.getViewport().setBackground(WHITE);
        tableScroll.setPreferredSize(new Dimension(600, 260));
        styleThinScrollBar(tableScroll);

        JPanel tableCard = createCard();
        tableCard.setLayout(new BorderLayout(10, 14));
        tableCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel tableHeaderRow = createPlainPanel();
        tableHeaderRow.setLayout(new BorderLayout());

        JLabel tableTitle = new JLabel("Monthly Repayment Details");
        tableTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        tableTitle.setForeground(DARK);

        statusLabel = new JLabel("Select a loan and click Simulate");
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        statusLabel.setForeground(MUTED);

        tableHeaderRow.add(tableTitle, BorderLayout.WEST);
        tableHeaderRow.add(statusLabel, BorderLayout.EAST);

        tableCard.add(tableHeaderRow, BorderLayout.NORTH);
        tableCard.add(tableScroll, BorderLayout.CENTER);

        // Assemble Main Content
        mainContent.add(header);
        mainContent.add(Box.createVerticalStrut(20));
        mainContent.add(selectionOuter);
        mainContent.add(Box.createVerticalStrut(18));
        mainContent.add(summaryPanel);
        mainContent.add(Box.createVerticalStrut(18));
        mainContent.add(tableCard);

        // Outer Page ScrollPane
        JScrollPane pageScroll = new JScrollPane(mainContent) {
            @Override
            public void setBorder(Border border) {
                super.setBorder(null);
            }
        };
        pageScroll.setBorder(null);
        pageScroll.getViewport().setBackground(BG);
        pageScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        pageScroll.getVerticalScrollBar().setUnitIncrement(18);
        styleThinScrollBar(pageScroll);

        add(pageScroll, BorderLayout.CENTER);

        // Events
        loanCombo.addActionListener(e -> updateMonthLimit());
        simulateButton.addActionListener(e -> runSimulation());

        updateMonthLimit();
        SwingUtilities.invokeLater(() -> pageScroll.getVerticalScrollBar().setValue(0));
    }

    @Override
    public void setBorder(Border border) {
        if (border instanceof EmptyBorder) {
            super.setBorder(border);
        }
    }

    // ================= UNIFIED TABLE STYLING (Matching AdminPanel) =================
    private void styleUnifiedMintTable(JTable tbl) {
        tbl.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tbl.setForeground(DARK);
        tbl.setBackground(WHITE);
        tbl.setRowHeight(34);
        tbl.setShowGrid(true);
        tbl.setShowHorizontalLines(true);
        tbl.setShowVerticalLines(true);
        tbl.setGridColor(BORDER);
        tbl.setSelectionBackground(MINT_PALE);
        tbl.setSelectionForeground(DARK);
        tbl.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tbl.setIntercellSpacing(new Dimension(1, 1));
        tbl.setFillsViewportHeight(true);

        JTableHeader th = tbl.getTableHeader();
        th.setPreferredSize(new Dimension(0, 38));
        th.setReorderingAllowed(false);
        th.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                JLabel lbl = new JLabel(value == null ? "" : value.toString());
                lbl.setOpaque(true);
                lbl.setBackground(TABLE_HEADER_BG);
                lbl.setForeground(DARK);
                lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
                lbl.setHorizontalAlignment(col == 0 ? SwingConstants.CENTER : SwingConstants.RIGHT);
                int rightBorder = (col < t.getColumnCount() - 1) ? 1 : 0;
                lbl.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, rightBorder, BORDER),
                        new EmptyBorder(0, 14, 0, 14)));
                return lbl;
            }
        });

        tbl.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(
                        t, value, isSelected, hasFocus, row, col);
                lbl.setBorder(new EmptyBorder(0, 14, 0, 14));

                if (isSelected) {
                    lbl.setBackground(MINT_PALE);
                } else {
                    lbl.setBackground(row % 2 == 0 ? WHITE : ROW_ALT);
                }

                if (col == 0) {
                    lbl.setHorizontalAlignment(SwingConstants.CENTER);
                    lbl.setFont(new Font("SansSerif", Font.BOLD, 13));
                    lbl.setForeground(GREEN_DARK);
                } else if (col == 4) {
                    lbl.setHorizontalAlignment(SwingConstants.RIGHT);
                    lbl.setFont(new Font("SansSerif", Font.BOLD, 13));
                    lbl.setForeground(DARK);
                } else {
                    lbl.setHorizontalAlignment(SwingConstants.RIGHT);
                    lbl.setFont(new Font("SansSerif", Font.PLAIN, 13));
                    lbl.setForeground(DARK);
                }

                return lbl;
            }
        });
    }

    // ================= MONTH STEPPER (- 12 Months +) =================
    private JPanel createMonthStepper() {
        RoundedBox box = new RoundedBox(INPUT_BG, BORDER, 14, 1.2f);
        box.setLayout(new BorderLayout());

        minusMonthBtn = createStepperButton("-");
        plusMonthBtn = createStepperButton("+");

        monthValueLabel = new JLabel(selectedMonths + " Months", SwingConstants.CENTER);
        monthValueLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        monthValueLabel.setForeground(DARK);

        minusMonthBtn.addActionListener(e -> {
            if (selectedMonths > 1) {
                selectedMonths--;
                updateStepperDisplay();
            }
        });

        plusMonthBtn.addActionListener(e -> {
            if (selectedMonths < maxAllowedMonths) {
                selectedMonths++;
                updateStepperDisplay();
            }
        });

        box.add(minusMonthBtn, BorderLayout.WEST);
        box.add(monthValueLabel, BorderLayout.CENTER);
        box.add(plusMonthBtn, BorderLayout.EAST);
        return box;
    }

    private JButton createStepperButton(String symbol) {
        JButton btn = new JButton(symbol) {
            private boolean hovered = false;

            {
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        hovered = true;
                        repaint();
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        hovered = false;
                        repaint();
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (hovered && isEnabled()) {
                    g2.setColor(MINT_PALE);
                    g2.fillRoundRect(4, 4, getWidth() - 8, getHeight() - 8, 10, 10);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("SansSerif", Font.BOLD, 17));
        btn.setForeground(MUTED);
        btn.setPreferredSize(new Dimension(48, 42));
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setRolloverEnabled(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void updateStepperDisplay() {
        monthValueLabel.setText(selectedMonths + (selectedMonths == 1 ? " Month" : " Months"));
        minusMonthBtn.setEnabled(selectedMonths > 1);
        plusMonthBtn.setEnabled(selectedMonths < maxAllowedMonths);
    }

    // ================= STYLED COMBOBOX =================
    private void styleLoanComboBox() {
        loanCombo.setFont(new Font("SansSerif", Font.BOLD, 14));
        loanCombo.setBackground(INPUT_BG);
        loanCombo.setForeground(DARK);
        loanCombo.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loanCombo.setBorder(BorderFactory.createCompoundBorder(
                new RoundedInputBorder(),
                new EmptyBorder(2, 10, 2, 6)));

        loanCombo.setUI(new BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton arrow = new JButton() {
                    @Override
                    protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(MUTED);
                        g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                        int cx = getWidth() / 2;
                        int cy = getHeight() / 2;
                        g2.drawLine(cx - 5, cy - 2, cx, cy + 3);
                        g2.drawLine(cx, cy + 3, cx + 5, cy - 2);
                        g2.dispose();
                    }
                };
                arrow.setPreferredSize(new Dimension(32, 36));
                arrow.setBorder(BorderFactory.createEmptyBorder());
                arrow.setFocusPainted(false);
                arrow.setContentAreaFilled(false);
                arrow.setCursor(new Cursor(Cursor.HAND_CURSOR));
                return arrow;
            }

            @Override
            public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
                g.setColor(INPUT_BG);
                g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
            }
        });

        loanCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index, boolean selected, boolean focused) {
                JLabel label = (JLabel) super.getListCellRendererComponent(
                        list, value, index, selected, focused);
                label.setFont(new Font("SansSerif", index == -1 ? Font.BOLD : Font.PLAIN, 14));
                label.setBorder(new EmptyBorder(8, 12, 8, 12));
                if (selected && index != -1) {
                    label.setBackground(MINT_PALE);
                    label.setForeground(DARK);
                } else {
                    label.setBackground(index == -1 ? INPUT_BG : WHITE);
                    label.setForeground(DARK);
                }
                return label;
            }
        });
    }

    // ================= SIMULATE PILL BUTTON =================
    private JButton createSimulatePillButton(String text) {
        JButton btn = new JButton(text) {
            private boolean hovered = false;

            {
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        hovered = true;
                        repaint();
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        hovered = false;
                        repaint();
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();
                Color bg = !isEnabled() ? new Color(215, 226, 218)
                        : (hovered ? new Color(156, 194, 165) : GREEN);
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, w, h, h, h);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setForeground(new Color(45, 72, 55));
        btn.setPreferredSize(new Dimension(112, 38));
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setRolloverEnabled(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    // ================= CREATE CARD & PLAIN PANEL =================
    private JPanel createCard() {
        RoundedBox panel = new RoundedBox(WHITE, BORDER, 20, 1.2f);
        panel.setLayout(new BorderLayout());
        panel.setBorder(new EmptyBorder(18, 22, 18, 22));
        return panel;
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

    // ================= LOAD LOANS =================
    private void loadUserLoans() {
        for (int i = 0; i < loanManager.getCount(); i++) {
            Loan loan = loanManager.get(i);
            if (loan.getUserId().equals(userId)) {
                loanCombo.addItem(new LoanOption(loan));
            }
        }
    }

    // ================= UPDATE MONTH LIMIT =================
    private void updateMonthLimit() {
        LoanOption option = (LoanOption) loanCombo.getSelectedItem();
        if (option == null) {
            maxAllowedMonths = 1;
            selectedMonths = 1;
            updateStepperDisplay();
            simulateButton.setEnabled(false);
            return;
        }

        maxAllowedMonths = Math.max(1, option.loan.getMonths());
        selectedMonths = Math.min(12, maxAllowedMonths);
        updateStepperDisplay();
        simulateButton.setEnabled(true);
    }

    // ================= RUN SIMULATION =================
    private void runSimulation() {
        LoanOption option = (LoanOption) loanCombo.getSelectedItem();
        if (option == null) {
            return;
        }

        Loan loan = option.loan;
        boolean useCurrentBalance = currentBalanceBox.isSelected();

        RepaymentSchedule schedule =
                RepaymentSimulator.createSchedule(loan, selectedMonths, useCurrentBalance);

        tableModel.setRowCount(0);

        double totalPayment = 0;
        double totalInterest = 0;

        for (int i = 0; i < schedule.getCount(); i++) {
            double payment = schedule.getPayment(i);
            double interest = schedule.getInterest(i);

            totalPayment += payment;
            totalInterest += interest;

            tableModel.addRow(new Object[]{
                schedule.getMonth(i),
                String.format("%,.2f", payment),
                String.format("%,.2f", interest),
                String.format("%,.2f", schedule.getPrincipal(i)),
                String.format("%,.2f", schedule.getBalance(i))
            });
        }

        paymentLabel.setText(String.format("RM %,.2f", totalPayment));
        interestLabel.setText(String.format("RM %,.2f", totalInterest));
        statusLabel.setText("Showing " + schedule.getCount() + " months for " + loan.getLoanId());
    }

    // ================= LOAN OPTION =================
    private static class LoanOption {
        private final Loan loan;

        public LoanOption(Loan loan) {
            this.loan = loan;
        }

        @Override
        public String toString() {
            String formattedType = loan.getLoanType() == null ? ""
                    : loan.getLoanType().replaceAll("([a-z])([A-Z])", "$1 $2");
            return loan.getLoanId() + " - " + formattedType;
        }
    }

    // ================= CUSTOM GRAPHICS HELPERS =================
    private void styleThinScrollBar(JScrollPane scroll) {
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(7, 0));
        scroll.getVerticalScrollBar().setUI(new BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                this.thumbColor = new Color(190, 212, 196);
                this.trackColor = BG;
            }

            @Override
            protected JButton createDecreaseButton(int orientation) {
                return zeroBtn();
            }

            @Override
            protected JButton createIncreaseButton(int orientation) {
                return zeroBtn();
            }

            private JButton zeroBtn() {
                JButton b = new JButton();
                b.setPreferredSize(new Dimension(0, 0));
                b.setVisible(false);
                return b;
            }
        });
    }

    private class MintCheckIcon implements Icon {
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            boolean isChecked = (c instanceof AbstractButton) && ((AbstractButton) c).isSelected();
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int s = 17;
            if (isChecked) {
                g2.setColor(GREEN_DARK);
                g2.fillRoundRect(x, y, s, s, 5, 5);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(x + 4, y + 9, x + 7, y + 12);
                g2.drawLine(x + 7, y + 12, x + 13, y + 5);
            } else {
                g2.setColor(WHITE);
                g2.fillRoundRect(x, y, s, s, 5, 5);
                g2.setColor(BORDER);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(x, y, s - 1, s - 1, 5, 5);
            }
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return 17;
        }

        @Override
        public int getIconHeight() {
            return 17;
        }
    }

    private class RoundedBox extends JPanel {
        private final Color fill;
        private final Color outline;
        private final int arc;
        private final float strokeWidth;

        RoundedBox(Color fill, Color outline, int arc, float strokeWidth) {
            this.fill = fill;
            this.outline = outline;
            this.arc = arc;
            this.strokeWidth = strokeWidth;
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
            int w = getWidth();
            int h = getHeight();
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, w - 1, h - 1, arc, arc);
            g2.setColor(outline);
            g2.setStroke(new BasicStroke(strokeWidth));
            g2.drawRoundRect(0, 0, w - 1, h - 1, arc, arc);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private class RoundedInputBorder extends AbstractBorder {
        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(BORDER);
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawRoundRect(x, y, width - 1, height - 1, 14, 14);
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(4, 10, 4, 6);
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
}