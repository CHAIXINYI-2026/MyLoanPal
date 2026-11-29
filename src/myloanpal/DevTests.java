package myloanpal;

import java.util.Scanner;

/**
 * Developer tests. Reached only through the hidden option 99 of the main menu.
 * Delete this file and that one case in Main before final submission.
 */
public class DevTests {
    
    /** Lets the developer tests run on their own. Right-click this file and choose Run File. */
    public static void main(String[] args) {
        run(new Scanner(System.in));
    }

    /** Runs the developer test menu. */
    public static void run(Scanner sc) {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("===== Developer tests =====");
            System.out.println("1. AI connection");
            System.out.println("2. Pet faces and save/load");
            System.out.println("3. Pet talks (AI or preset)");
            System.out.println("4. Pet health rules");
            System.out.println("5. Repayment coach");
            System.out.println("6. Pet coordinator");
            System.out.println("0. Back");
            System.out.print("Choose: ");
            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1": testAI(); break;
                case "2": testPets(); break;
                case "3": testPetTalk(); break;
                case "4": testPetRules(); break;
                case "5": testCoach(); break;
                case "6": testCoordinator(); break;
                case "0": back = true; break;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    private static void testAI() {
        AIHelper ai = new AIHelper();
        try {
            System.out.println(ai.ask("Hello"));
        } catch (AIServiceException e) {
            System.out.println("AI unavailable: " + e.getMessage());
        }
    }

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
    
        private static void testCoordinator() {
        String testFile = "data/test_pets.txt";
        new java.io.File(testFile).delete();
        PetManager pm = new PetManager(testFile);
        PetCoordinator pc = new PetCoordinator(pm);

        try {
            pc.adopt("T001", "CAT", "Tester");
            System.out.println("adopted:  " + pm.findByUserId("T001").toLine());
        } catch (InvalidInputException e) {
            System.out.println("adopt failed: " + e.getMessage());
        }

        System.out.println(pc.afterExpense("T001", true));
        System.out.println(pc.afterPayment("T001", true, true));
        System.out.println(pc.afterPayment("T001", false, false));
        System.out.println(pc.afterMonthEnd("T001", true));
        System.out.println(pc.afterMonthEnd("T001", false));
        System.out.println(pc.afterLoggedToday("T001", "2026-11-29"));
        System.out.println(pc.afterLoggedToday("T001", "2026-11-29"));

        try {
            pc.adopt("T001", "DOG", "Again");
        } catch (InvalidInputException e) {
            System.out.println("expected error: " + e.getMessage());
        }
        try {
            pc.adopt("T002", "FISH", "Bubbles");
        } catch (InvalidInputException e) {
            System.out.println("expected error: " + e.getMessage());
        }

        PetManager reloaded = new PetManager(testFile);
        reloaded.load();
        Pet p = reloaded.findByUserId("T001");
        System.out.println("reloaded: " + (p == null ? "not found" : p.toLine()));
        new java.io.File(testFile).delete();
    }
}