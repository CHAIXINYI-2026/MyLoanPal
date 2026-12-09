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
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableRowSorter;

/**
 * Administrator Dashboard: manages system categories and views all students.
 */
public class AdminPanel extends JPanel {

    private static final String CATEGORY_FILE = "data/categories.txt";

    // Unified Mint Theme Palette (matching AdvicePanel)
    private final Color PAGE_BG = new Color(238, 246, 238);
    private final Color CARD_WHITE = Color.WHITE;
    private final Color MINT_DARK = new Color(91, 132, 103);
    private final Color MINT_PALE = new Color(232, 242, 233);
    private final Color TABLE_HEADER_BG = new Color(224, 238, 227);
    private final Color ROW_ALT = new Color(248, 252, 249);
    private final Color SOFT_BG = new Color(247, 250, 247);
    private final Color TEXT_DARK = new Color(65, 83, 72);
    private final Color TEXT_MUTED = new Color(130, 147, 136);
    private final Color BORDER = new Color(211, 226, 214);
    private final Color DANGER_BG = new Color(252, 236, 236);
    private final Color DANGER_TEXT = new Color(176, 68, 68);
    private final Color DANGER_BORDER = new Color(235, 190, 190);

    private final TransactionManager txManager;
    private final PetManager petManager;
    private final UserManager userManager;

    // Overview Stat Labels
    private final JLabel totalStudentsValue = new JLabel("0", SwingConstants.CENTER);
    private final JLabel totalTxValue = new JLabel("0", SwingConstants.CENTER);
    private final JLabel totalCategoriesValue = new JLabel("0", SwingConstants.CENTER);

    // Category Management Components
    private final JTextField newCategoryField = createCleanTextField();
    private final JComboBox<String> categoryTypeCombo = createCleanComboBox(new String[]{"EXPENSE", "INCOME"});
    private DefaultTableModel categoryTableModel;
    private JTable categoryTable;

    // Student Directory Components
    private final JTextField searchStudentField = createCleanTextField();
    private DefaultTableModel studentTableModel;
    private JTable studentTable;
    private TableRowSorter<DefaultTableModel> studentSorter;

    public AdminPanel(TransactionManager txManager, PetManager petManager) {
        this.txManager = txManager;
        this.petManager = petManager;
        this.userManager = new UserManager();

       setLayout(new BorderLayout());
        setBackground(PAGE_BG);
        setBorder(new EmptyBorder(4, 4, 4, 4));

       JPanel page = new ScrollablePagePanel();
        page.setLayout(new BoxLayout(page, BoxLayout.Y_AXIS));
        page.setBorder(new EmptyBorder(16, 20, 20, 20));
        page.setLayout(new BoxLayout(page, BoxLayout.Y_AXIS));
        page.setBorder(new EmptyBorder(16, 20, 18, 20));
        page.add(buildOverviewCard());
        page.add(Box.createVerticalStrut(14));

        page.add(buildCategoryCard());
        page.add(Box.createVerticalStrut(14));

        page.add(buildStudentDirectoryCard());
        page.add(Box.createVerticalStrut(16));

        page.add(buildBottomActionRow());

        JScrollPane pageScroll = new JScrollPane(page) {
            @Override
            public void setBorder(Border border) {
                super.setBorder(null);
            }
        };
        pageScroll.setBorder(null);
        pageScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        pageScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        pageScroll.getVerticalScrollBar().setUnitIncrement(18);
        pageScroll.getViewport().setOpaque(false);
        pageScroll.setOpaque(false);
        styleScrollBar(pageScroll);

        add(pageScroll, BorderLayout.CENTER);

        CloudSyncService.pullAllFromCloud();
        this.userManager.loadUsers();
        this.txManager.loadAll();
        this.petManager.load();
        ensureDefaultCategories();
        refreshAllData();
    
        SwingUtilities.invokeLater(() -> pageScroll.getVerticalScrollBar().setValue(0));
    }

