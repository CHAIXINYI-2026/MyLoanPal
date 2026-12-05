package myloanpal;

    public class CarLoan extends Loan {

    public CarLoan(String loanId, String userId, double principal,
                   double annualRate, int months, double balance) {
        super(loanId, userId, principal, annualRate, months, balance);
    }

    @Override
    public double calculateMonthlyPayment() {
        double r = annualRate / 100.0 / 12.0;
        int n = months;
        if (r == 0) {
            return principal / n;
        }
        double pow = Math.pow(1 + r, n);
        return principal * r * pow / (pow - 1);
    }

    @Override
    public double getPenaltyRate() {
        return 0.03;  // example: 3% late penalty
    }

    @Override
    public String getLoanType() {
        return "CarLoan";
    }
}
