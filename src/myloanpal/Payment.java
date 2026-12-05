package myloanpal;

public class Payment {
    private String loanId;
    private String date;
    private double amount;
    private String status;  // ONTIME or LATE

    public Payment(String loanId, String date, double amount, String status) {
        this.loanId = loanId;
        this.date = date;
        this.amount = amount;
        this.status = status;
    }

    public String getLoanId() { return loanId; }
    public String getDate() { return date; }
    public double getAmount() { return amount; }
    public String getStatus() { return status; }

    // Format: loanId|date|amount|status
    public String toLine() {
        return loanId + "|" + date + "|" + String.format("%.2f", amount) + "|" + status;
    }

    public static Payment fromLine(String line) throws InvalidInputException {
        String[] f = line.split("\\|", -1);
        if (f.length != 4) {
            throw new InvalidInputException("Wrong number of payment fields: " + f.length);
        }
        try {
            return new Payment(f[0], f[1], Double.parseDouble(f[2]), f[3]);
        } catch (NumberFormatException e) {
            throw new InvalidInputException("Bad number in payment line: " + line);
        }
    }
}
