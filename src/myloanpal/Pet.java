
package myloanpal;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;

/**
 * Abstract parent of all pets.
 */
public abstract class Pet {

    public static final int MAX_HEALTH = 100;
    public static final int MAX_HUNGER = 100;
    public static final int STARTING_COINS = 200;
    public static final int DAILY_CHECK_IN_REWARD = 10;
    public static final int MONTHLY_BUDGET_REWARD = 20;

    // CoinShop
    public static final int FEED_PRICE = 5;
    public static final int HUNGER_PER_FEED = 20;

    private String userId;
    private String name;
    private int health;
    private int hunger;
    private int coins;
    private int feeds;
    private int streakDays;
    private int lineCounter = 0;

    private int recoveryPayments = 0;

    private String lastCheckInDate = "";
    private String claimedBudgetRewardMonths = "";

    public Pet(String userId, String name, int health, int streakDays) {
        this.userId = userId;
        this.name = name;
        this.health = clamp(health);
        this.hunger = MAX_HUNGER;
        this.coins = STARTING_COINS;
        this.feeds = 0;
        this.streakDays = streakDays;
    }

    public abstract String getPetType();
    public abstract String getPersonality();
    public abstract String getAsciiFace();
    public abstract String reactToPayment(boolean onTime);
    public abstract String reactToSpending(boolean overBudget);

    public void changeHealth(int delta) {
        health = clamp(health + delta);
    }

    public boolean isInRecovery() {
        return health == 0;
    }

    public String getMood() {
        if (health >= 70) return "HAPPY";
        else if (health >= 30) return "OKAY";
        return "SICK";
    }

    protected String nextLine(String[] lines) {
        String line = lines[lineCounter % lines.length];
        lineCounter++;
        return line;
    }

    private int clamp(int value) {
        if (value < 0) return 0;
        if (value > MAX_HEALTH) return MAX_HEALTH;
        return value;
    }

    // Hunger
    public int getHunger() {
        return hunger;
    }

    public void setHunger(int hunger) {
        if (hunger < 0) {
            this.hunger = 0;
        } else if (hunger > MAX_HUNGER) {
            this.hunger = MAX_HUNGER;
        } else {
            this.hunger = hunger;
        }
    }

    public boolean isFull() {
        return hunger >= MAX_HUNGER;
    }

    public void changeHunger(int delta) {
        setHunger(hunger + delta);
    }

    // Coins
    public int getCoins() {
        return coins;
    }

    public void setCoins(int coins) {
        this.coins = Math.max(0, coins);
    }

    public void addCoins(int amount) {
        if (amount > 0 && coins <= Integer.MAX_VALUE - amount) {
            coins += amount;
        }
    }

    public boolean spendCoins(int amount) {
        if (amount <= 0 || coins < amount) {
            return false;
        }

        coins -= amount;
        return true;
    }

    // Feed inventory
    public int getFeeds() {
        return feeds;
    }

    public void setFeeds(int feeds) {
        this.feeds = Math.max(0, feeds);
    }

    public boolean buyFeed() {
        if (feeds == Integer.MAX_VALUE) {
            return false;
        }

        if (!spendCoins(FEED_PRICE)) {
            return false;
        }

        feeds++;
        return true;
    }

    // Daily Check-in
    public boolean canCheckInToday() {
        String today = LocalDate.now().toString();
        return !today.equals(lastCheckInDate);
    }

    public boolean claimDailyCheckIn() {
        if (!canCheckInToday()) {
            return false;
        }

        addCoins(DAILY_CHECK_IN_REWARD);
        lastCheckInDate = LocalDate.now().toString();

        return true;
    }

    // Monthly Budget Mission
    public boolean hasClaimedBudgetReward(String monthKey) {
        if (monthKey == null || monthKey.trim().isEmpty()) {
            return false;
        }

        String[] months = claimedBudgetRewardMonths.split(",");

        for (int i = 0; i < months.length; i++) {
            if (months[i].equals(monthKey.trim())) {
                return true;
            }
        }

        return false;
    }

    public boolean canClaimBudgetReward(String monthKey) {
        if (monthKey == null || monthKey.trim().isEmpty()) {
            return false;
        }

        try {
            YearMonth selectedMonth = YearMonth.parse(monthKey.trim());

            if (!selectedMonth.isBefore(YearMonth.now())) {
                return false;
            }

            return !hasClaimedBudgetReward(monthKey);

        } catch (DateTimeParseException e) {
            return false;
        }
    }

