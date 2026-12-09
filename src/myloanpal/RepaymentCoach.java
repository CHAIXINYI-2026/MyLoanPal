package myloanpal;

/**
 * Holistic AI Companion & Financial Coach (Mochi).
 * Handles loan repayment strategy, budgeting, study stress, campus life,
 * and open-ended student Q&A with a fixed-size conversation memory array.
 */
public class RepaymentCoach {

    public static final String STRATEGY_BALANCED = "BALANCED";
    public static final String STRATEGY_AGGRESSIVE = "AGGRESSIVE";
    public static final String STRATEGY_GENTLE = "GENTLE";

    private static final int MAX_REPLY_LENGTH = 1100;
    private static final int MEMORY_SIZE = 6;

    // Fixed-size array storing recent Q&A pairs for natural follow-up conversations
    private String[] memory = new String[MEMORY_SIZE];
    private int memoryCount = 0;

    private AIHelper ai;
    private boolean lastUsedAI = false;
    private int angleCounter = 0;

    public RepaymentCoach(AIHelper ai) {
        this.ai = ai;
    }

    public boolean lastReplyWasAI() {
        return lastUsedAI;
    }

    public void clearMemory() {
        for (int i = 0; i < MEMORY_SIZE; i++) {
            memory[i] = null;
        }
        memoryCount = 0;
    }

    /** Backward-compatible entry point. */
    public String advise(String userId, double monthlyIncome, double avgExpense, double surplus,
                         double loanBalance, double annualRatePercent, double minPayment) {
        return adviseWithStrategy(userId, monthlyIncome, avgExpense, surplus,
                loanBalance, annualRatePercent, minPayment, STRATEGY_BALANCED);
    }

    /** Generates a holistic repayment & cash-flow plan for the chosen strategy. */
    public String adviseWithStrategy(String userId, double monthlyIncome, double avgExpense, double surplus,
                                     double loanBalance, double annualRatePercent, double minPayment,
                                     String strategy) {
        int angle = angleCounter++;
        double share = getShareForStrategy(strategy);
        double suggested = computeSuggestedPayment(surplus, minPayment, share);

        String[] angles = {
            "Compare interest saved vs minimum payment and suggest how to split leftover cash.",
            "Highlight practical Malaysian university student tips (food, Grab/transport, subscriptions) to boost surplus.",
            "Explain how adding RM 30-50 extra per month accelerates debt freedom.",
            "Balance loan payoff speed with keeping an emergency buffer and keeping Mochi healthy."
        };

        String prompt = buildBaseContext(monthlyIncome, avgExpense, surplus, loanBalance, annualRatePercent, minPayment)
                + "Selected repayment mode: " + strategy + " (suggested monthly loan payment: RM " + money(suggested) + "). "
                + "Coaching focus for this turn: " + angles[angle % angles.length] + " "
                + "Give a warm, structured, easy-to-read response in plain English (NO markdown symbols like ** or #, NO emojis) "
                + "organized into 3 short labeled paragraphs separated by a blank line:\n"
                + "1. Cash Flow & Interest Snapshot: ...\n"
                + "2. Recommended Action Plan: ...\n"
                + "3. Mochi's Smart Tip: ...\n"
                + "Keep the entire reply concise (under 130 words) and grounded in the student's RM numbers.";

        try {
            String reply = clean(ai.ask(prompt));
            if (reply.isEmpty()) {
                throw new AIServiceException("Empty AI response");
            }
            remember("Generate " + strategy + " plan", reply);
            AIHelper.logReply(userId, "COACH_" + strategy, reply);
            lastUsedAI = true;
            return reply;
        } catch (AIServiceException e) {
            lastUsedAI = false;
            String fallback = offlinePlan(monthlyIncome, avgExpense, surplus, loanBalance, annualRatePercent, minPayment, strategy, angle);
            remember("Generate " + strategy + " plan", fallback);
            return fallback;
        }
    }

    /** Answers ANY topic—study stress, campus life, productivity, or personal finance—with memory. */
    public String chatWithMochi(String userId, String userMessage, double monthlyIncome, double avgExpense,
                                double surplus, double loanBalance, double annualRatePercent, double minPayment,
                                String strategy) {
        String q = (userMessage == null) ? "" : userMessage.trim();
        if (q.isEmpty()) {
            return adviseWithStrategy(userId, monthlyIncome, avgExpense, surplus,
                    loanBalance, annualRatePercent, minPayment, strategy);
        }

        StringBuilder prompt = new StringBuilder();
        prompt.append(buildBaseContext(monthlyIncome, avgExpense, surplus, loanBalance, annualRatePercent, minPayment));
        prompt.append("Current preferred strategy mode: ").append(strategy).append(". ");

        if (memoryCount > 0) {
            prompt.append("Recent conversation context:\n");
            for (int i = 0; i < memoryCount; i++) {
                prompt.append(memory[i]).append("\n");
            }
        }

        prompt.append("Student's message: \"").append(q).append("\"\n");
        prompt.append("Respond as Mochi, a warm, witty, and supportive companion for a university student in Malaysia. ");
        prompt.append("You can chat about ANY topic—study stress, exam prep, campus life, time management, career advice, casual chat, ");
        prompt.append("or personal finance—and naturally reference the student's RM numbers ONLY when the question relates to money. ");
        prompt.append("Use plain English with short readable paragraphs separated by a blank line. ");
        prompt.append("Do NOT use markdown (** or #) or emojis. Keep it friendly, practical, and under 140 words.");

        try {
            String reply = clean(ai.ask(prompt.toString()));
            if (reply.isEmpty()) {
                throw new AIServiceException("Empty AI response");
            }
            remember(q, reply);
            AIHelper.logReply(userId, "COACH_CHAT", reply);
            lastUsedAI = true;
            return reply;
        } catch (AIServiceException e) {
            System.err.println("[AI Debug] " + e.getMessage());
            lastUsedAI = false;
            lastUsedAI = false;
            String fallback = offlineChat(q, monthlyIncome, avgExpense, surplus, loanBalance, annualRatePercent, minPayment);
            remember(q, fallback);
            return fallback;
        }
    }

