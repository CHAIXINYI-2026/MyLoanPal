package myloanpal;

import java.util.Scanner;

/**
 * Entry point of the MyLoanPal application. Shows the main menu and the
 * student and admin menus. Features that other team members are still
 * building print a "coming soon" line for now.
 */
public class Main {

    // Demo data used until login and file loading are connected.
    private static Pet demoPet = new CatPet("U001", "Mochi", 60, 6);
    private static PetTalker talker = new PetTalker(new AIHelper());
    private static RepaymenCoach coach = new RepaymenCoach(new AIHelper());

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        boolean running = true;

        while (running) {
            printMainMenu();
            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1":
                    studentMenu(sc);
                    break;
                case "2":
                    adminMenu(sc);
                    break;
                case "99":
                    DevTests.run(sc);   // hidden developer tests, remove before submission
                    break;
                case "0":
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice. Please enter 1, 2 or 0.");
            }
        }
        System.out.println("Goodbye.");
        sc.close();
    }

    private static void printMainMenu() {
        System.out.println();
        System.out.println("===== MyLoanPal =====");
        System.out.println("1. Student login");
        System.out.println("2. Admin login");
        System.out.println("0. Exit");
        System.out.print("Choose: ");
    }

    // ---------- student ----------
    private static void studentMenu(Scanner sc) {
        // TODO: real login (userId and password) once the user classes are ready.
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("===== Student menu =====");
            System.out.println("1. Record income / expense");
            System.out.println("2. View budget and monthly surplus");
            System.out.println("3. Savings pool");
            System.out.println("4. Repay loan from savings pool");
            System.out.println("5. View loan and repayment schedule");
            System.out.println("6. Repayment simulator");
            System.out.println("7. My pet");
            System.out.println("8. Repayment advice");
            System.out.println("9. Export report to text file");
            System.out.println("0. Log out");
            System.out.print("Choose: ");
            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1": comingSoon("Record income / expense"); break;
                case "2": comingSoon("Budget and monthly surplus"); break;
                case "3": comingSoon("Savings pool"); break;
                case "4": comingSoon("Repay loan from savings pool"); break;
                case "5": comingSoon("Loan and repayment schedule"); break;
                case "6": comingSoon("Repayment simulator"); break;
                case "7": PetMenu.run(sc, demoPet, talker); break;
                case "8": showRepaymentAdvice(); break;
                case "9": comingSoon("Export report"); break;
                case "0": back = true; break;
                default: System.out.println("Invalid choice. Please enter a number from the menu.");
            }
        }
    }

    /** Shows repayment advice. The figures are demo values until real data is connected. */
    private static void showRepaymentAdvice() {
        System.out.println();
        System.out.println("(Demo figures: income RM1200, spending RM800, surplus RM400, loan RM18450 at 1%)");
        String advice = coach.advise("U001", 1200.00, 800.00, 400.00, 18450.00, 1.0, 180.00);
        System.out.println();
        System.out.println(advice);
        System.out.println("(" + (coach.lastReplyWasAI() ? "AI advice" : "offline advice") + ")");
    }

    // ---------- admin ----------
    private static void adminMenu(Scanner sc) {
        // TODO: real admin login once the user classes are ready.
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("===== Admin menu =====");
            System.out.println("1. Manage spending categories");
            System.out.println("2. View all students' repayment overview");
            System.out.println("3. Mark overdue / adjust penalty rate");
            System.out.println("4. Reset user data");
            System.out.println("0. Log out");
            System.out.print("Choose: ");
            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1": comingSoon("Manage spending categories"); break;
                case "2": comingSoon("Students' repayment overview"); break;
                case "3": comingSoon("Overdue and penalty rate"); break;
                case "4": comingSoon("Reset user data"); break;
                case "0": back = true; break;
                default: System.out.println("Invalid choice. Please enter a number from the menu.");
            }
        }
    }

    private static void comingSoon(String feature) {
        System.out.println(feature + ": coming soon.");
    }
}