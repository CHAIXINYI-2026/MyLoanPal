
package myloanpal;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.YearMonth;

public class TransactionManager {

    private static final int MAX_TRANSACTIONS = 1000;
    private static final int MAX_BUDGETS = 100;
    private static final int MAX_SAVINGS_POOLS = 100;
    private static final int MAX_MONTHLY_BUDGET_RECORDS = 5000;

    private Transaction[] transactions;
    private int transactionCount;

    private Budget[] budgets;
    private int budgetCount;

    private SavingsPool[] savingsPools;
    private int savingsPoolCount;

    // Monthly Budget History
    private String[] monthlyBudgetUsers;
    private String[] monthlyBudgetCategories;
    private String[] monthlyBudgetMonths;
    private double[] monthlyBudgetAmounts;
    private int monthlyBudgetCount;

    public TransactionManager() {
        this.transactions = new Transaction[MAX_TRANSACTIONS];
        this.transactionCount = 0;

        this.budgets = new Budget[MAX_BUDGETS];
        this.budgetCount = 0;

        this.savingsPools = new SavingsPool[MAX_SAVINGS_POOLS];
        this.savingsPoolCount = 0;

        this.monthlyBudgetUsers = new String[MAX_MONTHLY_BUDGET_RECORDS];
        this.monthlyBudgetCategories = new String[MAX_MONTHLY_BUDGET_RECORDS];
        this.monthlyBudgetMonths = new String[MAX_MONTHLY_BUDGET_RECORDS];
        this.monthlyBudgetAmounts = new double[MAX_MONTHLY_BUDGET_RECORDS];
        this.monthlyBudgetCount = 0;
    }

    // ==================== TRANSACTIONS ====================

    public void addTransaction(Transaction tx) throws InvalidInputException {
        if (tx == null) {
            throw new InvalidInputException("Transaction cannot be null.");
        }

        if (transactionCount >= MAX_TRANSACTIONS) {
            throw new InvalidInputException("Maximum transaction storage limit reached.");
        }

        transactions[transactionCount] = tx;
        transactionCount++;

        if (tx instanceof Expense) {
            recalculateBudgetsForUser(tx.getUserId());
        }
    }

    public boolean tryAddTransactionFromStrings(
            String type, String date, String category,
            String amountStr, String note, String userId)
            throws InvalidInputException {

        if (type == null || type.trim().isEmpty()) {
            throw new InvalidInputException("Transaction type cannot be empty.");
        }

        if (amountStr == null || amountStr.trim().isEmpty()) {
            throw new InvalidInputException("Amount cannot be empty.");
        }

        double amount;

        try {
            amount = Double.parseDouble(amountStr.trim());
        } catch (NumberFormatException e) {
            throw new InvalidInputException("Amount must be a valid number.");
        }

        String t = type.trim().toUpperCase();
        Transaction tx;

        if ("I".equals(t) || "INCOME".equals(t)) {
            tx = new Income(date, category, amount, note, userId);
        } else if ("E".equals(t) || "EXPENSE".equals(t)) {
            tx = new Expense(date, category, amount, note, userId);
        } else {
            throw new InvalidInputException(
                    "Transaction type must be Income (I) or Expense (E).");
        }

        addTransaction(tx);
        return true;
    }

    public boolean removeTransactionByIndex(int index)
            throws InvalidInputException {

        if (index < 0 || index >= transactionCount) {
            throw new InvalidInputException("Invalid transaction index: " + index);
        }

        String affectedUser = transactions[index].getUserId();

        for (int i = index; i < transactionCount - 1; i++) {
            transactions[i] = transactions[i + 1];
        }

        transactions[transactionCount - 1] = null;
        transactionCount--;

        recalculateBudgetsForUser(affectedUser);

        return true;
    }

