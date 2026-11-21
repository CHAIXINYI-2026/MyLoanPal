package myloanpal;

/**
 *
 * @author Zixi Pang
 */
public abstract class Transaction {
    private String transactionId;
    private String userId;
    private String category;
    private double amount;
    private String date; // yyyy-MM-dd
    private String note;

    public Transaction(String transactionId, String userId, String category, double amount, String date, String note) throws InvalidInputException {
        if (amount <= 0) {
            throw new InvalidInputException("Amount must be a positive number.");
        }
        if (!isValidDate(date)) {
            throw new InvalidInputException("Date must follow yyyy-MM-dd format.");
        }
        this.transactionId = transactionId;
        this.userId = userId;
        this.category = category;
        this.amount = amount;
        this.date = date;
        if (note == null) {
            this.note = "";
        } else {
            this.note = note;
        }
    }

    private boolean isValidDate(String date) {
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
        return true;
    }

    public abstract double getSignedAmount();
    public abstract String getType();

    public String getTransactionId() { return transactionId; }
    public String getUserId() { return userId; }
    public String getCategory() { return category; }
    public double getAmount() { return amount; }
    public String getDate() { return date; }
    public String getNote() { return note; }

    public String toFileString() {
        return getType() + "|" + transactionId + "|" + userId + "|" + category + "|" + amount + "|" + date + "|" + note;
    }
}