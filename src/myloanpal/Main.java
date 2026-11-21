package myloanpal;

import java.util.Scanner;

/**
 * Entry point of the MyLoanPal application. Shows the main menu.
 */
public class Main {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        boolean running = true;

        while (running) {
            printMainMenu();
            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1":
                    System.out.println("Student login: coming soon.");
                    break;
                case "2":
                    System.out.println("Admin login: coming soon.");
                    break;
                case "9":
                    testAI();   // temporary, remove later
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

    /** Prints the main menu. */
    private static void printMainMenu() {
        System.out.println();
        System.out.println("===== MyLoanPal =====");
        System.out.println("1. Student login");
        System.out.println("2. Admin login");
        System.out.println("0. Exit");
        System.out.print("Choose: ");
    }

    /** Temporary test of the AI fallback. */
    private static void testAI() {
        AIHelper ai = new AIHelper();
        try {
            System.out.println(ai.ask("Hello"));
        } catch (AIServiceException e) {
            System.out.println("AI unavailable: " + e.getMessage());
        }
    }
}