    public Transaction[] getTransactionsByUser(String userId) {
        String target = (userId == null) ? "" : userId.trim();

        int matchCount = 0;

        for (int i = 0; i < transactionCount; i++) {
            if (transactions[i].getUserId().equalsIgnoreCase(target)) {
                matchCount++;
            }
        }

        Transaction[] result = new Transaction[matchCount];
        int idx = 0;

        for (int i = 0; i < transactionCount; i++) {
            if (transactions[i].getUserId().equalsIgnoreCase(target)) {
                result[idx++] = transactions[i];
            }
        }

        return result;
    }

    public Transaction[] getAllTransactions() {
        Transaction[] copy = new Transaction[transactionCount];

        for (int i = 0; i < transactionCount; i++) {
            copy[i] = transactions[i];
        }

        return copy;
    }

    public int getTransactionCount() {
        return transactionCount;
    }

    public double calculateNetBalance(String userId) {
        String target = (userId == null) ? "" : userId.trim();
        double balance = 0.0;

        for (int i = 0; i < transactionCount; i++) {
            if (transactions[i].getUserId().equalsIgnoreCase(target)) {
                balance += transactions[i].getSignedAmount();
            }
        }

        return balance;
    }

    public double calculateTotalIncome(String userId) {
        String target = (userId == null) ? "" : userId.trim();
        double total = 0.0;

        for (int i = 0; i < transactionCount; i++) {
            if (transactions[i].getUserId().equalsIgnoreCase(target)
                    && transactions[i] instanceof Income) {
                total += transactions[i].getAmount();
            }
        }

        return total;
    }

    public double calculateTotalExpense(String userId) {
        String target = (userId == null) ? "" : userId.trim();
        double total = 0.0;

        for (int i = 0; i < transactionCount; i++) {
            if (transactions[i].getUserId().equalsIgnoreCase(target)
                    && transactions[i] instanceof Expense) {
                total += transactions[i].getAmount();
            }
        }

        return total;
    }

    // ==================== BUDGETS ====================

    public void setOrUpdateBudget(
            String userId, String category, double limitAmount)
            throws InvalidInputException {

        if (userId == null || userId.trim().isEmpty()) {
            throw new InvalidInputException("User ID cannot be empty.");
        }

        if (category == null || category.trim().isEmpty()) {
            throw new InvalidInputException("Category cannot be empty.");
        }

        if (Double.isNaN(limitAmount)
                || Double.isInfinite(limitAmount)
                || limitAmount <= 0) {
            throw new InvalidInputException("Budget limit must be a positive number.");
        }

        String u = userId.trim();
        String c = category.trim();
        String currentMonth = YearMonth.now().toString();

        boolean found = false;

        for (int i = 0; i < budgetCount; i++) {
            if (budgets[i].getUserId().equalsIgnoreCase(u)
                    && budgets[i].getCategory().equalsIgnoreCase(c)) {

                budgets[i].setLimitAmount(limitAmount);
                found = true;
                break;
            }
        }

        if (!found) {
            if (budgetCount >= MAX_BUDGETS) {
                throw new InvalidInputException(
                        "Maximum budget storage limit reached.");
            }

            budgets[budgetCount++] = new Budget(u, c, limitAmount);
        }

        // Save the latest budget amount for this month.
        saveMonthlyBudgetRecord(u, c, currentMonth, limitAmount);

        recalculateBudgetsForUser(u);
    }

    public void recalculateBudgetsForUser(String userId) {
        String target = (userId == null) ? "" : userId.trim();
        String currentMonth = YearMonth.now().toString();

        for (int b = 0; b < budgetCount; b++) {
            if (budgets[b].getUserId().equalsIgnoreCase(target)) {

                budgets[b].resetSpending();

                for (int t = 0; t < transactionCount; t++) {
                    Transaction tx = transactions[t];

                    if (tx.getUserId().equalsIgnoreCase(target)
                            && tx instanceof Expense
                            && tx.getCategory().equalsIgnoreCase(
                                    budgets[b].getCategory())
                            && extractYearMonth(tx.getDate()).equals(currentMonth)) {

                        try {
                            budgets[b].addSpending(tx.getAmount());
                        } catch (InvalidInputException e) {
                            System.err.println(
                                    "[Budget Calculation Error] " + e.getMessage());
                        }
                    }
                }
            }
        }
    }

