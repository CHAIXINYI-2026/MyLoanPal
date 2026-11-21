package myloanpal;

/**
 * A sassy cat. Overrides every abstract method of Pet.
 */
public class CatPet extends Pet {
    private static final String[] ON_TIME = {
        "Purr. Paid on time. I suppose you can stay.",
        "Good human. The loan shrinks, my fur shines.",
        "On time again? I am almost impressed."
    };
    private static final String[] LATE = {
        "Late payment. I am not angry, just disappointed. Very.",
        "Hiss. The penalty is coming for both of us.",
        "I knocked your wallet off the table. You deserved it."
    };
    private static final String[] OVER = {
        "Another bubble tea? My whiskers are trembling.",
        "That budget line just cried a little.",
        "Meow. Spend less, nap more."
    };
    private static final String[] FINE = {
        "Nice. Spending under control. Treat me to a fish.",
        "A calm wallet is a calm cat.",
        "Acceptable spending. Carry on."
    };

    public CatPet(String userId, String name, int health, int streakDays) {
        super(userId, name, health, streakDays);
    }

    @Override
    public String getPetType() { return "CAT"; }

    @Override
    public String getPersonality() { return "a sassy, sarcastic cat"; }

    @Override
    public String getAsciiFace() {
        String mood = getMood();
        if (mood.equals("HAPPY")) {
            return "(=^.^=)";
        } else if (mood.equals("OKAY")) {
            return "(=-.-=)";
        }
        return "(=;.;=)";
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