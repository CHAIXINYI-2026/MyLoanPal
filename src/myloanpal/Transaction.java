package myloanpal;

public abstract class Transaction {
    protected String date;
    protected String category;
    protected double amount;
    protected String note;
    protected String userId;

    public Transaction(String date, String category, double amount, String note, String userId) throws InvalidInputException {
        if (!isValidDate(date)) {
            throw new InvalidInputException("Date must follow yyyy-MM-dd format.");
        }
        if (category == null || category.trim().isEmpty()) {
            throw new InvalidInputException("Category cannot be empty.");
        }
        if (Double.isNaN(amount) || Double.isInfinite(amount) || amount <= 0) {
            throw new InvalidInputException("Amount must be a positive number.");
        }
        if (userId == null || userId.trim().isEmpty()) {
            throw new InvalidInputException("User ID cannot be empty.");
        }

        this.date = date.trim();
        this.category = category.trim().replace("|", " ");
        this.amount = amount;
        if (note == null || note.trim().isEmpty()) {
            this.note = "-";
        } else {
            this.note = note.trim().replace("|", " ");
        }
        this.userId = userId.trim().replace("|", " ");
    }

    public abstract double getSignedAmount();

    public abstract String getType();

    public String getDate() {
        return date;
    }

    public String getCategory() {
        return category;
    }

    public double getAmount() {
        return amount;
    }

    public String getNote() {
        return note;
    }

    public String getUserId() {
        return userId;
    }

    public String toLine() {
        String formattedAmount = String.format("%.2f", amount).replace(",", ".");
        return getType() + "|" + date + "|" + category + "|" + formattedAmount + "|" + note + "|" + userId;
    }

    public static Transaction fromLine(String line) throws InvalidInputException {
        if (line == null) {
            throw new InvalidInputException("Transaction line cannot be null.");
        }
        String[] parts = line.split("\\|", -1);
        if (parts.length != 6) {
            throw new InvalidInputException("Expected 6 fields in transaction line.");
        }

        String type = parts[0].trim();
        String date = parts[1].trim();
        String category = parts[2].trim();
        double amount;
        try {
            amount = Double.parseDouble(parts[3].trim());
        } catch (NumberFormatException e) {
            throw new InvalidInputException("Invalid amount format in transaction line.");
        }
        String note = parts[4].trim();
        String userId = parts[5].trim();

        if ("I".equalsIgnoreCase(type) || "INCOME".equalsIgnoreCase(type)) {
            return new Income(date, category, amount, note, userId);
        } else if ("E".equalsIgnoreCase(type) || "EXPENSE".equalsIgnoreCase(type)) {
            return new Expense(date, category, amount, note, userId);
        } else {
            throw new InvalidInputException("Unknown transaction type: " + type);
        }
    }

    private static boolean isValidDate(String date) {
        if (date == null || date.length() != 10) {
            return false;
        }
        if (date.charAt(4) != '-' || date.charAt(7) != '-') {
            return false;
        }
        for (int i = 0; i < 10; i++) {
            if (i == 4 || i == 7) {
                continue;
            }
            char c = date.charAt(i);
            if (c < '0' || c > '9') {
                return false;
            }
        }
        int year = Integer.parseInt(date.substring(0, 4));
        int month = Integer.parseInt(date.substring(5, 7));
        int day = Integer.parseInt(date.substring(8, 10));

        if (month < 1 || month > 12 || day < 1) {
            return false;
        }
        int maxDay = 31;
        if (month == 4 || month == 6 || month == 9 || month == 11) {
            maxDay = 30;
        } else if (month == 2) {
            boolean isLeap = (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0);
            maxDay = isLeap ? 29 : 28;
        }
        return day <= maxDay;
    }
}