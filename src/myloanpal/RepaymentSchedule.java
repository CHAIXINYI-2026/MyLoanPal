
package myloanpal;

public class RepaymentSchedule {

    private int[] months;
    private double[] payments;
    private double[] interests;
    private double[] principals;
    private double[] balances;
    private int count;

    public RepaymentSchedule(int maxMonths) {
        months = new int[maxMonths];
        payments = new double[maxMonths];
        interests = new double[maxMonths];
        principals = new double[maxMonths];
        balances = new double[maxMonths];
        count = 0;
    }

    public void addRow(int month, double payment, double interest,
                       double principalPart, double balance) {

        if (count >= months.length) return;

        months[count] = month;
        payments[count] = payment;
        interests[count] = interest;
        principals[count] = principalPart;
        balances[count] = balance;
        count++;
    }

    public int getCount() {
        return count;
    }

    public int getMonth(int i) {
        return months[i];
    }

    public double getPayment(int i) {
        return payments[i];
    }

    public double getInterest(int i) {
        return interests[i];
    }

    public double getPrincipal(int i) {
        return principals[i];
    }

    public double getBalance(int i) {
        return balances[i];
    }

    public void print() {

        System.out.println(
                "Month | Payment | Interest | Principal | Balance");

        for (int i = 0; i < count; i++) {
            System.out.printf(
                    "%d | %.2f | %.2f | %.2f | %.2f%n",
                    months[i], payments[i], interests[i],
                    principals[i], balances[i]);
        }
    }
}
