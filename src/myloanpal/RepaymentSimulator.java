
package myloanpal;

public class RepaymentSimulator {

    // Create repayment schedule for the GUI
    public static RepaymentSchedule createSchedule(
            Loan loan, int maxMonths, boolean useCurrentBalance) {

        double startBalance = useCurrentBalance
                ? loan.getBalance()
                : loan.getPrincipal();

        int totalMonths = (maxMonths > 0)
                ? maxMonths
                : loan.getMonths();

        if (totalMonths < 0) {
            totalMonths = 0;
        }

        RepaymentSchedule schedule =
                new RepaymentSchedule(totalMonths);

        if (startBalance <= 0 || totalMonths == 0) {
            return schedule;
        }

        double monthly;

        if (useCurrentBalance) {

            double r = loan.getAnnualRate() / 100.0 / 12.0;

            int n = loan.getMonths();

            if (n <= 0) {
                n = 1;
            }

            if (r == 0) {
                monthly = startBalance / n;
            } else {
                double pow = Math.pow(1 + r, n);

                monthly = startBalance * r * pow / (pow - 1);
            }

        } else {

            monthly = loan.calculateMonthlyPayment();
        }

        double balance = startBalance;

        double r = loan.getAnnualRate() / 100.0 / 12.0;

        for (int m = 1; m <= totalMonths; m++) {

            if (balance <= 0) {
                break;
            }

            double interest = balance * r;

            double principalPart = monthly - interest;

            double payment = monthly;

            if (principalPart > balance) {

                principalPart = balance;
                payment = interest + principalPart;
            }

            balance -= principalPart;

            if (balance < 0) {
                balance = 0;
            }

            schedule.addRow(
                    m,
                    payment,
                    interest,
                    principalPart,
                    balance);
        }

        return schedule;
    }

    // Original console simulation method
    public static void simulate(
            Loan loan, int maxMonths, boolean useCurrentBalance) {

        RepaymentSchedule schedule =
                createSchedule(
                        loan, maxMonths, useCurrentBalance);

        System.out.println(
                "=== Repayment Simulator: "
                + loan.getLoanId()
                + " (" + loan.getLoanType() + ") ===");


        schedule.print();

        System.out.println();
        System.out.println("=== Simulation finished ===");
    }

    public static void main(String[] args) {

        EducationLoan test = new EducationLoan(
                "L02", "U001", 1000.00, 6.0, 12, 1000.00);

        simulate(test, 12, false);
    }
}
