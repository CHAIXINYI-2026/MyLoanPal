package myloanpal;

/**
 * The repayment strategy coach. It sends the student's money figures to the AI,
 * which explains the interest and suggests a realistic monthly repayment.
 * If the AI is unavailable it catches AIServiceException and works out
 * a simple offline answer from the same numbers, so the feature never fails.
 */
public class RepaymentCoach {
    private static final int MAX_REPLY_LENGTH = 700;
    private static final double SAVE_SHARE = 0.7;   // share of the surplus used for repayment

    private AIHelper ai;
    private boolean lastUsedAI = false;

    public RepaymentCoach(AIHelper ai) {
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

    /** Builds the prompt text sent to the AI with simple, clear 3-line formatting. */
    private String buildPrompt(double income, double expense, double surplus,
                               double balance, double rate, double minPayment) {
        return "You are Mochi, a warm and simple financial coach for a university student in Malaysia. "
                + "Student numbers (in RM): monthly income " + money(income)
                + ", spending " + money(expense)
                + ", surplus " + money(surplus)
                + ", loan balance " + money(balance)
                + ", annual interest rate " + rate + "%"
                + ", minimum payment " + money(minPayment) + ". "
                + "Write a super clear, beginner-friendly reply in plain English (no jargon, no markdown, no emojis) "
                + "using EXACTLY these 3 short lines separated by a blank line:\n"
                + "Monthly Interest: [1 simple sentence showing how much interest is added this month in RM]\n"
                + "Suggested Plan: [1 simple sentence recommending a realistic monthly payment in RM and how many months or years to finish]\n"
                + "Mochi's Tip: [1 short, practical tip to save extra money]\n"
                + "Keep each line under 25 words.";
    }

    // ---------- offline answer ----------
    /** A rule-based answer used when the AI cannot be reached, formatted in 3 clean lines. */
    private String offlineAdvice(double surplus, double balance, double rate, double minPayment) {
        double interest = balance * rate / 100.0 / 12.0;
        String line1 = "Monthly Interest: At " + rate + "% a year on RM " + money(balance)
                + ", about RM " + money(interest) + " in interest is added each month.";

        if (surplus <= 0) {
            return line1
                    + "\n\nSuggested Plan: You have no surplus right now, so pay the RM "
                    + money(minPayment) + " minimum first."
                    + "\n\nMochi's Tip: Cut back on your biggest spending category to free up repayment cash.";
        }
        double suggested = surplus * SAVE_SHARE;
        if (suggested < minPayment) {
            suggested = minPayment;
        }
        if (suggested > surplus) {
            return line1
                    + "\n\nSuggested Plan: Your RM " + money(surplus) + " surplus is below the RM "
                    + money(minPayment) + " minimum payment."
                    + "\n\nMochi's Tip: Trim about RM " + money(minPayment - surplus)
                    + " from monthly expenses to cover the minimum safely.";
        }
        int months = monthsToPayoff(balance, rate, suggested);
        if (months < 0) {
            return line1
                    + "\n\nSuggested Plan: RM " + money(suggested)
                    + " per month barely covers interest, so aim slightly higher."
                    + "\n\nMochi's Tip: Even adding RM 20 to RM 50 extra each month helps reduce your principal.";
        }
        return line1
                + "\n\nSuggested Plan: Pay RM " + money(suggested) + " a month to clear your loan in about "
                + months + " months (" + String.format("%.1f", months / 12.0) + " years)."
                + "\n\nMochi's Tip: Paying a little extra whenever you have leftover allowance saves interest.";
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

    /** Cleans unsupported characters while preserving line breaks so paragraphs stay readable. */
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
        // Collapse extra spaces on each line and limit consecutive blank lines to at most two newlines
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