package myloanpal;

public class SavingsPool {
    private String poolId;
    private String userId;
    private String goalName;
    private double targetAmount;
    private double currentAmount;

    private static int poolCounter = 1;

    public SavingsPool(String userId, String goalName, double targetAmount, double currentAmount)
            throws InvalidInputException {
        if (userId == null || userId.trim().isEmpty()) {
            throw new InvalidInputException("User ID cannot be empty.");
        }
        if (goalName == null || goalName.trim().isEmpty()) {
            throw new InvalidInputException("Goal name cannot be empty.");
        }
        if (Double.isNaN(targetAmount) || Double.isInfinite(targetAmount) || targetAmount <= 0) {
            throw new InvalidInputException("Target amount must be a positive number.");
        }
        if (Double.isNaN(currentAmount) || Double.isInfinite(currentAmount) || currentAmount < 0) {
            throw new InvalidInputException("Current savings cannot be negative.");
        }

        this.poolId = String.format("SAV%04d", poolCounter++);
        this.userId = userId.trim().replace("|", " ");
        this.goalName = goalName.trim().replace("|", " ");
        this.targetAmount = targetAmount;
        this.currentAmount = currentAmount;
    }

    public SavingsPool(String poolId, String userId, String goalName, double targetAmount, double currentAmount)
            throws InvalidInputException {
        this(userId, goalName, targetAmount, currentAmount);
        if (poolId == null || poolId.trim().isEmpty()) {
            throw new InvalidInputException("Pool ID cannot be empty.");
        }
        this.poolId = poolId.trim().replace("|", " ");
        syncCounter(this.poolId);
    }

    private static synchronized void syncCounter(String existingId) {
        if (existingId.startsWith("SAV")) {
            try {
                int num = Integer.parseInt(existingId.substring(3));
                if (num >= poolCounter) {
                    poolCounter = num + 1;
                }
            } catch (NumberFormatException ignored) {
            }
        }
    }

    public void deposit(double amount) throws InvalidInputException {
        if (Double.isNaN(amount) || Double.isInfinite(amount) || amount <= 0) {
            throw new InvalidInputException("Deposit amount must be a positive number.");
        }
        this.currentAmount += amount;
    }

    public void withdraw(double amount) throws InvalidInputException, InsufficientBalanceException {
        if (Double.isNaN(amount) || Double.isInfinite(amount) || amount <= 0) {
            throw new InvalidInputException("Withdrawal amount must be a positive number.");
        }
        if (amount > this.currentAmount) {
            throw new InsufficientBalanceException("Insufficient balance in savings pool: " + goalName);
        }
        this.currentAmount -= amount;
    }

    public boolean isGoalReached() {
        return currentAmount >= targetAmount;
    }

    public double getProgressPercentage() {
        double pct = (currentAmount / targetAmount) * 100.0;
        return Math.min(pct, 100.0);
    }

    public String getPoolId() {
        return poolId;
    }

    public String getUserId() {
        return userId;
    }

    public String getGoalName() {
        return goalName;
    }

    public double getTargetAmount() {
        return targetAmount;
    }

    public double getCurrentAmount() {
        return currentAmount;
    }

    public String toLine() {
        String targetStr = String.format("%.2f", targetAmount).replace(",", ".");
        String currentStr = String.format("%.2f", currentAmount).replace(",", ".");
        return poolId + "|" + userId + "|" + goalName + "|" + targetStr + "|" + currentStr;
    }

    public static SavingsPool fromLine(String line) throws InvalidInputException {
        if (line == null) {
            throw new InvalidInputException("SavingsPool line cannot be null.");
        }
        String[] parts = line.split("\\|", -1);
        if (parts.length != 5) {
            throw new InvalidInputException("Expected 5 fields in savings pool line.");
        }

        String poolId = parts[0].trim();
        String userId = parts[1].trim();
        String goalName = parts[2].trim();
        double targetAmount;
        double currentAmount;
        try {
            targetAmount = Double.parseDouble(parts[3].trim());
            currentAmount = Double.parseDouble(parts[4].trim());
        } catch (NumberFormatException e) {
            throw new InvalidInputException("Invalid numeric format in savings pool line.");
        }

        return new SavingsPool(poolId, userId, goalName, targetAmount, currentAmount);
    }
}