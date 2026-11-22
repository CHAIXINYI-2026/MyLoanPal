package myloanpal;

/**
 * Abstract parent of all pets. Holds health and streak, and defines
 * the behaviour that each pet personality must provide.
 */
public abstract class Pet {
    public static final int MAX_HEALTH = 100;

    private String userId;
    private String name;
    private int health;
    private int streakDays;
    private int lineCounter = 0;   // rotates through the preset lines

    public Pet(String userId, String name, int health, int streakDays) {
        this.userId = userId;
        this.name = name;
        this.health = clamp(health);
        this.streakDays = streakDays;
    }

    // ---------- abstract methods: every pet must override these ----------
    /** Returns the type word used in pets.txt, e.g. CAT. */
    public abstract String getPetType();

    /** Returns a short personality description, also used in AI prompts. */
    public abstract String getPersonality();

    /** Returns a one-line ASCII face that matches the current mood. */
    public abstract String getAsciiFace();

    /** Preset reaction to a loan repayment. */
    public abstract String reactToPayment(boolean onTime);

    /** Preset reaction to spending. */
    public abstract String reactToSpending(boolean overBudget);

    // ---------- shared behaviour ----------
    /** Adds delta to health and keeps it between 0 and 100. */
    public void changeHealth(int delta) {
        health = clamp(health + delta);
    }

    /** A pet with 0 health is in recovery. */
    public boolean isInRecovery() {
        return health == 0;
    }

    /** Returns HAPPY, OKAY or SICK from the health value. */
    public String getMood() {
        if (health >= 70) {
            return "HAPPY";
        } else if (health >= 30) {
            return "OKAY";
        }
        return "SICK";
    }

    /** Picks the next preset line in turn, so the pet does not repeat itself. */
    protected String nextLine(String[] lines) {
        String line = lines[lineCounter % lines.length];
        lineCounter++;
        return line;
    }

    private int clamp(int value) {
        if (value < 0) {
            return 0;
        }
        if (value > MAX_HEALTH) {
            return MAX_HEALTH;
        }
        return value;
    }

        // ---------- health rules ----------
    private int recoveryPayments = 0;   // on-time payments made while in recovery

    /** Raises health normally, but a pet in recovery can only heal through on-time payments. */
    private void adjust(int delta) {
        if (isInRecovery() && delta > 0) {
            return;
        }
        changeHealth(delta);
    }

    /** A logged expense: over budget hurts, staying within budget helps a little. */
    public void onExpense(boolean overBudget) {
        adjust(overBudget ? -5 : 1);
    }

    /** The student logged a transaction today: the streak grows. */
    public void onLoggedToday() {
        streakDays++;
        adjust(1);
    }

    /** The student missed logging for more than 3 days: the streak is lost. */
    public void onMissedLogging() {
        streakDays = 0;
        adjust(-3);
    }

    /** A loan repayment. Paying extra gives a bigger boost; late payment hurts. */
    public void onPayment(boolean onTime, boolean paidExtra) {
        if (isInRecovery()) {
            if (onTime) {
                recoveryPayments++;
                if (recoveryPayments >= 3) {
                    changeHealth(30);
                    recoveryPayments = 0;
                }
            } else {
                recoveryPayments = 0;
            }
            return;
        }
        if (onTime) {
            adjust(paidExtra ? 8 : 4);
        } else {
            adjust(-10);
        }
    }

    /** Month end: a deficit (spent more than earned) hurts, a surplus helps. */
    public void onMonthEnd(boolean deficit) {
        adjust(deficit ? -8 : 2);
    }
    
    /** Playing with the pet gives a small health boost. A pet in recovery must rest instead. */
    public void playWith() throws PetInRecoveryException {
        if (isInRecovery()) {
            throw new PetInRecoveryException(name
                    + " is in recovery and cannot play. Make 3 on-time loan payments to help it heal.");
        }
        changeHealth(1);
    }

    /** A new look unlocks after 7 days in a row of logging. */
    public boolean hasNewLook() {
        return streakDays >= 7;
    }
    
    // ---------- file support (format: userId|petType|petName|health|streakDays) ----------
    public String toLine() {
        return userId + "|" + getPetType() + "|" + name + "|" + health + "|" + streakDays;
    }

    /** Builds a pet from one line of pets.txt. */
    public static Pet fromLine(String line) throws InvalidInputException {
        String[] f = line.split("\\|", -1);
        if (f.length != 5) {
            throw new InvalidInputException("Bad pet line: " + line);
        }
        int health;
        int streak;
        try {
            health = Integer.parseInt(f[3].trim());
            streak = Integer.parseInt(f[4].trim());
        } catch (NumberFormatException e) {
            throw new InvalidInputException("Bad number in pet line: " + line);
        }
        String type = f[1].trim();
        if (type.equals("CAT")) {
            return new CatPet(f[0], f[2], health, streak);
        } else if (type.equals("TURTLE")) {
            return new TurtlePet(f[0], f[2], health, streak);
        } else if (type.equals("DOG")) {
            return new DogPet(f[0], f[2], health, streak);
        }
        throw new InvalidInputException("Unknown pet type: " + type);
    }

    // ---------- getters and setters ----------
    public String getUserId() { return userId; }
    public String getName() { return name; }
    public int getHealth() { return health; }
    public int getStreakDays() { return streakDays; }
    public void setStreakDays(int streakDays) { this.streakDays = streakDays; }
}