package myloanpal;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;


/**
 * The "Repayment Advice" page. The figures are demo values for now and
 * will be filled from the student's real data later.
 */
public class AdvicePanel extends JPanel {
    private RepaymenCoach coach;
    private String userId;

    private JTextField incomeField = new JTextField("1200.00");
    private JTextField expenseField = new JTextField("800.00");
    private JTextField surplusField = new JTextField("400.00");
    private JTextField balanceField = new JTextField("18450.00");
    private JTextField rateField = new JTextField("1.0");
    private JTextField minPayField = new JTextField("180.00");
    private JTextArea resultArea = new JTextArea(8, 40);
    private JButton adviceButton = new JButton("Get repayment advice");
    private TransactionManager transactionManager;
    private JTextField monthField = new JTextField(new SimpleDateFormat("yyyy-MM").format(new Date()));
    private JButton fillButton = new JButton("Fill from my transactions");

    public AdvicePanel(RepaymenCoach coach, String userId) {
        this.coach = coach;
        this.userId = userId;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel form = new JPanel(new GridLayout(6, 2, 5, 5));
        form.add(new JLabel("Monthly income (RM)"));
        form.add(incomeField);
        form.add(new JLabel("Average monthly spending (RM)"));
        form.add(expenseField);
        form.add(new JLabel("Monthly surplus (RM)"));
        form.add(surplusField);
        form.add(new JLabel("Loan balance (RM)"));
        form.add(balanceField);
        form.add(new JLabel("Annual interest rate (%)"));
        form.add(rateField);
        form.add(new JLabel("Minimum monthly payment (RM)"));
        form.add(minPayField);
        form.setBorder(BorderFactory.createTitledBorder("Your figures"));
        JPanel fillRow = new JPanel(new GridLayout(1, 3, 5, 5));
        fillRow.add(new JLabel("Month (yyyy-MM)"));
        fillRow.add(monthField);
        fillRow.add(fillButton);
        JPanel top = new JPanel(new BorderLayout(5, 8));
        top.add(form, BorderLayout.CENTER);
        top.add(fillRow, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        resultArea.setEditable(false);
        resultArea.setLineWrap(true);
        resultArea.setWrapStyleWord(true);
        JScrollPane resultScroll = new JScrollPane(resultArea);
        resultScroll.setBorder(BorderFactory.createTitledBorder("Advice"));
        add(resultScroll, BorderLayout.CENTER);
        add(adviceButton, BorderLayout.SOUTH);

        adviceButton.addActionListener(e -> getAdvice());
        fillButton.addActionListener(e -> fillFromTransactions());
    }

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
            resultArea.setText("Thinking...");
            AIRunner.run(
                    () -> coach.advise(userId, income, expense, surplus, balance, rate, minPay),
                    result -> {
                        String source = coach.lastReplyWasAI() ? "AI advice" : "offline advice";
                        resultArea.setText(result + "\n\n(" + source + ")");
                        adviceButton.setEnabled(true);
                    });
        } catch (InvalidInputException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Invalid input",
                    JOptionPane.WARNING_MESSAGE);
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
            JOptionPane.showMessageDialog(this, e.getMessage(), "Cannot fill the figures",
                    JOptionPane.WARNING_MESSAGE);
        }
    }
}