    public Budget[] getBudgetsByUser(String userId) {
        String target = (userId == null) ? "" : userId.trim();

        int matchCount = 0;

        for (int i = 0; i < budgetCount; i++) {
            if (budgets[i].getUserId().equalsIgnoreCase(target)) {
                matchCount++;
            }
        }

        Budget[] result = new Budget[matchCount];
        int idx = 0;

        for (int i = 0; i < budgetCount; i++) {
            if (budgets[i].getUserId().equalsIgnoreCase(target)) {
                result[idx++] = budgets[i];
            }
        }

        return result;
    }

    public Budget[] getAllBudgets() {
        Budget[] copy = new Budget[budgetCount];

        for (int i = 0; i < budgetCount; i++) {
            copy[i] = budgets[i];
        }

        return copy;
    }

    public int getBudgetCount() {
        return budgetCount;
    }

    // ==================== MONTHLY BUDGET HISTORY ====================

    private void saveMonthlyBudgetRecord(
            String userId, String category, String month, double amount)
            throws InvalidInputException {

        for (int i = 0; i < monthlyBudgetCount; i++) {

            if (monthlyBudgetUsers[i].equalsIgnoreCase(userId)
                    && monthlyBudgetCategories[i].equalsIgnoreCase(category)
                    && monthlyBudgetMonths[i].equals(month)) {

                // Update the same category in the same month.
                monthlyBudgetAmounts[i] = amount;
                return;
            }
        }

        if (monthlyBudgetCount >= MAX_MONTHLY_BUDGET_RECORDS) {
            throw new InvalidInputException(
                    "Monthly budget storage limit reached.");
        }

        monthlyBudgetUsers[monthlyBudgetCount] = userId;
        monthlyBudgetCategories[monthlyBudgetCount] = category;
        monthlyBudgetMonths[monthlyBudgetCount] = month;
        monthlyBudgetAmounts[monthlyBudgetCount] = amount;

        monthlyBudgetCount++;
    }

    public double getMonthlyBudgetTotal(String userId, String month) {
        if (userId == null || userId.trim().isEmpty()
                || month == null || month.trim().isEmpty()) {
            return 0.0;
        }

        String targetUser = userId.trim();
        YearMonth targetMonth;

        try {
            targetMonth = YearMonth.parse(month.trim());
        } catch (Exception e) {
            return 0.0;
        }

        String[] categories =
                new String[MAX_MONTHLY_BUDGET_RECORDS];

        String[] latestMonths =
                new String[MAX_MONTHLY_BUDGET_RECORDS];

        double[] latestAmounts =
                new double[MAX_MONTHLY_BUDGET_RECORDS];

        int categoryCount = 0;

        for (int i = 0; i < monthlyBudgetCount; i++) {

            if (!monthlyBudgetUsers[i].equalsIgnoreCase(targetUser)) {
                continue;
            }

            YearMonth recordMonth;

            try {
                recordMonth = YearMonth.parse(monthlyBudgetMonths[i]);
            } catch (Exception e) {
                continue;
            }

            // Ignore records after the requested month.
            if (recordMonth.isAfter(targetMonth)) {
                continue;
            }

            int categoryIndex = -1;

            for (int j = 0; j < categoryCount; j++) {
                if (categories[j].equalsIgnoreCase(
                        monthlyBudgetCategories[i])) {
                    categoryIndex = j;
                    break;
                }
            }

            if (categoryIndex == -1) {
                categories[categoryCount] =
                        monthlyBudgetCategories[i];

                latestMonths[categoryCount] =
                        monthlyBudgetMonths[i];

                latestAmounts[categoryCount] =
                        monthlyBudgetAmounts[i];

                categoryCount++;

            } else {

                YearMonth oldMonth =
                        YearMonth.parse(latestMonths[categoryIndex]);

                // Use the latest budget record before or on target month.
                if (recordMonth.isAfter(oldMonth)) {
                    latestMonths[categoryIndex] =
                            monthlyBudgetMonths[i];

                    latestAmounts[categoryIndex] =
                            monthlyBudgetAmounts[i];
                }
            }
        }

        double total = 0.0;

        for (int i = 0; i < categoryCount; i++) {
            total += latestAmounts[i];
        }

        return total;
    }

