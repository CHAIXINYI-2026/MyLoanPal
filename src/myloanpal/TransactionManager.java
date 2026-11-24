package myloanpal;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;

public class TransactionManager {
    private static final int MAX_TRANSACTIONS = 1000;
    private static final int MAX_BUDGETS = 100;
    private static final int MAX_SAVINGS_POOLS = 100;

    private Transaction[] transactions;
    private int transactionCount;

    private Budget[] budgets;
    private int budgetCount;

    private SavingsPool[] savingsPools;
    private int savingsPoolCount;

    public TransactionManager() {
        this.transactions = new Transaction[MAX_TRANSACTIONS];
        this.transactionCount = 0;

        this.budgets = new Budget[MAX_BUDGETS];
        this.budgetCount = 0;

        this.savingsPools = new SavingsPool[MAX_SAVINGS_POOLS];
        this.savingsPoolCount = 0;
    }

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

   public boolean tryAddTransactionFromStrings(String type, String date, String category,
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
            throw new InvalidInputException("Transaction type must be Income (I) or Expense (E).");
        }

        addTransaction(tx);
        return true;
    }

    public boolean removeTransactionByIndex(int index) throws InvalidInputException {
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
            if (transactions[i].getUserId().equalsIgnoreCase(target) && transactions[i] instanceof Income) {
                total += transactions[i].getAmount();
            }
        }
        return total;
    }

    public double calculateTotalExpense(String userId) {
        String target = (userId == null) ? "" : userId.trim();
        double total = 0.0;
        for (int i = 0; i < transactionCount; i++) {
            if (transactions[i].getUserId().equalsIgnoreCase(target) && transactions[i] instanceof Expense) {
                total += transactions[i].getAmount();
            }
        }
        return total;
    }

    public void setOrUpdateBudget(String userId, String category, double limitAmount) throws InvalidInputException {
        if (userId == null || userId.trim().isEmpty()) {
            throw new InvalidInputException("User ID cannot be empty.");
        }
        if (category == null || category.trim().isEmpty()) {
            throw new InvalidInputException("Category cannot be empty.");
        }
        if (Double.isNaN(limitAmount) || Double.isInfinite(limitAmount) || limitAmount <= 0) {
            throw new InvalidInputException("Budget limit must be a positive number.");
        }

        String u = userId.trim();
        String c = category.trim();

        for (int i = 0; i < budgetCount; i++) {
            if (budgets[i].getUserId().equalsIgnoreCase(u)
                    && budgets[i].getCategory().equalsIgnoreCase(c)) {
                budgets[i].setLimitAmount(limitAmount);
                recalculateBudgetsForUser(u);
                return;
            }
        }

        if (budgetCount >= MAX_BUDGETS) {
            throw new InvalidInputException("Maximum budget storage limit reached.");
        }
        budgets[budgetCount++] = new Budget(u, c, limitAmount);
        recalculateBudgetsForUser(u);
    }

    public void recalculateBudgetsForUser(String userId) {
        String target = (userId == null) ? "" : userId.trim();
        String currentMonth = LocalDate.now().toString().substring(0, 7);

        for (int b = 0; b < budgetCount; b++) {
            if (budgets[b].getUserId().equalsIgnoreCase(target)) {
                budgets[b].resetSpending();
                for (int t = 0; t < transactionCount; t++) {
                    Transaction tx = transactions[t];
                    if (tx.getUserId().equalsIgnoreCase(target)
                            && tx instanceof Expense
                            && tx.getCategory().equalsIgnoreCase(budgets[b].getCategory())
                            && extractYearMonth(tx.getDate()).equals(currentMonth)) {
                        try {
                            budgets[b].addSpending(tx.getAmount());
                        } catch (InvalidInputException e) {
                            System.err.println("[Budget Calculation Error] " + e.getMessage());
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

    public void addSavingsPool(SavingsPool pool) throws InvalidInputException {
        if (pool == null) {
            throw new InvalidInputException("SavingsPool cannot be null.");
        }
        if (savingsPoolCount >= MAX_SAVINGS_POOLS) {
            throw new InvalidInputException("Maximum savings pool limit reached.");
        }
        savingsPools[savingsPoolCount++] = pool;
    }

    public void depositToSavingsPool(String poolId, double amount) throws InvalidInputException {
        if (poolId == null || poolId.trim().isEmpty()) {
            throw new InvalidInputException("Pool ID cannot be empty.");
        }
        for (int i = 0; i < savingsPoolCount; i++) {
            if (savingsPools[i].getPoolId().equalsIgnoreCase(poolId.trim())) {
                savingsPools[i].deposit(amount);
                return;
            }
        }
        throw new InvalidInputException("Savings pool not found: " + poolId);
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
    
    public void saveAll() {
        File dir = new File("data");
        if (!dir.exists()) {
            dir.mkdirs();
        }

        writeLinesToFile("data/transactions.txt", getTransactionLines());
        writeLinesToFile("data/budgets.txt", getBudgetLines());
        writeLinesToFile("data/savings_pools.txt", getSavingsPoolLines());
    }

    public void loadAll() {
        this.transactions = new Transaction[MAX_TRANSACTIONS];
        this.transactionCount = 0;

        this.budgets = new Budget[MAX_BUDGETS];
        this.budgetCount = 0;

        this.savingsPools = new SavingsPool[MAX_SAVINGS_POOLS];
        this.savingsPoolCount = 0;

        String[] seenUsers = new String[MAX_TRANSACTIONS + MAX_BUDGETS + MAX_SAVINGS_POOLS];
        int seenUserCount = 0;

        File txFile = new File("data/transactions.txt");
        if (txFile.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(txFile))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    loadTransactionFromLine(line);
                    Transaction[] allTx = getAllTransactions();
                    if (allTx.length > 0) {
                        seenUserCount = markUserSeen(seenUsers, seenUserCount,
                                allTx[allTx.length - 1].getUserId());
                    }
                }
            } catch (IOException e) {
                System.err.println("[Load Transactions Error] " + e.getMessage());
            }
        }

        File budgetFile = new File("data/budgets.txt");
        if (budgetFile.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(budgetFile))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    loadBudgetFromLine(line);
                    if (budgetCount > 0) {
                        seenUserCount = markUserSeen(seenUsers, seenUserCount,
                                budgets[budgetCount - 1].getUserId());
                    }
                }
            } catch (IOException e) {
                System.err.println("[Load Budgets Error] " + e.getMessage());
            }
        }

        File poolFile = new File("data/savings_pools.txt");
        if (poolFile.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(poolFile))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    loadSavingsPoolFromLine(line);
                    if (savingsPoolCount > 0) {
                        seenUserCount = markUserSeen(seenUsers, seenUserCount,
                                savingsPools[savingsPoolCount - 1].getUserId());
                    }
                }
            } catch (IOException e) {
                System.err.println("[Load Savings Pools Error] " + e.getMessage());
            }
        }

        for (int i = 0; i < seenUserCount; i++) {
            recalculateBudgetsForUser(seenUsers[i]);
        }
    }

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
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            for (int i = 0; i < lines.length; i++) {
                writer.write(lines[i]);
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("[Save File Error] " + e.getMessage());
        }
    }

    private int markUserSeen(String[] seenUsers, int count, String userId) {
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