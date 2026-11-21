package myloanpal;

/**
 *
 * @author Zixi Pang
 */
public class Income extends Transaction {

    public Income(String transactionId, String userId, String category, double amount, String date, String note) throws InvalidInputException {
        super(transactionId, userId, category, amount, date, note);
    }

    public double getSignedAmount() {
        return getAmount(); // Income is positive (+)
    }

    public String getType() {
        return "I";
    }
}