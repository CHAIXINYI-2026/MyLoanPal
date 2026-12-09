package myloanpal;

import java.io.*;

public class LoanManager {

    private Loan[] list = new Loan[200];
    private int count = 0;

    public boolean add(Loan loan) {
        if (count >= list.length) {
            return false;
        }

        list[count] = loan;
        count++;
        return true;
    }

    public Loan get(int index) {
        if (index < 0 || index >= count) {
            return null;
        }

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

    public int getCount() {
        return count;
    }

    // Load loans from data/loans.txt
    public void load() {
        count = 0;
        File file = new File("data/loans.txt");
        if (!file.exists()) {
            return;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    Loan loan = Loan.fromLine(line);
                    add(loan);
                }
            }
        } catch (IOException | InvalidInputException e) {
            System.out.println("Error loading loans: " + e.getMessage());
        }
    }

    // Save loans to data/loans.txt and sync to Supabase cloud
    public void save() {
        String[] lines = new String[count];
        for (int i = 0; i < count; i++) {
            lines[i] = list[i].toLine();
        }
        FileManager.writeLines("data/loans.txt", lines, count);
    }

    // Delete Loan
    public void delete(int index) {
        if (index < 0 || index >= count) {
            return;
        }

        for (int i = index; i < count - 1; i++) {
            list[i] = list[i + 1];
        }

        count--;
        list[count] = null;
    }
}