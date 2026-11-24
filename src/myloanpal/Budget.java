package myloanpal;

// Represents a monthly spending budget for a specific user and category.
public class Budget {
    private String userId;
    private String category;
    private double limitAmount;
    private double spentAmount;

    public Budget(String userId, String category, double limitAmount) throws InvalidInputException {
        if (userId == null || userId.trim().isEmpty()) {
            throw new InvalidInputException("User ID cannot be empty.");
        }
        if (category == null || category.trim().isEmpty()) {
            throw new InvalidInputException("Category cannot be empty.");
        }
        if (Double.isNaN(limitAmount) || Double.isInfinite(limitAmount) || limitAmount <= 0) {
            throw new InvalidInputException("Budget limit must be a positive number.");
        }

        this.userId = userId.trim().replace("|", " ");
        this.category = category.trim().replace("|", " ");
        this.limitAmount = limitAmount;
        this.spentAmount = 0.0;
    }

    public void addSpending(double amount) throws InvalidInputException {
        if (Double.isNaN(amount) || Double.isInfinite(amount) || amount < 0) {
            throw new InvalidInputException("Spending amount cannot be negative.");
        }
        this.spentAmount += amount;
    }

    public void resetSpending() {
        this.spentAmount = 0.0;
    }

    public double getRemainingAmount() {
        return limitAmount - spentAmount;
    }

    public boolean isExceeded() {
        return spentAmount > limitAmount;
    }
    
    public void checkBudgetExceeded() throws BudgetExceededException {
        if (spentAmount > limitAmount) {
            throw new BudgetExceededException(
                    "Budget exceeded for category '" + category + "' (" + spentAmount + " / " + limitAmount + ").");
        }
    }

    public double getUsagePercentage() {
        return (limitAmount == 0) ? 0.0 : (spentAmount / limitAmount) * 100.0;
    }

    public String getUserId() {
        return userId;
    }

    public String getCategory() {
        return category;
    }

    public double getLimitAmount() {
        return limitAmount;
    }

    public void setLimitAmount(double limitAmount) throws InvalidInputException {
        if (Double.isNaN(limitAmount) || Double.isInfinite(limitAmount) || limitAmount <= 0) {
            throw new InvalidInputException("Budget limit must be a positive number.");
        }
        this.limitAmount = limitAmount;
    }

    public double getSpentAmount() {
        return spentAmount;
    }

    public void setSpentAmount(double spentAmount) throws InvalidInputException {
        if (Double.isNaN(spentAmount) || Double.isInfinite(spentAmount) || spentAmount < 0) {
            throw new InvalidInputException("Spent amount cannot be negative.");
        }
        this.spentAmount = spentAmount;
    }

    public String toLine() {
        String limitStr = String.format("%.2f", limitAmount).replace(",", ".");
        String spentStr = String.format("%.2f", spentAmount).replace(",", ".");
        return userId + "|" + category + "|" + limitStr + "|" + spentStr;
    }

    public static Budget fromLine(String line) throws InvalidInputException {
        if (line == null) {
            throw new InvalidInputException("Budget line cannot be null.");
        }
        String[] parts = line.split("\\|", -1);
        if (parts.length != 4) {
            throw new InvalidInputException("Expected 4 fields in budget line.");
        }

        String userId = parts[0].trim();
        String category = parts[1].trim();
        double limitAmount;
        double spentAmount;
        try {
            limitAmount = Double.parseDouble(parts[2].trim());
            spentAmount = Double.parseDouble(parts[3].trim());
        } catch (NumberFormatException e) {
            throw new InvalidInputException("Invalid numeric format in budget line.");
        }

        Budget budget = new Budget(userId, category, limitAmount);
        budget.setSpentAmount(spentAmount);
        return budget;
    }
}