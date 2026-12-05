package myloanpal;

public abstract class Loan {
    protected String loanId;
    protected String userId;
    protected double principal;
    protected double annualRate;  // annual rate in percent, e.g. 6.0 means 6%
    protected int months;
    protected double balance;

    public Loan(String loanId, String userId, double principal,
                double annualRate, int months, double balance) {
        this.loanId = loanId;
        this.userId = userId;
        this.principal = principal;
        this.annualRate = annualRate;
        this.months = months;
        this.balance = balance;
    }

    // Abstract methods implemented by subclasses
    public abstract double calculateMonthlyPayment();
    public abstract double getPenaltyRate();
    public abstract String getLoanType();  // used by toLine()

    // Getters
    public String getLoanId() { return loanId; }
    public String getUserId() { return userId; }
    public double getPrincipal() { return principal; }
    public double getAnnualRate() { return annualRate; }
    public int getMonths() { return months; }
    public double getBalance() { return balance; }

    // Setter (used to update balance after a payment)
    public void setBalance(double balance) { this.balance = balance; }
    
    public void setAnnualRate(double annualRate) {
    this.annualRate = annualRate;
}

public void setMonths(int months) {
    this.months = months;
}

    // Format per File Format Document:
    // loanId|userId|loanType|principal|annualRatePercent|months|balance
    public String toLine() {
        return loanId + "|" + userId + "|" + getLoanType() + "|" +
               String.format("%.2f", principal) + "|" +
               annualRate + "|" + months + "|" +
               String.format("%.2f", balance);
    }

    // Static factory method: restore a Loan object from one line of text
    public static Loan fromLine(String line) throws InvalidInputException {
        String[] f = line.split("\\|", -1);
        if (f.length != 7) {
            throw new InvalidInputException("Wrong number of loan fields: " + f.length);
        }
        try {
            String loanId = f[0];
            String userId = f[1];
            String loanType = f[2];
            double principal = Double.parseDouble(f[3]);
            double annualRate = Double.parseDouble(f[4]);
            int months = Integer.parseInt(f[5]);
            double balance = Double.parseDouble(f[6]);

            if (loanType.equals("EducationLoan")) {
                return new EducationLoan(loanId, userId, principal, annualRate, months, balance);
            } else if (loanType.equals("CreditCardDebt")) {
                return new CreditCardDebt(loanId, userId, principal, annualRate, months, balance);
            } else if (loanType.equals("CarLoan")) {
                return new CarLoan(loanId, userId, principal, annualRate, months, balance);
            } else {
                throw new InvalidInputException("Unknown loan type: " + loanType);
            }
        } catch (NumberFormatException e) {
            throw new InvalidInputException("Bad number in loan line: " + line);
        }
    }
}