    @Override
    public void setBorder(Border border) {
        if (border instanceof EmptyBorder) {
            super.setBorder(border);
        }
    }

    // ==================== 1. OVERVIEW HEADER CARD ====================

    private JPanel buildOverviewCard() {
        RoundedPanel header = new RoundedPanel(CARD_WHITE, BORDER, 20);
        header.setLayout(new BorderLayout(16, 0));
        header.setBorder(new EmptyBorder(18, 24, 18, 24));
        header.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE, 108));

        JPanel titleBox = createPlainPanel();
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Administrator Dashboard");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setForeground(TEXT_DARK);

        JLabel subtitle = new JLabel("Manage system categories and monitor all student accounts");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setForeground(TEXT_MUTED);

        titleBox.add(Box.createVerticalGlue());
        titleBox.add(title);
        titleBox.add(Box.createVerticalStrut(4));
        titleBox.add(subtitle);
        titleBox.add(Box.createVerticalGlue());

        JPanel statsGrid = createPlainPanel();
        statsGrid.setLayout(new GridLayout(1, 3, 10, 0));
        statsGrid.add(createStatPill("Registered Students", totalStudentsValue));
        statsGrid.add(createStatPill("Total Transactions", totalTxValue));
        statsGrid.add(createStatPill("Active Categories", totalCategoriesValue));

        header.add(titleBox, BorderLayout.CENTER);
        header.add(statsGrid, BorderLayout.EAST);
        return header;
    }

    private JPanel createStatPill(String labelText, JLabel valueLabel) {
        RoundedPanel pill = new RoundedPanel(MINT_PALE, BORDER, 14);
        pill.setLayout(new BoxLayout(pill, BoxLayout.Y_AXIS));
        pill.setBorder(new EmptyBorder(8, 12, 8, 12));
        pill.setPreferredSize(new Dimension(142, 68));

        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        valueLabel.setForeground(MINT_DARK);
        valueLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel label = new JLabel(labelText, SwingConstants.CENTER);
        label.setFont(new Font("SansSerif", Font.PLAIN, 11));
        label.setForeground(TEXT_MUTED);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);

        pill.add(Box.createVerticalGlue());
        pill.add(valueLabel);
        pill.add(Box.createVerticalStrut(2));
        pill.add(label);
        pill.add(Box.createVerticalGlue());
        return pill;
    }

    // ==================== 2. CATEGORY MANAGEMENT CARD ====================

    private JPanel buildCategoryCard() {
        RoundedPanel card = new RoundedPanel(CARD_WHITE, BORDER, 20);
        card.setLayout(new BorderLayout(22, 0));
        card.setBorder(new EmptyBorder(18, 22, 20, 22));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 265));

        // Left: Add new category form
        JPanel leftForm = createPlainPanel();
        leftForm.setLayout(new BoxLayout(leftForm, BoxLayout.Y_AXIS));
        leftForm.setPreferredSize(new Dimension(295, 220));

        JLabel sectionTitle = new JLabel("Category Management");
        sectionTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        sectionTitle.setForeground(TEXT_DARK);
        sectionTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel hint = new JLabel("Add or remove budget & transaction categories:");
        hint.setFont(new Font("SansSerif", Font.PLAIN, 12));
        hint.setForeground(TEXT_MUTED);
        hint.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel nameLbl = new JLabel("Category Name");
        nameLbl.setFont(new Font("SansSerif", Font.BOLD, 11));
        nameLbl.setForeground(TEXT_MUTED);
        nameLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        newCategoryField.setMaximumSize(new Dimension(295, 36));
        newCategoryField.setPreferredSize(new Dimension(295, 36));
        newCategoryField.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel typeLbl = new JLabel("Category Type");
        typeLbl.setFont(new Font("SansSerif", Font.BOLD, 11));
        typeLbl.setForeground(TEXT_MUTED);
        typeLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        categoryTypeCombo.setMaximumSize(new Dimension(295, 36));
        categoryTypeCombo.setPreferredSize(new Dimension(295, 36));
        categoryTypeCombo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel btnRow = createPlainPanel();
        btnRow.setLayout(new GridLayout(1, 2, 10, 0));
        btnRow.setMaximumSize(new Dimension(295, 38));
        btnRow.setPreferredSize(new Dimension(295, 38));
        btnRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton addCatBtn = new JButton("Add Category");
        JButton deleteCatBtn = new JButton("Delete Selected");
        styleCustomButton(addCatBtn, MINT_DARK, Color.WHITE, MINT_DARK);
        styleCustomButton(deleteCatBtn, DANGER_BG, DANGER_TEXT, DANGER_BORDER);

        addCatBtn.addActionListener(e -> handleAddCategory());
        deleteCatBtn.addActionListener(e -> handleDeleteCategory());

        btnRow.add(addCatBtn);
        btnRow.add(deleteCatBtn);

        leftForm.add(sectionTitle);
        leftForm.add(Box.createVerticalStrut(3));
        leftForm.add(hint);
        leftForm.add(Box.createVerticalStrut(12));
        leftForm.add(nameLbl);
        leftForm.add(Box.createVerticalStrut(4));
        leftForm.add(newCategoryField);
        leftForm.add(Box.createVerticalStrut(10));
        leftForm.add(typeLbl);
        leftForm.add(Box.createVerticalStrut(4));
        leftForm.add(categoryTypeCombo);
        leftForm.add(Box.createVerticalStrut(14));
        leftForm.add(btnRow);

        // Right: Categories Table
        categoryTableModel = new DefaultTableModel(new String[]{"Type", "Category Name"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        categoryTable = new JTable(categoryTableModel);
        styleTable(categoryTable, true);
        categoryTable.getColumnModel().getColumn(0).setPreferredWidth(130);
        categoryTable.getColumnModel().getColumn(0).setMaxWidth(170);
        categoryTable.getColumnModel().getColumn(1).setPreferredWidth(320);

        JScrollPane catScroll = createCleanTableScroll(categoryTable);
        catScroll.setPreferredSize(new Dimension(400, 210));

        card.add(leftForm, BorderLayout.WEST);
        card.add(catScroll, BorderLayout.CENTER);
        return card;
    }

    // ==================== 3. STUDENT DIRECTORY CARD ====================

    private JPanel buildStudentDirectoryCard() {
        RoundedPanel card = new RoundedPanel(CARD_WHITE, BORDER, 20);
        card.setLayout(new BorderLayout(10, 12));
        card.setBorder(new EmptyBorder(18, 22, 20, 22));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Top Header + Search Bar
        JPanel topHeader = createPlainPanel();
        topHeader.setLayout(new BorderLayout(12, 0));

        JPanel leftTitle = createPlainPanel();
        leftTitle.setLayout(new BoxLayout(leftTitle, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("All Students Overview");
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        title.setForeground(TEXT_DARK);

        JLabel sub = new JLabel("Double-click a student row or click 'Inspect Student' to view detailed records");
        sub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        sub.setForeground(TEXT_MUTED);

        leftTitle.add(title);
        leftTitle.add(Box.createVerticalStrut(3));
        leftTitle.add(sub);

        JPanel searchPanel = createPlainPanel();
        searchPanel.setLayout(new FlowLayout(FlowLayout.RIGHT, 8, 0));

        JLabel searchLbl = new JLabel("Search ID / Name:");
        searchLbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        searchLbl.setForeground(TEXT_DARK);

        searchStudentField.setPreferredSize(new Dimension(175, 36));

        JButton inspectBtn = new JButton("Inspect Student");
        inspectBtn.setPreferredSize(new Dimension(140, 36));
        styleCustomButton(inspectBtn, MINT_PALE, MINT_DARK, BORDER);
        inspectBtn.addActionListener(e -> inspectSelectedStudent());

        searchPanel.add(searchLbl);
        searchPanel.add(searchStudentField);
        searchPanel.add(inspectBtn);

        topHeader.add(leftTitle, BorderLayout.WEST);
        topHeader.add(searchPanel, BorderLayout.EAST);

        // Students Table
        String[] cols = {
            "User ID", "Student Name", "Total Income (RM)",
            "Total Expense (RM)", "Net Balance (RM)", "Pet Status"
        };

        studentTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        studentTable = new JTable(studentTableModel);
        styleTable(studentTable, false);

        studentSorter = new TableRowSorter<>(studentTableModel);
        studentTable.setRowSorter(studentSorter);

        searchStudentField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                applyStudentFilter();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                applyStudentFilter();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                applyStudentFilter();
            }
        });

        studentTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && studentTable.getSelectedRow() != -1) {
                    inspectSelectedStudent();
                }
            }
        });

        JScrollPane tableScroll = createCleanTableScroll(studentTable);
        tableScroll.setPreferredSize(new Dimension(700, 215));

        card.add(topHeader, BorderLayout.NORTH);
        card.add(tableScroll, BorderLayout.CENTER);
        return card;
    }

    // ==================== 4. BOTTOM ACTION ROW ====================

   private JPanel buildBottomActionRow() {
        JPanel row = createPlainPanel();
        row.setLayout(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setBorder(new EmptyBorder(2, 0, 4, 2));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));

        JButton exportBtn = new JButton("Export Admin Report (.txt)");
        exportBtn.setPreferredSize(new Dimension(205, 40));
        styleCustomButton(exportBtn, CARD_WHITE, TEXT_DARK, BORDER);

        JButton refreshBtn = new JButton("Refresh All Data");
        refreshBtn.setPreferredSize(new Dimension(165, 40));
        styleCustomButton(refreshBtn, MINT_DARK, Color.WHITE, MINT_DARK);

        exportBtn.addActionListener(e -> exportAdminReport());
        refreshBtn.addActionListener(e -> {
            CloudSyncService.pullAllFromCloud();
            userManager.loadUsers();
            txManager.loadAll();
            petManager.load();
            refreshAllData();
            MintDialog.showMessageDialog(this, "All student and category data refreshed from cloud!", "Refreshed", MintDialog.INFORMATION_MESSAGE);
        });
        row.add(exportBtn);
        row.add(refreshBtn);
        return row;
    }

    // ==================== DATA & LOGIC METHODS ====================

    private void refreshAllData() {
        loadCategoriesToTable();
        loadStudentsToTable();
        totalCategoriesValue.setText(String.valueOf(categoryTableModel.getRowCount()));
        totalStudentsValue.setText(String.valueOf(studentTableModel.getRowCount()));
        totalTxValue.setText(String.valueOf(txManager.getTransactionCount()));
    }

    private void loadStudentsToTable() {
        studentTableModel.setRowCount(0);
        User[] users = userManager.getUsers();
        int count = userManager.getUserCount();

        for (int i = 0; i < count; i++) {
            User u = users[i];
            if (u != null && "STUDENT".equalsIgnoreCase(u.getRole())) {
                String uid = u.getUserId();
                double income = txManager.calculateTotalIncome(uid);
                double expense = txManager.calculateTotalExpense(uid);
                double balance = txManager.calculateNetBalance(uid);

                Pet pet = petManager.findByUserId(uid);
                String petSummary = (pet == null)
                        ? "No Pet Yet"
                        : pet.getName() + " (" + pet.getCoins() + " coins)";

                studentTableModel.addRow(new Object[]{
                    uid,
                    u.getName(),
                    String.format(Locale.US, "%.2f", income),
                    String.format(Locale.US, "%.2f", expense),
                    String.format(Locale.US, "%.2f", balance),
                    petSummary
                });
            }
        }
    }

    private void applyStudentFilter() {
        String text = searchStudentField.getText().trim();
        if (text.isEmpty()) {
            studentSorter.setRowFilter(null);
        } else {
            studentSorter.setRowFilter(RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(text), 0, 1));
        }
    }

    private void inspectSelectedStudent() {
        int viewRow = studentTable.getSelectedRow();
        if (viewRow == -1) {
            MintDialog.showMessageDialog(this, "Please select a student from the table first.", "No Selection", MintDialog.WARNING_MESSAGE);
            return;
        }

        int modelRow = studentTable.convertRowIndexToModel(viewRow);
        String studentId = studentTableModel.getValueAt(modelRow, 0).toString();
        String studentName = studentTableModel.getValueAt(modelRow, 1).toString();

        Transaction[] txs = txManager.getTransactionsByUser(studentId);
        Budget[] budgets = txManager.getBudgetsByUser(studentId);
        Pet pet = petManager.findByUserId(studentId);

        StringBuilder sb = new StringBuilder();
        sb.append("Student ID: ").append(studentId).append("  |  Name: ").append(studentName).append("\n");
        sb.append("Total Income : RM ").append(String.format(Locale.US, "%.2f", txManager.calculateTotalIncome(studentId))).append("\n");
        sb.append("Total Expense: RM ").append(String.format(Locale.US, "%.2f", txManager.calculateTotalExpense(studentId))).append("\n");
        sb.append("Net Balance  : RM ").append(String.format(Locale.US, "%.2f", txManager.calculateNetBalance(studentId))).append("\n");

        if (pet != null) {
            sb.append("Companion Pet: ").append(pet.getName())
              .append(" | Health: ").append(pet.getHealth())
              .append(" | Coins: ").append(pet.getCoins()).append("\n");
        }

        sb.append("\n--- Active Budgets (").append(budgets.length).append(") ---\n");
        if (budgets.length == 0) {
            sb.append("No budgets configured.\n");
        } else {
            for (Budget b : budgets) {
                sb.append("• ").append(b.getCategory())
                  .append(": Spent RM ").append(String.format(Locale.US, "%.2f", b.getSpentAmount()))
                  .append(" / Limit RM ").append(String.format(Locale.US, "%.2f", b.getLimitAmount())).append("\n");
            }
        }

        sb.append("\n--- Recent Transactions (").append(txs.length).append(") ---\n");
        if (txs.length == 0) {
            sb.append("No transactions recorded.\n");
        } else {
            int start = Math.max(0, txs.length - 10);
            for (int i = txs.length - 1; i >= start; i--) {
                Transaction t = txs[i];
                String sign = (t instanceof Income) ? "+" : "-";
                sb.append(t.getDate()).append(" | ")
                  .append(t.getCategory()).append(" | ")
                  .append(sign).append("RM ").append(String.format(Locale.US, "%.2f", t.getAmount()))
                  .append(" (").append(t.getNote()).append(")\n");
            }
        }

        MintDialog.showMessageDialog(this, sb.toString(), "Student Details - " + studentId, MintDialog.INFORMATION_MESSAGE);
    }

    // ==================== CATEGORY FILE PERSISTENCE ====================

    private void ensureDefaultCategories() {
        File file = new File(CATEGORY_FILE);
        if (!file.exists()) {
            new File("data").mkdirs();
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
                writer.write("EXPENSE|Food");
                writer.newLine();
                writer.write("EXPENSE|Transport");
                writer.newLine();
                writer.write("EXPENSE|Study & Books");
                writer.newLine();
                writer.write("EXPENSE|Utilities & Rent");
                writer.newLine();
                writer.write("EXPENSE|Entertainment");
                writer.newLine();
                writer.write("INCOME|Allowance");
                writer.newLine();
                writer.write("INCOME|Part-time Job");
                writer.newLine();
                writer.write("INCOME|Scholarship / Loan");
                writer.newLine();
            } catch (IOException e) {
                System.err.println("Could not initialize categories.txt: " + e.getMessage());
            }
        }
    }

    private void loadCategoriesToTable() {
        categoryTableModel.setRowCount(0);
        File file = new File(CATEGORY_FILE);
        if (!file.exists()) {
            return;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || !trimmed.contains("|")) {
                    continue;
                }
                String[] parts = trimmed.split("\\|", 2);
                categoryTableModel.addRow(new Object[]{parts[0].trim(), parts[1].trim()});
            }
        } catch (IOException e) {
            System.err.println("Could not read categories.txt: " + e.getMessage());
        }
    }

    private void saveCategoriesFromTable() {
        int count = categoryTableModel.getRowCount();
        String[] lines = new String[count];
        for (int i = 0; i < count; i++) {
            String type = categoryTableModel.getValueAt(i, 0).toString();
            String name = categoryTableModel.getValueAt(i, 1).toString();
            lines[i] = type + "|" + name;
        }
        FileManager.writeLines(CATEGORY_FILE, lines, count);
    }

    private void handleAddCategory() {
        String name = newCategoryField.getText().trim();
        String type = (String) categoryTypeCombo.getSelectedItem();

        if (name.isEmpty()) {
            MintDialog.showMessageDialog(this, "Please enter a category name.", "Validation", MintDialog.WARNING_MESSAGE);
            return;
        }
        if (name.contains("|")) {
            MintDialog.showMessageDialog(this, "Category name cannot contain '|'.", "Validation", MintDialog.WARNING_MESSAGE);
            return;
        }

        for (int i = 0; i < categoryTableModel.getRowCount(); i++) {
            String existingType = categoryTableModel.getValueAt(i, 0).toString();
            String existingName = categoryTableModel.getValueAt(i, 1).toString();
            if (existingType.equalsIgnoreCase(type) && existingName.equalsIgnoreCase(name)) {
                MintDialog.showMessageDialog(this, "This category already exists under " + type + ".", "Duplicate", MintDialog.WARNING_MESSAGE);
                return;
            }
        }

        categoryTableModel.addRow(new Object[]{type, name});
        saveCategoriesFromTable();
        newCategoryField.setText("");
        totalCategoriesValue.setText(String.valueOf(categoryTableModel.getRowCount()));
    }

    private void handleDeleteCategory() {
        int selectedRow = categoryTable.getSelectedRow();
        if (selectedRow == -1) {
            MintDialog.showMessageDialog(this, "Select a category row to delete.", "No Selection", MintDialog.WARNING_MESSAGE);
            return;
        }
        String catName = categoryTableModel.getValueAt(selectedRow, 1).toString();
        categoryTableModel.removeRow(selectedRow);
        saveCategoriesFromTable();
        totalCategoriesValue.setText(String.valueOf(categoryTableModel.getRowCount()));
        MintDialog.showMessageDialog(this, "Deleted category '" + catName + "'.", "Category Deleted", MintDialog.INFORMATION_MESSAGE);
    }

    private void exportAdminReport() {
        new File("data").mkdirs();
        String fileName = "data/report_admin.txt";
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            writer.write("==========================================");
            writer.newLine();
            writer.write("MyLoanPal - System Administrator Report");
            writer.newLine();
            writer.write("Generated at: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            writer.newLine();
            writer.write("==========================================");
            writer.newLine();
            writer.write("Registered Students: " + studentTableModel.getRowCount());
            writer.newLine();
            writer.write("Total Transactions : " + txManager.getTransactionCount());
            writer.newLine();
            writer.write("Active Categories  : " + categoryTableModel.getRowCount());
            writer.newLine();
            writer.newLine();
            writer.write("--- Student Summary ---");
            writer.newLine();

            for (int i = 0; i < studentTableModel.getRowCount(); i++) {
                writer.write(String.format(
                        "%s | %-15s | Income: RM %8s | Expense: RM %8s | Balance: RM %8s | Pet: %s",
                        studentTableModel.getValueAt(i, 0),
                        studentTableModel.getValueAt(i, 1),
                        studentTableModel.getValueAt(i, 2),
                        studentTableModel.getValueAt(i, 3),
                        studentTableModel.getValueAt(i, 4),
                        studentTableModel.getValueAt(i, 5)));
                writer.newLine();
            }

            MintDialog.showMessageDialog(this, "Report exported successfully to:\n" + fileName, "Export Complete", MintDialog.INFORMATION_MESSAGE);
        } catch (IOException e) {
            MintDialog.showMessageDialog(this, "Failed to export report: " + e.getMessage(), "Export Error", MintDialog.WARNING_MESSAGE);
        }
    }

    // ==================== UI STYLING HELPERS ====================

    private JPanel createPlainPanel() {
        JPanel p = new JPanel() {
            @Override
            public void setBorder(Border border) {
                // Block MintTheme from adding extra borders
            }
        };
        p.setOpaque(false);
        return p;
    }

    private JTextField createCleanTextField() {
        final Border fixedBorder = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                new EmptyBorder(5, 10, 5, 10));

        JTextField field = new JTextField() {
            @Override
            public void setBorder(Border border) {
                super.setBorder(fixedBorder);
            }
        };
        field.setFont(new Font("SansSerif", Font.PLAIN, 13));
        field.setForeground(TEXT_DARK);
        field.setBackground(SOFT_BG);
        field.setCaretColor(MINT_DARK);
        field.setBorder(fixedBorder);
        return field;
    }

    private JComboBox<String> createCleanComboBox(String[] items) {
        final Border fixedBorder = BorderFactory.createLineBorder(BORDER, 1);

        JComboBox<String> box = new JComboBox<String>(items) {
            @Override
            public void setBorder(Border border) {
                super.setBorder(fixedBorder);
            }
        };
        box.setFont(new Font("SansSerif", Font.PLAIN, 13));
        box.setForeground(TEXT_DARK);
        box.setBackground(SOFT_BG);
        box.setOpaque(true);
        box.setFocusable(false);
        box.setBorder(fixedBorder);

        box.setUI(new BasicComboBoxUI() {
            @Override
            public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
                g.setColor(SOFT_BG);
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
                        g2.setColor(SOFT_BG);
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
                arrow.setPreferredSize(new Dimension(30, 34));
                arrow.setBorder(BorderFactory.createEmptyBorder());
                arrow.setContentAreaFilled(false);
                arrow.setFocusPainted(false);
                arrow.setFocusPainted(false);
                return arrow;
            }
        });

        box.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel lbl = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                lbl.setFont(new Font("SansSerif", Font.PLAIN, 13));
                lbl.setBorder(new EmptyBorder(6, 10, 6, 10));
                if (isSelected) {
                    lbl.setBackground(MINT_PALE);
                    lbl.setForeground(MINT_DARK);
                } else {
                    lbl.setBackground(Color.WHITE);
                    lbl.setForeground(TEXT_DARK);
                }
                return lbl;
            }
        });
        return box;
    }

    private void styleCustomButton(JButton btn, Color bg, Color fg, Color borderColor) {
        final Border fixedBorder = new EmptyBorder(6, 14, 6, 14);
        btn.setUI(new BasicButtonUI());
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setForeground(fg);
        btn.setBackground(bg);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(fixedBorder);

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.repaint();
            }
        });

        btn.setUI(new BasicButtonUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = c.getWidth();
                int h = c.getHeight();
                Color fill = bg;
                if (btn.getModel().isPressed()) {
                    fill = bg.darker();
                } else if (btn.getModel().isRollover()) {
                    fill = bg.equals(CARD_WHITE) ? MINT_PALE : bg.brighter();
                }
                g2.setColor(fill);
                g2.fillRoundRect(0, 0, w - 1, h - 1, 12, 12);
                g2.setColor(borderColor);
                g2.drawRoundRect(0, 0, w - 1, h - 1, 12, 12);
                g2.dispose();
                super.paint(g, c);
            }
        });
    }

    private JScrollPane createCleanTableScroll(JTable table) {
        final Border fixedBorder = BorderFactory.createLineBorder(BORDER, 1);
        JScrollPane scroll = new JScrollPane(table) {
            @Override
            public void setBorder(Border border) {
                super.setBorder(fixedBorder);
            }
        };
        scroll.setBorder(fixedBorder);
        scroll.getViewport().setBackground(Color.WHITE);
        styleScrollBar(scroll);
        return scroll;
    }

    private void styleScrollBar(JScrollPane scroll) {
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(8, 0));
        scroll.getVerticalScrollBar().setUI(new BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                this.thumbColor = new Color(185, 206, 190);
                this.trackColor = PAGE_BG;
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
                JButton btn = new JButton();
                btn.setPreferredSize(new Dimension(0, 0));
                return btn;
            }
        });
    }

    private void styleTable(JTable table, boolean isCategoryTable) {
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setForeground(TEXT_DARK);
        table.setRowHeight(32);
        table.setShowGrid(true);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(true);
        table.setGridColor(BORDER);
        table.setSelectionBackground(MINT_PALE);
        table.setSelectionForeground(TEXT_DARK);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setIntercellSpacing(new Dimension(1, 1));
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setPreferredSize(new Dimension(0, 36));
        header.setReorderingAllowed(false);
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable tbl, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                JLabel lbl = new JLabel(value == null ? "" : value.toString());
                lbl.setOpaque(true);
                lbl.setBackground(TABLE_HEADER_BG);
                lbl.setForeground(TEXT_DARK);
                lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
                int rightBorder = (col < tbl.getColumnCount() - 1) ? 1 : 0;
                lbl.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, rightBorder, BORDER),
                        new EmptyBorder(0, 12, 0, 12)));
                return lbl;
            }
        });

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable tbl, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(
                        tbl, value, isSelected, hasFocus, row, col);
                lbl.setBorder(new EmptyBorder(0, 12, 0, 12));
                lbl.setFont(new Font("SansSerif", Font.PLAIN, 13));

                if (isSelected) {
                    lbl.setBackground(MINT_PALE);
                } else {
                    lbl.setBackground(row % 2 == 0 ? Color.WHITE : ROW_ALT);
                }

                String text = (value == null) ? "" : value.toString();

                if (isCategoryTable && col == 0) {
                    lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
                    lbl.setForeground("INCOME".equalsIgnoreCase(text) ? MINT_DARK : new Color(180, 110, 65));
                } else if (!isCategoryTable && col == 0) {
                    lbl.setFont(new Font("SansSerif", Font.BOLD, 13));
                    lbl.setForeground(MINT_DARK);
                } else if (!isCategoryTable && col == 4) {
                    lbl.setFont(new Font("SansSerif", Font.BOLD, 13));
                    lbl.setForeground(text.startsWith("-") ? DANGER_TEXT : MINT_DARK);
                } else {
                    lbl.setForeground(TEXT_DARK);
                }

                if (!isCategoryTable && (col == 2 || col == 3 || col == 4)) {
                    lbl.setHorizontalAlignment(SwingConstants.RIGHT);
                } else {
                    lbl.setHorizontalAlignment(SwingConstants.LEFT);
                }

                return lbl;
            }
        });
    }
    // ==================== CUSTOM ROUNDED CARD PANEL ====================

    private static class RoundedPanel extends JPanel {
        private final Color fillColor;
        private final Color borderColor;
        private final int radius;

        public RoundedPanel(Color fillColor, Color borderColor, int radius) {
            this.fillColor = fillColor;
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
            int w = getWidth();
            int h = getHeight();
            g2.setColor(fillColor);
            g2.fillRoundRect(0, 0, w - 1, h - 1, radius, radius);
            g2.setColor(borderColor);
            g2.drawRoundRect(0, 0, w - 1, h - 1, radius, radius);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private class ScrollablePagePanel extends JPanel implements javax.swing.Scrollable {
        public ScrollablePagePanel() {
            setOpaque(true);
            setBackground(PAGE_BG);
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
            return 60;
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