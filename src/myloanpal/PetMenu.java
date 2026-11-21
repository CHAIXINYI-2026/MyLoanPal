package myloanpal;

import java.util.Scanner;

/**
 * Text menu for looking at the pet and talking to it.
 */
public class PetMenu {

    /** Runs the pet menu until the user chooses 0. */
    public static void run(Scanner sc, Pet pet, PetTalker talker) {
        boolean back = false;
        while (!back) {
            showStatus(pet);
            System.out.println("1. Talk to " + pet.getName());
            System.out.println("0. Back");
            System.out.print("Choose: ");
            String choice = sc.nextLine().trim();
            if (choice.equals("1")) {
                String reply = talker.talkDaily(pet);
                System.out.println();
                System.out.println(pet.getName() + " says: " + reply);
                System.out.println("(" + (talker.lastReplyWasAI()
                        ? "AI reply" : "offline mode: preset line") + ")");
            } else if (choice.equals("0")) {
                back = true;
            } else {
                System.out.println("Invalid choice. Please enter 1 or 0.");
            }
        }
    }

    /** Prints the pet's face, health bar, mood and streak. */
    public static void showStatus(Pet pet) {
        System.out.println();
        System.out.println("===== Your pet =====");
        System.out.println("  " + pet.getAsciiFace());
        System.out.println("Name:   " + pet.getName() + " (" + pet.getPetType() + ")");
        System.out.println("Health: " + healthBar(pet.getHealth()) + " "
                + pet.getHealth() + "/" + Pet.MAX_HEALTH);
        System.out.println("Mood:   " + pet.getMood());
        System.out.println("Streak: " + pet.getStreakDays() + " day(s) of logging");
        if (pet.isInRecovery()) {
            System.out.println("Status: RECOVERY. Make 3 on-time payments in a row to heal.");
        }
        if (pet.hasNewLook()) {
            System.out.println("Unlocked: new look (7-day logging streak)!");
        }
    }

    /** Draws a 10-segment health bar such as [#######---]. */
    private static String healthBar(int health) {
        int filled = health / 10;
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < 10; i++) {
            sb.append(i < filled ? '#' : '-');
        }
        sb.append("]");
        return sb.toString();
    }
}