package myloanpal;

/**
 * The single entry point for pet rules. Other pages call one method here
 * after something happens (an expense, a repayment, month end), and the pet's
 * health is updated and saved. Each method returns a short message that the
 * page can show to the student.
 */
public class PetCoordinator {
    private static final int MAX_LOG_USERS = 100;

    private PetManager petManager;

    // Remembers the last day each student's logging was counted (kept while the program runs).
    private String[] loggedUsers = new String[MAX_LOG_USERS];
    private String[] loggedDates = new String[MAX_LOG_USERS];
    private int loggedCount = 0;

    public PetCoordinator(PetManager petManager) {
        this.petManager = petManager;
    }

    /** Returns the student's pet. A student who has none adopts a default cat. */
    public Pet getOrAdoptPet(String userId) throws InvalidInputException {
        Pet pet = petManager.findByUserId(userId);
        if (pet == null) {
            pet = adopt(userId, "CAT", "Mochi");
        }
        return pet;
    }

    /** Adopts a new pet (CAT, TURTLE or DOG) for a student and saves it. */
    public Pet adopt(String userId, String type, String name) throws InvalidInputException {
        if (userId == null || userId.trim().isEmpty()) {
            throw new InvalidInputException("User ID cannot be empty.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidInputException("Pet name cannot be empty.");
        }
        String id = userId.trim();
        String petName = name.trim().replace("|", " ");
        String t = (type == null) ? "" : type.trim().toUpperCase();

        Pet pet;
        if (t.equals("CAT")) {
            pet = new CatPet(id, petName, 60, 0);
        } else if (t.equals("TURTLE")) {
            pet = new TurtlePet(id, petName, 60, 0);
        } else if (t.equals("DOG")) {
            pet = new DogPet(id, petName, 60, 0);
        } else {
            throw new InvalidInputException("Unknown pet type: " + type);
        }
        petManager.add(pet);
        petManager.save();
        return pet;
    }

    /** After the student records an expense. */
    public String afterExpense(String userId, boolean overBudget) {
        Pet pet = petFor(userId);
        if (pet == null) {
            return "";
        }
        int before = pet.getHealth();
        pet.onExpense(overBudget);
        return finish(pet, before);
    }

    /** After a loan repayment. */
    public String afterPayment(String userId, boolean onTime, boolean paidExtra) {
        Pet pet = petFor(userId);
        if (pet == null) {
            return "";
        }
        int before = pet.getHealth();
        pet.onPayment(onTime, paidExtra);
        return finish(pet, before);
    }

    /** At month end: a deficit hurts, a surplus helps. */
    public String afterMonthEnd(String userId, boolean deficit) {
        Pet pet = petFor(userId);
        if (pet == null) {
            return "";
        }
        int before = pet.getHealth();
        pet.onMonthEnd(deficit);
        return finish(pet, before);
    }

    /** After the student logs a transaction. The streak counts once per day. */
    public String afterLoggedToday(String userId, String date) {
        Pet pet = petFor(userId);
        if (pet == null) {
            return "";
        }
        int found = -1;
        for (int i = 0; i < loggedCount; i++) {
            if (loggedUsers[i].equals(userId)) {
                found = i;
                break;
            }
        }
        if (found >= 0) {
            if (loggedDates[found].equals(date)) {
                return pet.getName() + " already counted today's logging.";
            }
            loggedDates[found] = date;
        } else if (loggedCount < MAX_LOG_USERS) {
            loggedUsers[loggedCount] = userId;
            loggedDates[loggedCount] = date;
            loggedCount++;
        }
        int before = pet.getHealth();
        pet.onLoggedToday();
        return finish(pet, before);
    }

    // ---------- helpers ----------
    /** Finds the pet, adopting a default one if needed. Returns null only if the list is full. */
    private Pet petFor(String userId) {
        try {
            return getOrAdoptPet(userId);
        } catch (InvalidInputException e) {
            return null;
        }
    }

    /** Saves the pet and describes what happened to its health. */
    private String finish(Pet pet, int before) {
        petManager.save();
        int after = pet.getHealth();
        if (after == before) {
            return pet.getName() + "'s health stays at " + after + ".";
        }
        String direction = (after > before) ? "rises" : "drops";
        return pet.getName() + "'s health " + direction + " from " + before + " to " + after + ".";
    }
}