package myloanpal;

/**
 *
 * @author Zixi Pang
 */
public class Expense extends Transaction {

    public Expense(String transactionId, String userId, String category, double amount, String date, String note) throws InvalidInputException {
        super(transactionId, userId, category, amount, date, note);
    }
    
    public double getSignedAmount() {
        return -getAmount(); // Expense is negative (-)
    }
    
    public String getType() {
        return "E";
    }
}