    private String buildBaseContext(double income, double expense, double surplus,
                                    double balance, double rate, double minPayment) {
        return "You are Mochi, a friendly AI companion and financial coach inside the MyLoanPal student app (currency: RM). "
                + "Background student profile -> Monthly Income: RM " + money(income)
                + ", Monthly Spending: RM " + money(expense)
                + ", Net Monthly Surplus: RM " + money(surplus)
                + ", Active Loan Balance: RM " + money(balance)
                + ", Annual Interest Rate: " + rate + "%"
                + ", Minimum Monthly Loan Payment: RM " + money(minPayment) + ". ";
    }

    private void remember(String question, String answer) {
        String shortAns = answer.replace("\n", " ");
        if (shortAns.length() > 160) {
            shortAns = shortAns.substring(0, 160) + "...";
        }
        String entry = "Student: " + question + " | Mochi: " + shortAns;
        if (memoryCount < MEMORY_SIZE) {
            memory[memoryCount++] = entry;
        } else {
            for (int i = 0; i < MEMORY_SIZE - 1; i++) {
                memory[i] = memory[i + 1];
            }
            memory[MEMORY_SIZE - 1] = entry;
        }
    }

    // ---------- Financial Math Helpers ----------

    public double getShareForStrategy(String strategy) {
        if (STRATEGY_AGGRESSIVE.equalsIgnoreCase(strategy)) {
            return 0.90;
        }
        if (STRATEGY_GENTLE.equalsIgnoreCase(strategy)) {
            return 0.45;
        }
        return 0.70;
    }

    public double computeSuggestedPayment(double surplus, double minPayment, double share) {
        if (surplus <= 0) {
            return Math.max(0, minPayment);
        }
        double suggested = surplus * share;
        if (suggested < minPayment) {
            suggested = Math.min(surplus, minPayment);
        }
        return suggested;
    }

    public int monthsToPayoff(double balance, double annualRatePercent, double payment) {
        if (balance <= 0) {
            return 0;
        }
        if (payment <= 0) {
            return -1;
        }
        double r = annualRatePercent / 100.0 / 12.0;
        if (r == 0) {
            return (int) Math.ceil(balance / payment);
        }
        if (payment <= balance * r) {
            return -1;
        }
        double n = -Math.log(1 - r * balance / payment) / Math.log(1 + r);
        return (int) Math.ceil(n);
    }

    // ---------- Rich Offline Fallbacks ----------

    private String offlinePlan(double income, double expense, double surplus, double balance,
                               double rate, double minPayment, String strategy, int angle) {
        if (balance <= 0) {
            double saveGoal = Math.max(0, surplus * 0.6);
            return "1. Cash Flow & Interest Snapshot: You have RM 0.00 in active loans and a monthly surplus of RM "
                    + money(surplus) + ".\n\n"
                    + "2. Recommended Action Plan: Channel RM " + money(saveGoal)
                    + "/month into your Savings Pool to build a 3-month student emergency fund of RM "
                    + money(expense * 3) + ".\n\n"
                    + "3. Mochi's Smart Tip: Keep logging daily expenses to earn coins and unlock Mochi's streak rewards!";
        }

        double interest = balance * rate / 100.0 / 12.0;
        double share = getShareForStrategy(strategy);
        double suggested = Math.max(minPayment, surplus > 0 ? surplus * share : minPayment);
        int months = monthsToPayoff(balance, rate, suggested);
        int minMonths = monthsToPayoff(balance, rate, minPayment);

        String[] tips = {
            "Set up an automatic transfer on allowance day so your loan payment happens before impulse spending.",
            "Try the 50/30/20 student rule: keep essentials under RM " + money(income * 0.5) + " to protect your surplus.",
            "Prepping meals or sharing rides twice a week easily frees up RM 40-60/month for extra principal.",
            "Keep leftover surplus in your Savings Pool as an exam-week buffer so you never miss a due date."
        };

        String p1 = "1. Cash Flow & Interest Snapshot: From RM " + money(income) + " income and RM "
                + money(expense) + " spending, your surplus is RM " + money(surplus)
                + ", while monthly loan interest is ~RM " + money(interest) + ".";

        String p2;
        if (surplus < minPayment) {
            p2 = "2. Recommended Action Plan: Your surplus is RM " + money(minPayment - surplus)
                    + " short of the RM " + money(minPayment)
                    + " minimum—trim discretionary spending first so Mochi stays healthy.";
        } else if (months < 0) {
            p2 = "2. Recommended Action Plan: Pay above RM " + money(interest + 25)
                    + "/month so your balance shrinks instead of only covering interest.";
        } else {
            String savedStr = (minMonths > months)
                    ? " (saving " + (minMonths - months) + " months vs minimum pay)."
                    : ".";
            p2 = "2. Recommended Action Plan: Under " + strategy.toLowerCase() + " mode, pay RM "
                    + money(suggested) + "/month to finish in ~" + months + " months" + savedStr;
        }

        return p1 + "\n\n" + p2 + "\n\n3. Mochi's Smart Tip: " + tips[angle % tips.length];
    }

