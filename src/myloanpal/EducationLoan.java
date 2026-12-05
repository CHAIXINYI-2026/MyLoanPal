package myloanpal;
public class EducationLoan extends Loan {

    public EducationLoan(String loanId, String userId, double principal,
                         double annualRate, int months, double balance) {
        super(loanId, userId, principal, annualRate, months, balance);
    }

    @Override
    public double calculateMonthlyPayment() {
        double r = annualRate / 100.0 / 12.0;  // monthly interest rate
        int n = months;
        if (r == 0) {
            return principal / n;  // zero interest: avoid division by zero
        }
        double pow = Math.pow(1 + r, n);
        return principal * r * pow / (pow - 1);
    }

    @Override
    public double getPenaltyRate() {
        return 0.02;  // example: 2% late penalty
    }

    @Override
    public String getLoanType() {
        return "EducationLoan";
    }
}