    private String[] getMonthlyBudgetLines() {
        String[] lines = new String[monthlyBudgetCount];

        for (int i = 0; i < monthlyBudgetCount; i++) {
            String amount = String.format(
                    java.util.Locale.US, "%.2f",
                    monthlyBudgetAmounts[i]);

            lines[i] = monthlyBudgetUsers[i] + "|"
                    + monthlyBudgetCategories[i] + "|"
                    + monthlyBudgetMonths[i] + "|"
                    + amount;
        }

        return lines;
    }

    public void loadMonthlyBudgetFromLine(String line) {
        if (line == null || line.trim().isEmpty()) {
            return;
        }

        String[] parts = line.split("\\|", -1);

        if (parts.length != 4) {
            System.err.println("[Monthly Budget Load Error] Invalid record.");
            return;
        }

        try {
            String user = parts[0].trim();
            String category = parts[1].trim();
            String month = parts[2].trim();
            double amount = Double.parseDouble(parts[3].trim());

            if (user.isEmpty() || category.isEmpty()) {
                return;
            }

            YearMonth.parse(month);

            if (Double.isNaN(amount)
                    || Double.isInfinite(amount)
                    || amount <= 0) {
                return;
            }

            saveMonthlyBudgetRecord(user, category, month, amount);

        } catch (Exception e) {
            System.err.println(
                    "[Monthly Budget Load Error] " + e.getMessage());
        }
    }

    // ==================== SAVINGS POOLS ====================

    public void addSavingsPool(SavingsPool pool)
            throws InvalidInputException {

        if (pool == null) {
            throw new InvalidInputException("SavingsPool cannot be null.");
        }

        if (savingsPoolCount >= MAX_SAVINGS_POOLS) {
            throw new InvalidInputException(
                    "Maximum savings pool limit reached.");
        }

        savingsPools[savingsPoolCount++] = pool;
    }

    public void depositToSavingsPool(String poolId, double amount)
            throws InvalidInputException {

        if (poolId == null || poolId.trim().isEmpty()) {
            throw new InvalidInputException("Pool ID cannot be empty.");
        }

        for (int i = 0; i < savingsPoolCount; i++) {
            if (savingsPools[i].getPoolId()
                    .equalsIgnoreCase(poolId.trim())) {

                savingsPools[i].deposit(amount);
                return;
            }
        }

        throw new InvalidInputException(
                "Savings pool not found: " + poolId);
    }

    public SavingsPool[] getSavingsPoolsByUser(String userId) {
        String target = (userId == null) ? "" : userId.trim();

        int matchCount = 0;

        for (int i = 0; i < savingsPoolCount; i++) {
            if (savingsPools[i].getUserId().equalsIgnoreCase(target)) {
                matchCount++;
            }
        }

        SavingsPool[] result = new SavingsPool[matchCount];
        int idx = 0;

        for (int i = 0; i < savingsPoolCount; i++) {
            if (savingsPools[i].getUserId().equalsIgnoreCase(target)) {
                result[idx++] = savingsPools[i];
            }
        }

        return result;
    }

    public SavingsPool[] getAllSavingsPools() {
        SavingsPool[] copy = new SavingsPool[savingsPoolCount];

        for (int i = 0; i < savingsPoolCount; i++) {
            copy[i] = savingsPools[i];
        }

        return copy;
    }

    public int getSavingsPoolCount() {
        return savingsPoolCount;
    }

    // ==================== LOAD METHODS ====================

    public void loadTransactionFromLine(String line) {
        if (line == null || line.trim().isEmpty()) {
            return;
        }

        try {
            Transaction tx = Transaction.fromLine(line);
            addTransaction(tx);

        } catch (InvalidInputException e) {
            System.err.println("[File Load Error] " + e.getMessage());
        }
    }