    private String offlineChat(String q, double income, double expense, double surplus,
                               double balance, double rate, double minPayment) {
        String lower = q.toLowerCase();
        double basePay = Math.max(minPayment, surplus > 0 ? surplus * 0.70 : minPayment);

        if (lower.contains("stress") || lower.contains("exam") || lower.contains("tired") || lower.contains("study")) {
            return "Take a deep breath—you are doing better than you think! Break today's revision into two 25-minute "
                    + "Pomodoro blocks with a 5-minute stretch and water break in between.\n\n"
                    + "And don't worry about money during exam week: switch to Gentle mode so your RM "
                    + money(minPayment) + " minimum stays covered while you focus 100% on your papers.";
        }

        if (lower.contains("routine") || lower.contains("schedule") || lower.contains("time") || lower.contains("habit")) {
            return "Here is a simple weekly campus routine: spend 10 minutes every Sunday night reviewing your classes "
                    + "and checking your RM " + money(surplus) + " monthly surplus.\n\n"
                    + "Batch-prep two easy meals or snacks early in the week—it saves both late-night study time and around RM 30-50 in delivery fees!";
        }

        if (lower.contains("budget") || lower.contains("spend") || lower.contains("expense")) {
            double ratio = income > 0 ? (expense / income) * 100.0 : 0;
            return "You are currently spending " + String.format("%.0f", ratio) + "% of your RM "
                    + money(income) + " monthly income (RM " + money(expense) + ").\n\n"
                    + (ratio <= 70
                    ? "That is a healthy student spending ratio! You still have RM " + money(surplus)
                    + " left over for loan repayment and savings."
                    : "Try capping non-essential spending by 10-15% (about RM " + money(expense * 0.12)
                    + ") to give yourself more breathing room.");
        }

        if (lower.contains("50") || lower.contains("extra") || lower.contains("faster")) {
            int m1 = monthsToPayoff(balance, rate, basePay);
            int m2 = monthsToPayoff(balance, rate, basePay + 50);
            int diff = (m1 > 0 && m2 > 0) ? Math.max(0, m1 - m2) : 0;
            return "Boosting your monthly payment by RM 50 (from RM " + money(basePay) + " to RM "
                    + money(basePay + 50) + ") cuts about " + diff + " months off your repayment timeline.\n\n"
                    + "Every extra ringgit goes straight to principal, reducing the interest charged next month.";
        }

        if (lower.contains("save") || lower.contains("saving") || lower.contains("emergency") || lower.contains("pool")) {
            double emergencyTarget = expense * 3;
            return "With monthly expenses of RM " + money(expense) + ", a solid student emergency target is RM "
                    + money(emergencyTarget) + " (3 months of essentials).\n\n"
                    + "If your loan rate is low (" + rate + "%), split your RM " + money(surplus)
                    + " surplus 70% toward the loan and 30% (RM " + money(Math.max(0, surplus * 0.3))
                    + ") into your Savings Pool.";
        }

        return "I'm right here with you! Whether you want help planning your study week, managing campus life, "
                + "or stretching your RM " + money(surplus) + " monthly surplus, just tell me what's on your mind.";
    }

    private String money(double value) {
        return String.format("%.2f", value);
    }

    private String clean(String text) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '\r') {
                continue;
            } else if (c == '\n') {
                sb.append('\n');
            } else if (c == '\t') {
                sb.append(' ');
            } else if (c >= 32 && c <= 126) {
                sb.append(c);
            } else if (c == '\u2019' || c == '\u2018') {
                sb.append('\'');
            } else if (c == '\u201C' || c == '\u201D') {
                sb.append('"');
            } else if (c == '\u2013' || c == '\u2014') {
                sb.append('-');
            }
        }
        String result = sb.toString()
                .replaceAll("[ ]+", " ")
                .replaceAll(" *\n *", "\n")
                .replaceAll("\n{3,}", "\n\n")
                .trim();

        if (result.length() > MAX_REPLY_LENGTH) {
            int cut = result.lastIndexOf(' ', MAX_REPLY_LENGTH);
            result = result.substring(0, cut > 0 ? cut : MAX_REPLY_LENGTH) + "...";
        }
        return result;
    }
}