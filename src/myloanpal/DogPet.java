package myloanpal;

/**
 * An excited, loyal dog. Overrides every abstract method of Pet.
 */
public class DogPet extends Pet {
    private static final String[] ON_TIME = {
        "WOOF! You paid on time! Best owner ever!",
        "Yes yes yes! The loan is getting smaller!",
        "Tail wagging! Let us do it again next month!"
    };
    private static final String[] LATE = {
        "Whimper... it is late. But I still believe in you!",
        "Oh no, the due date! Let us pay now, together!",
        "Ruff. I will not give up on you, so do not give up either."
    };
    private static final String[] OVER = {
        "Whoa, that is a lot! Maybe skip the next one?",
        "Bark! The budget is nearly empty!",
        "I will chew the receipt if you buy more."
    };
    private static final String[] FINE = {
        "Great spending! Walk time!",
        "Good human! The budget is safe!",
        "Woof! You are doing amazing!"
    };

    public DogPet(String userId, String name, int health, int streakDays) {
        super(userId, name, health, streakDays);
    }

    @Override
    public String getPetType() { return "DOG"; }

    @Override
    public String getPersonality() { return "an excited, loyal and energetic dog"; }

    @Override
    public String getAsciiFace() {
        String mood = getMood();
        if (mood.equals("HAPPY")) {
            return "(^o^)";
        } else if (mood.equals("OKAY")) {
            return "(o_o)";
        }
        return "(T_T)";
    }

    @Override
    public String reactToPayment(boolean onTime) {
        return onTime ? nextLine(ON_TIME) : nextLine(LATE);
    }

    @Override
    public String reactToSpending(boolean overBudget) {
        return overBudget ? nextLine(OVER) : nextLine(FINE);
    }
}