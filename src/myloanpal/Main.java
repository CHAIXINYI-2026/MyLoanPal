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
                case "8":
                    testPets();
                    break;
                case "7":
                    testPetTalk();
                    break;
                case "4":
                    testCoach();   // temporary, remove later
                    break;
                case "5":
                    testPetRules();   // temporary, remove later
                    break;
                case "6":
                    PetMenu.run(sc, new CatPet("U001", "Mochi", 60, 6),new PetTalker(new AIHelper()));   // temporary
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
        /** Temporary test of the pet classes. */
    private static void testPets() {
        Pet[] pets = new Pet[3];
        pets[0] = new CatPet("U001", "Mochi", 80, 5);
        pets[1] = new TurtlePet("U001", "Shell", 50, 2);
        pets[2] = new DogPet("U001", "Buddy", 10, 0);

        for (int i = 0; i < pets.length; i++) {
            Pet p = pets[i];
            System.out.println(p.getName() + " " + p.getAsciiFace()
                    + " [" + p.getMood() + ", " + p.getHealth() + "]");
            System.out.println("  paid on time: " + p.reactToPayment(true));
            System.out.println("  paid late:    " + p.reactToPayment(false));
            System.out.println("  over budget:  " + p.reactToSpending(true));

            String line = p.toLine();
            System.out.println("  saved as: " + line);
            try {
                Pet back = Pet.fromLine(line);
                System.out.println("  reloaded: " + back.getPetType() + " " + back.getName());
            } catch (InvalidInputException e) {
                System.out.println("  reload failed: " + e.getMessage());
            }
        }
    }
    
        /** Temporary test: a pet talks with the AI, or with preset lines when offline. */
    private static void testPetTalk() {
        PetTalker talker = new PetTalker(new AIHelper());
        Pet[] pets = new Pet[2];
        pets[0] = new CatPet("U001", "Mochi", 40, 3);
        pets[1] = new DogPet("U001", "Buddy", 90, 7);

        for (int i = 0; i < pets.length; i++) {
            Pet p = pets[i];
            System.out.println();
            System.out.println(p.getName() + " " + p.getAsciiFace());

            String s = talker.talkAboutSpending(p, "Food", 18.50, true);
            System.out.println("  spending: " + s);
            System.out.println("  (source: " + (talker.lastReplyWasAI() ? "AI" : "preset") + ")");

            String t = talker.talkAboutPayment(p, 450.00, true);
            System.out.println("  payment:  " + t);
            System.out.println("  (source: " + (talker.lastReplyWasAI() ? "AI" : "preset") + ")");
        }
    }
    
        /** Temporary test of the pet health rules. */
    private static void testPetRules() {
        Pet p = new CatPet("U001", "Mochi", 50, 0);
        System.out.println("start:                " + p.getHealth());
        p.onExpense(true);
        System.out.println("over-budget expense:  " + p.getHealth());
        p.onPayment(false, false);
        System.out.println("late payment:         " + p.getHealth());
        p.onPayment(true, true);
        System.out.println("on-time extra:        " + p.getHealth());
        p.onMonthEnd(true);
        System.out.println("month end deficit:    " + p.getHealth());
        p.onMonthEnd(false);
        System.out.println("month end surplus:    " + p.getHealth());
        for (int i = 0; i < 7; i++) {
            p.onLoggedToday();
        }
        System.out.println("after 7 logged days:  " + p.getHealth()
                + ", streak " + p.getStreakDays() + ", new look " + p.hasNewLook());

        Pet q = new DogPet("U001", "Buddy", 0, 0);
        System.out.println("recovery start:       " + q.getHealth());
        q.onExpense(false);
        System.out.println("expense (no healing): " + q.getHealth());
        for (int i = 1; i <= 3; i++) {
            q.onPayment(true, false);
            System.out.println("on-time payment " + i + ":    " + q.getHealth());
        }
    }
    
        /** Temporary test of the repayment coach with made-up numbers. */
    private static void testCoach() {
        RepaymenCoach coach = new RepaymenCoach(new AIHelper());

        System.out.println();
        System.out.println("--- Case 1: healthy surplus ---");
        System.out.println(coach.advise("U001", 1200.00, 800.00, 400.00, 18450.00, 1.0, 180.00));
        System.out.println("(source: " + (coach.lastReplyWasAI() ? "AI" : "offline") + ")");

        System.out.println();
        System.out.println("--- Case 2: spending above income ---");
        System.out.println(coach.advise("U001", 1200.00, 1350.00, -150.00, 18450.00, 1.0, 180.00));
        System.out.println("(source: " + (coach.lastReplyWasAI() ? "AI" : "offline") + ")");

        System.out.println();
        System.out.println("--- Case 3: loan already cleared ---");
        System.out.println(coach.advise("U001", 1200.00, 800.00, 400.00, 0.00, 1.0, 180.00));
    }
}