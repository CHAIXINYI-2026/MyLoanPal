package myloanpal;
public class LoanManager {
    private Loan[] list = new Loan[200];
    private int count = 0;

    public boolean add(Loan loan) {
        if (count >= list.length) {
            System.out.println("Loan array is full; cannot add.");
            return false;
        }
        list[count] = loan;
        count++;
        return true;
    }

    public Loan get(int index) {
        if (index < 0 || index >= count) return null;
        return list[index];
    }

    public Loan findById(String loanId) {
        for (int i = 0; i < count; i++) {
            if (list[i].getLoanId().equals(loanId)) {
                return list[i];
            }
        }
        return null;
    }

    public int getCount() { return count; }
}
