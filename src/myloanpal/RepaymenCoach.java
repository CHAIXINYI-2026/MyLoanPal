package myloanpal;

/**
 * The repayment strategy coach. It sends the student's money figures to the AI,
 * which explains the interest and suggests a realistic monthly repayment.
 * If the AI is unavailable it catches AIServiceException and works out
 * a simple offline answer from the same numbers, so the feature never fails.
 */
public class RepaymenCoach {
    private static final int MAX_REPLY_LENGTH = 700;
    private static final double SAVE_SHARE = 0.7;   // share of the surplus used for repayment

    private AIHelper ai;
    private boolean lastUsedAI = false;

    public RepaymenCoach(AIHelper ai) {
        this.ai = ai;
    }

    /** True if the most recent advice came from the AI, false if it was the offline answer. */
    public boolean lastReplyWasAI() {
        return lastUsedAI;
    }

    /** Returns advice for one student. All money values are in RM per month, except the balance. */
    public String advise(String userId, double monthlyIncome, double avgExpense, double surplus,
                         double loanBalance, double annualRatePercent, double minPayment) {
        if (loanBalance <= 0) {
            lastUsedAI = false;
            return "You have no outstanding loan balance. Well done!";
        }
        String prompt = buildPrompt(monthlyIncome, avgExpense, surplus,
                loanBalance, annualRatePercent, minPayment);
        try {
            String reply = clean(ai.ask(prompt));
            if (reply.isEmpty()) {
                throw new AIServiceException("The AI returned an empty reply.");
            }
            AIHelper.logReply(userId, "COACH", reply);
            lastUsedAI = true;
            return reply;
        } catch (AIServiceException e) {
            lastUsedAI = false;
            return offlineAdvice(surplus, loanBalance, annualRatePercent, minPayment);
        }
    }

    /** Builds the prompt text sent to the AI. */
    private String buildPrompt(double income, double expense, double surplus,
                               double balance, double rate, double minPayment) {
        return "You are a friendly financial coach for a university student in Malaysia. "
                + "Facts, all amounts in RM: monthly income " + money(income)
                + ", average monthly spending " + money(expense)
                + ", average monthly surplus " + money(surplus)
                + ", remaining education loan balance " + money(balance)
                + ", annual interest rate " + rate + " percent"
                + ", minimum monthly payment " + money(minPayment) + ". "
                + "In plain language: first explain how the interest on this loan is worked out "
                + "each month using these numbers; then recommend one realistic monthly repayment "
                + "and say roughly how many months it would take to finish; then give one practical "
                + "tip to free up more money. "
                + "Keep it under 120 words. Use English only, no emojis, no markdown and no lists.";
    }

    // ---------- offline answer ----------
    /** A rule-based answer used when the AI cannot be reached. */
    private String offlineAdvice(double surplus, double balance, double rate, double minPayment) {
        double interest = balance * rate / 100.0 / 12.0;
        String start = "Offline advice: your balance is RM " + money(balance) + " at " + rate
                + "% a year, so about RM " + money(interest) + " of interest is added each month. ";

        if (surplus <= 0) {
            return start + "You have no monthly surplus right now. Pay at least the minimum of RM "
                    + money(minPayment) + " and look at your biggest spending category first.";
        }
        double suggested = surplus * SAVE_SHARE;
        if (suggested < minPayment) {
            suggested = minPayment;
        }
        if (suggested > surplus) {
            return start + "Your surplus of RM " + money(surplus) + " is below the minimum payment of RM "
                    + money(minPayment) + ". Try to cut about RM " + money(minPayment - surplus)
                    + " from your monthly spending.";
        }
        int months = monthsToPayoff(balance, rate, suggested);
        if (months < 0) {
            return start + "A payment of RM " + money(suggested)
                    + " barely covers the interest. Aim for a higher monthly payment.";
        }
        return start + "A realistic repayment is RM " + money(suggested) + " a month, "
                + "which would clear the loan in about " + months + " months ("
                + String.format("%.1f", months / 12.0) + " years). "
                + "Paying a little extra each month shortens this and saves interest.";
    }

    /** Months needed to clear the balance with a fixed payment; -1 if the payment cannot cover the interest. */
    private int monthsToPayoff(double balance, double annualRatePercent, double payment) {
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

    // ---------- helpers ----------
    private String money(double value) {
        return String.format("%.2f", value);
    }

    /** Removes characters the console cannot show, joins lines and limits the length. */
    private String clean(String text) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '\n' || c == '\r' || c == '\t') {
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
        String result = sb.toString().replaceAll(" +", " ").trim();
        if (result.length() > MAX_REPLY_LENGTH) {
            int cut = result.lastIndexOf(' ', MAX_REPLY_LENGTH);
            result = result.substring(0, cut > 0 ? cut : MAX_REPLY_LENGTH) + "...";
        }
        return result;
    }
}