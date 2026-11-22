package myloanpal;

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
                                                String amountStr, String note, String userId) {
        try {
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
        } catch (InvalidInputException e) {
            System.err.println("[Transaction Error] " + e.getMessage());
            return false;
        }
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
        for (int b = 0; b < budgetCount; b++) {
            if (budgets[b].getUserId().equalsIgnoreCase(target)) {
                budgets[b].resetSpending();
                for (int t = 0; t < transactionCount; t++) {
                    Transaction tx = transactions[t];
                    if (tx.getUserId().equalsIgnoreCase(target)
                            && tx instanceof Expense
                            && tx.getCategory().equalsIgnoreCase(budgets[b].getCategory())) {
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
}