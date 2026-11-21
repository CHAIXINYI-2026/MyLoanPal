package myloanpal;

/**
 * A calm, wise turtle. Overrides every abstract method of Pet.
 */
public class TurtlePet extends Pet {
    private static final String[] ON_TIME = {
        "Slow and steady. You paid on time. Well done.",
        "Another month, another step toward freedom.",
        "Patience pays off, just like you did."
    };
    private static final String[] LATE = {
        "Late, but the road is long. Pay soon and breathe.",
        "A missed date is a lesson, not the end.",
        "Do not worry. Do not wait either."
    };
    private static final String[] OVER = {
        "The budget is a river. Do not let it overflow.",
        "A small treat is fine. A big habit is not.",
        "Pause before you buy. I will wait."
    };
    private static final String[] FINE = {
        "Peaceful spending. My shell feels light.",
        "Balance is the whole secret.",
        "Good. Keep walking."
    };

    public TurtlePet(String userId, String name, int health, int streakDays) {
        super(userId, name, health, streakDays);
    }

    @Override
    public String getPetType() { return "TURTLE"; }

    @Override
    public String getPersonality() { return "a calm, wise and patient turtle"; }

    @Override
    public String getAsciiFace() {
        String mood = getMood();
        if (mood.equals("HAPPY")) {
            return "(^_^)~";
        } else if (mood.equals("OKAY")) {
            return "(-_-)~";
        }
        return "(x_x)~";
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