package myloanpal;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.text.SimpleDateFormat;
import java.util.Date;

// Panel for adding and viewing user transactions and handling validation/budget alerts.
public class TransactionPanel extends JPanel {
    private TransactionManager manager;
    private String userId;

    private JComboBox<String> typeBox = new JComboBox<>(new String[]{"EXPENSE", "INCOME"});
    private JTextField dateField = new JTextField(new SimpleDateFormat("yyyy-MM-dd").format(new Date()));
    private JTextField categoryField = new JTextField("Food");
    private JTextField amountField = new JTextField("15.00");
    private JTextField noteField = new JTextField("");

    private JButton addButton = new JButton("Add Transaction");
    private JButton saveButton = new JButton("Save All");
    private JTextArea listArea = new JTextArea(10, 45);

    public TransactionPanel(TransactionManager manager, String userId) {
        this.manager = manager;
        this.userId = userId;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel form = new JPanel(new GridLayout(5, 2, 5, 5));
        form.add(new JLabel("Type"));
        form.add(typeBox);
        form.add(new JLabel("Date (yyyy-MM-dd)"));
        form.add(dateField);
        form.add(new JLabel("Category"));
        form.add(categoryField);
        form.add(new JLabel("Amount"));
        form.add(amountField);
        form.add(new JLabel("Note"));
        form.add(noteField);
        form.setBorder(BorderFactory.createTitledBorder("New Transaction"));
        add(form, BorderLayout.NORTH);

        listArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(listArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Transactions"));
        add(scrollPane, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new GridLayout(1, 2, 10, 0));
        buttons.add(addButton);
        buttons.add(saveButton);
        add(buttons, BorderLayout.SOUTH);

        addButton.addActionListener(e -> handleAddTransaction());
        saveButton.addActionListener(e -> handleSaveAll());

        refreshList();
    }

    // Adds a transaction from form fields and shows alerts for invalid input or budget exceedance.
    private void handleAddTransaction() {
        String type = (String) typeBox.getSelectedItem();
        String date = dateField.getText().trim();
        String category = categoryField.getText().trim();
        String amountStr = amountField.getText().trim();
        String note = noteField.getText().trim();

        try {
            manager.tryAddTransactionFromStrings(type, date, category, amountStr, note, userId);
            checkUserBudgetExceeded(category);
            refreshList();
            noteField.setText("");
        } catch (InvalidInputException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid Input",
                    JOptionPane.WARNING_MESSAGE);
        } catch (BudgetExceededException ex) {
            refreshList();
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Budget Exceeded",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    // Checks whether the user's budget for the given category has been exceeded.
    private void checkUserBudgetExceeded(String category) throws BudgetExceededException {
        if (manager == null || category == null || category.isEmpty()) {
            return;
        }
        Budget[] userBudgets = manager.getBudgetsByUser(userId);
        for (int i = 0; i < userBudgets.length; i++) {
            if (userBudgets[i].getCategory().equalsIgnoreCase(category)) {
                userBudgets[i].checkBudgetExceeded();
            }
        }
    }

    // Saves all manager data to disk.
    private void handleSaveAll() {
        if (manager != null) {
            manager.saveAll();
            JOptionPane.showMessageDialog(this, "Saved all data to data/ folder.",
                    "Saved", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // Refreshes the transaction text area for the current user.
    public void refreshList() {
        if (manager == null) {
            return;
        }
        StringBuilder sb = new StringBuilder();
        Transaction[] txs = manager.getTransactionsByUser(userId);
        for (int i = 0; i < txs.length; i++) {
            sb.append((i + 1) + ". " + txs[i].toLine() + "\n");
        }
        listArea.setText(sb.toString());
    }
}