    public void loadBudgetFromLine(String line) {
        if (line == null || line.trim().isEmpty()) {
            return;
        }

        try {
            Budget budget = Budget.fromLine(line);

            if (budgetCount < MAX_BUDGETS) {
                budgets[budgetCount++] = budget;
            }

        } catch (InvalidInputException e) {
            System.err.println("[File Load Error] " + e.getMessage());
        }
    }

    public void loadSavingsPoolFromLine(String line) {
        if (line == null || line.trim().isEmpty()) {
            return;
        }

        try {
            SavingsPool pool = SavingsPool.fromLine(line);
            addSavingsPool(pool);

        } catch (InvalidInputException e) {
            System.err.println("[File Load Error] " + e.getMessage());
        }
    }

    // ==================== SAVE AND LOAD ALL ====================

    public void saveAll() {
        File dir = new File("data");

        if (!dir.exists()) {
            dir.mkdirs();
        }

        writeLinesToFile(
                "data/transactions.txt", getTransactionLines());

        writeLinesToFile(
                "data/budgets.txt", getBudgetLines());

        writeLinesToFile(
                "data/savings_pools.txt", getSavingsPoolLines());

        writeLinesToFile(
                "data/monthly_budgets.txt", getMonthlyBudgetLines());
    }
    
    private void saveMonthlyBudgetHistory() {

    try {
        File file = new File("data/monthly_budgets.txt");

        File parent = file.getParentFile();

        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }

        BufferedWriter writer =
                new BufferedWriter(new FileWriter(file));

        for (int i = 0; i < monthlyBudgetCount; i++) {

            writer.write(
                    monthlyBudgetUsers[i] + "|"
                    + monthlyBudgetCategories[i] + "|"
                    + monthlyBudgetMonths[i] + "|"
                    + monthlyBudgetAmounts[i]);

            writer.newLine();
        }

        writer.close();

    } catch (IOException e) {

        System.err.println(
                "Could not save monthly budget history: "
                + e.getMessage());
    }
}

    public void loadAll() {
        this.transactions = new Transaction[MAX_TRANSACTIONS];
        this.transactionCount = 0;

        this.budgets = new Budget[MAX_BUDGETS];
        this.budgetCount = 0;

        this.savingsPools = new SavingsPool[MAX_SAVINGS_POOLS];
        this.savingsPoolCount = 0;

        this.monthlyBudgetUsers =
                new String[MAX_MONTHLY_BUDGET_RECORDS];

        this.monthlyBudgetCategories =
                new String[MAX_MONTHLY_BUDGET_RECORDS];

        this.monthlyBudgetMonths =
                new String[MAX_MONTHLY_BUDGET_RECORDS];

        this.monthlyBudgetAmounts =
                new double[MAX_MONTHLY_BUDGET_RECORDS];

        this.monthlyBudgetCount = 0;

        String[] seenUsers =
                new String[MAX_TRANSACTIONS
                + MAX_BUDGETS + MAX_SAVINGS_POOLS];

        int seenUserCount = 0;

        // Load transactions.
        File txFile = new File("data/transactions.txt");

        if (txFile.exists()) {
            try (BufferedReader reader =
                    new BufferedReader(new FileReader(txFile))) {

                String line;

                while ((line = reader.readLine()) != null) {
                    loadTransactionFromLine(line);

                    Transaction[] allTx = getAllTransactions();

                    if (allTx.length > 0) {
                        seenUserCount = markUserSeen(
                                seenUsers,
                                seenUserCount,
                                allTx[allTx.length - 1].getUserId());
                    }
                }

            } catch (IOException e) {
                System.err.println(
                        "[Load Transactions Error] " + e.getMessage());
            }
        }

        // Load current budgets.
        File budgetFile = new File("data/budgets.txt");

        if (budgetFile.exists()) {
            try (BufferedReader reader =
                    new BufferedReader(new FileReader(budgetFile))) {

                String line;

                while ((line = reader.readLine()) != null) {
                    int oldCount = budgetCount;

                    loadBudgetFromLine(line);

                    if (budgetCount > oldCount) {
                        seenUserCount = markUserSeen(
                                seenUsers,
                                seenUserCount,
                                budgets[budgetCount - 1].getUserId());
                    }
                }

            } catch (IOException e) {
                System.err.println(
                        "[Load Budgets Error] " + e.getMessage());
            }
        }

        // Load savings pools.
        File poolFile = new File("data/savings_pools.txt");

        if (poolFile.exists()) {
            try (BufferedReader reader =
                    new BufferedReader(new FileReader(poolFile))) {

                String line;

                while ((line = reader.readLine()) != null) {
                    int oldCount = savingsPoolCount;

                    loadSavingsPoolFromLine(line);

                    if (savingsPoolCount > oldCount) {
                        seenUserCount = markUserSeen(
                                seenUsers,
                                seenUserCount,
                                savingsPools[savingsPoolCount - 1].getUserId());
                    }
                }

            } catch (IOException e) {
                System.err.println(
                        "[Load Savings Pools Error] " + e.getMessage());
            }
        }

        // Load monthly budget history.
        File monthlyFile = new File("data/monthly_budgets.txt");

        if (monthlyFile.exists()) {
            try (BufferedReader reader =
                    new BufferedReader(new FileReader(monthlyFile))) {

                String line;

                while ((line = reader.readLine()) != null) {
                    loadMonthlyBudgetFromLine(line);
                }

            } catch (IOException e) {
                System.err.println(
                        "[Load Monthly Budgets Error] " + e.getMessage());
            }
        }

        // For an existing installation without monthly history,
        // use its current budgets as the starting records.
        if (monthlyBudgetCount == 0) {
    String currentMonth = YearMonth.now().toString();

    for (int i = 0; i < budgetCount; i++) {
        try {
            saveMonthlyBudgetRecord(
                    budgets[i].getUserId(),
                    budgets[i].getCategory(),
                    currentMonth,
                    budgets[i].getLimitAmount());

        } catch (InvalidInputException e) {
            System.err.println(
                    "[Monthly Budget Setup Error] " + e.getMessage());
        }
    }
}

        // Recalculate current-month spending.
        for (int i = 0; i < seenUserCount; i++) {
            recalculateBudgetsForUser(seenUsers[i]);
        }
        if (monthlyBudgetCount > 0) {
    saveMonthlyBudgetHistory();
}
        
    }

    // ==================== FILE HELPERS ====================

    private String[] getTransactionLines() {
        String[] lines = new String[transactionCount];

        for (int i = 0; i < transactionCount; i++) {
            lines[i] = transactions[i].toLine();
        }

        return lines;
    }

    private String[] getBudgetLines() {
        String[] lines = new String[budgetCount];

        for (int i = 0; i < budgetCount; i++) {
            lines[i] = budgets[i].toLine();
        }

        return lines;
    }

    private String[] getSavingsPoolLines() {
        String[] lines = new String[savingsPoolCount];

        for (int i = 0; i < savingsPoolCount; i++) {
            lines[i] = savingsPools[i].toLine();
        }

        return lines;
    }

    private void writeLinesToFile(String filePath, String[] lines) {
        try (BufferedWriter writer =
                new BufferedWriter(new FileWriter(filePath))) {

            for (int i = 0; i < lines.length; i++) {
                writer.write(lines[i]);
                writer.newLine();
            }

        } catch (IOException e) {
            System.err.println(
                    "[Save File Error] " + e.getMessage());
        }
    }

    private int markUserSeen(
            String[] seenUsers, int count, String userId) {

        if (userId == null || userId.trim().isEmpty()) {
            return count;
        }

        String trimmed = userId.trim();

        for (int i = 0; i < count; i++) {
            if (seenUsers[i].equalsIgnoreCase(trimmed)) {
                return count;
            }
        }

        seenUsers[count] = trimmed;
        return count + 1;
    }

    private String extractYearMonth(String date) {
        if (date == null) {
            return "";
        }

        String trimmed = date.trim();

        if (trimmed.length() < 7) {
            return "";
        }

        return trimmed.substring(0, 7);
    }
}
