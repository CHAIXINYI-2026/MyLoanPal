package myloanpal;

public class RepaymentSimulator {

    /**
     * Simulate repayment month by month and print a table.
     * @param loan         the loan to simulate
     * @param maxMonths    how many months to simulate (0 = use loan.getMonths())
     * @param useCurrentBalance true = recalculate from current balance, false = from principal
     */
    public static void simulate(Loan loan, int maxMonths, boolean useCurrentBalance) {
        double startBalance = useCurrentBalance ? loan.getBalance() : loan.getPrincipal();
        int totalMonths = (maxMonths > 0) ? maxMonths : loan.getMonths();

        // Monthly payment: if using current balance, recalc; else use loan's formula
        double monthly;
        if (useCurrentBalance) {
            // temporary formula on current balance
            double r = loan.getAnnualRate() / 100.0 / 12.0;
            int n = loan.getMonths();
            if (r == 0) {
                monthly = startBalance / n;
            } else {
                double pow = Math.pow(1 + r, n);
                monthly = startBalance * r * pow / (pow - 1);
            }
        } else {
            monthly = loan.calculateMonthlyPayment();
        }

        System.out.println("=== Repayment Simulator: " + loan.getLoanId() +
                " (" + loan.getLoanType() + ") ===");
        System.out.printf("Start balance: %.2f%n", startBalance);
        System.out.printf("Annual rate: %.2f%%%n", loan.getAnnualRate());
        System.out.printf("Monthly payment: %.2f%n%n", monthly);
        System.out.println("Month | Payment | Interest | Principal | Balance");

        RepaymentSchedule schedule = new RepaymentSchedule(totalMonths);
        double balance = startBalance;
        double r = loan.getAnnualRate() / 100.0 / 12.0;

        for (int m = 1; m <= totalMonths; m++) {
            if (balance <= 0.0) break;

            double interest = balance * r;
            double principalPart = monthly - interest;
            double payment = monthly;

            // Last month: pay exactly what is left
            if (principalPart > balance) {
                principalPart = balance;
                payment = interest + principalPart;
            }

            balance -= principalPart;
            if (balance < 0) balance = 0;

            schedule.addRow(m, payment, interest, principalPart, balance);
            System.out.printf("%d | %.2f | %.2f | %.2f | %.2f%n",
                    m, payment, interest, principalPart, balance);
        }

        System.out.println();
        System.out.println("=== Simulation finished ===");
    }

    // Simple demo / menu entry
    public static void main(String[] args) {
        // Example: 1000 / 6% / 12 months
        EducationLoan test = new EducationLoan("L02", "U001", 1000.00, 6.0, 12, 1000.00);
        simulate(test, 12, false);

        System.out.println();

        // Example: current balance 18450 / 1% / 120 months
        EducationLoan real = new EducationLoan("L01", "U001", 20000.00, 1.0, 120, 18450.00);
        simulate(real, 12, true);  // only first 12 months
    }
}
