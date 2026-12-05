package myloanpal;
public class PaymentManager {
    private Payment[] list = new Payment[500];
    private int count = 0;

    public boolean add(Payment p) {
        if (count >= list.length) {
            System.out.println("Payment array is full; cannot add.");
            return false;
        }
        list[count] = p;
        count++;
        return true;
    }

    public Payment get(int index) {
        if (index < 0 || index >= count) return null;
        return list[index];
    }

    public int getCount() { return count; }

    // Check whether a payment already exists for this loan in the given month (yyyy-MM)
    public boolean hasPaymentInMonth(String loanId, String yearMonth) {
        for (int i = 0; i < count; i++) {
            if (list[i].getLoanId().equals(loanId) && list[i].getDate().startsWith(yearMonth)) {
                return true;
            }
        }
        return false;
    }
}