    public boolean claimBudgetReward(String monthKey) {
        if (!canClaimBudgetReward(monthKey)) {
            return false;
        }

        String month = monthKey.trim();

        addCoins(MONTHLY_BUDGET_REWARD);

        if (claimedBudgetRewardMonths.isEmpty()) {
            claimedBudgetRewardMonths = month;
        } else {
            claimedBudgetRewardMonths += "," + month;
        }

        return true;
    }

    // Health and pet activities
    private void adjust(int delta) {
        if (isInRecovery() && delta > 0) return;
        changeHealth(delta);
    }

    public void onExpense(boolean overBudget) {
        adjust(overBudget ? -5 : 1);
    }

    public void onLoggedToday() {
        streakDays++;
        adjust(1);
    }

    public void onMissedLogging() {
        streakDays = 0;
        adjust(-3);
    }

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

    public void onMonthEnd(boolean deficit) {
        adjust(deficit ? -8 : 2);
    }

    public void playWith() throws PetInRecoveryException {
        if (isInRecovery()) {
            throw new PetInRecoveryException(name
                    + " is in recovery and cannot play. "
                    + "Make 3 on-time loan payments to help it heal.");
        }

        changeHealth(1);
    }

    // Feed Mochi
    public boolean feed() {
        if (isInRecovery()) return false;
        if (isFull()) return false;
        if (feeds <= 0) return false;

        feeds--;
        changeHunger(HUNGER_PER_FEED);

        return true;
    }

    public boolean hasNewLook() {
        return streakDays >= 7;
    }

    // Save all pet information
    public String toLine() {
        return userId + "|" + getPetType() + "|" + name
                + "|" + health + "|" + streakDays
                + "|" + hunger + "|" + coins
                + "|" + lastCheckInDate
                + "|" + claimedBudgetRewardMonths
                + "|" + feeds;
    }

    // Read old and new pet data formats
    public static Pet fromLine(String line)
            throws InvalidInputException {

        String[] f = line.split("\\|", -1);

        if (f.length < 5 || f.length > 10) {
            throw new InvalidInputException("Bad pet line: " + line);
        }

        int health;
        int streak;
        int hunger = MAX_HUNGER;
        int coins = STARTING_COINS;
        int feeds = 0;

        String checkInDate = "";
        String claimedMonths = "";

        try {
            health = Integer.parseInt(f[3].trim());
            streak = Integer.parseInt(f[4].trim());

            if (f.length >= 6) {
                hunger = Integer.parseInt(f[5].trim());
            }

            if (f.length >= 7) {
                coins = Integer.parseInt(f[6].trim());
            }

            if (f.length >= 8) {
                checkInDate = f[7].trim();

                if (!checkInDate.isEmpty()) {
                    LocalDate.parse(checkInDate);
                }
            }

            if (f.length >= 9) {
                claimedMonths = f[8].trim();

                if (!claimedMonths.isEmpty()) {
                    String[] months = claimedMonths.split(",");

                    for (int i = 0; i < months.length; i++) {
                        YearMonth.parse(months[i]);
                    }
                }
            }

            if (f.length >= 10) {
                feeds = Integer.parseInt(f[9].trim());
            }

        } catch (NumberFormatException e) {
            throw new InvalidInputException(
                    "Bad number in pet line: " + line);

        } catch (DateTimeParseException e) {
            throw new InvalidInputException(
                    "Bad date in pet line: " + line);
        }

        if (health < 0 || health > MAX_HEALTH
                || hunger < 0 || hunger > MAX_HUNGER
                || coins < 0 || feeds < 0 || streak < 0) {
            throw new InvalidInputException(
                    "Invalid pet values: " + line);
        }

        String type = f[1].trim();

        Pet pet;

        if (type.equals("CAT")) {
            pet = new CatPet(f[0], f[2], health, streak);
        } else {
            throw new InvalidInputException(
                    "Unknown pet type: " + type);
        }

        pet.setHunger(hunger);
        pet.setCoins(coins);
        pet.setFeeds(feeds);
        pet.lastCheckInDate = checkInDate;
        pet.claimedBudgetRewardMonths = claimedMonths;

        return pet;
    }

    // Getters and setters
    public String getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public int getHealth() {
        return health;
    }

    public int getStreakDays() {
        return streakDays;
    }

    public void setStreakDays(int streakDays) {
        this.streakDays = streakDays;
    }
}
