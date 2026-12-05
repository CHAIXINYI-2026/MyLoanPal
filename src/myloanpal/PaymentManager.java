
package myloanpal;

import java.io.*;

public class PaymentManager {

    private Payment[] list = new Payment[500];
    private int count = 0;

    public boolean add(Payment p) {
        if (count >= list.length) {
            System.out.println("Payment array is full.");
            return false;
        }

        list[count] = p;
        count++;
        return true;
    }

    public Payment get(int index) {
        if (index < 0 || index >= count) {
            return null;
        }

        return list[index];
    }

    public int getCount() {
        return count;
    }

    public boolean hasPaymentInMonth(String loanId, String yearMonth) {
        for (int i = 0; i < count; i++) {
            if (list[i].getLoanId().equals(loanId)
                    && list[i].getDate().startsWith(yearMonth)) {
                return true;
            }
        }
        return false;
    }

    public void load() {

        count = 0;

        try (BufferedReader br = new BufferedReader(
                new FileReader("data/payments.txt"))) {

            String line;

            while ((line = br.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    Payment p = Payment.fromLine(line);
                    add(p);
                }
            }

        } catch (IOException | InvalidInputException e) {
            System.out.println("Error loading payments: " + e.getMessage());
        }
    }

    public void save() {

        try (PrintWriter pw = new PrintWriter(
                new FileWriter("data/payments.txt"))) {

            for (int i = 0; i < count; i++) {
                pw.println(list[i].toLine());
            }

        } catch (IOException e) {
            System.out.println("Error saving payments: " + e.getMessage());
        }
    }
    
    // Delete payments for a loan
public void deleteByLoanId(String loanId) {

    int i = 0;

    while (i < count) {

        if (list[i].getLoanId().equals(loanId)) {

            for (int j = i; j < count - 1; j++) {
                list[j] = list[j + 1];
            }

            count--;

        } else {
            i++;
        }
    }
}
}
