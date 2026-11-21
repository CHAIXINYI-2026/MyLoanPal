package myloanpal;

public class Expense extends Transaction {
    public Expense(String date, String category, double amount, String note, String userId) throws InvalidInputException {
        super(date, category, amount, note, userId);
    }

    public double getSignedAmount() {
        return -amount;
    }

    public String getType() {
        return "E";
    }
}