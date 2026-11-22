package myloanpal;

/**
 * Makes a pet talk. It asks the AI for a reply in the pet's personality.
 * If the AI is unavailable it catches AIServiceException and uses the pet's
 * preset lines instead, so the program keeps working.
 */
public class PetTalker {
    private static final int MAX_REPLY_LENGTH = 300;

    private AIHelper ai;
    private boolean lastUsedAI = false;

    public PetTalker(AIHelper ai) {
        this.ai = ai;
    }

    /** True if the most recent reply came from the AI, false if it was a preset line. */
    public boolean lastReplyWasAI() {
        return lastUsedAI;
    }

    /** The pet reacts to a spending record. */
    public String talkAboutSpending(Pet pet, String category, double amount, boolean overBudget) {
        String event = "The student just spent RM" + String.format("%.2f", amount)
                + " on " + category + ". "
                + (overBudget ? "This category is now over its monthly budget."
                              : "This category is still within its monthly budget.");
        String fallback = pet.reactToSpending(overBudget);
        return speak(pet, event, fallback);
    }

    /** The pet reacts to a loan repayment. */
    public String talkAboutPayment(Pet pet, double amount, boolean onTime) {
        String event = "The student just repaid RM" + String.format("%.2f", amount)
                + " of their education loan. "
                + (onTime ? "The payment was on time." : "The payment was late.");
        String fallback = pet.reactToPayment(onTime);
        return speak(pet, event, fallback);
    }
    
        /** The pet says something when the student checks on it. */
    public String talkDaily(Pet pet) {
        String event = "The student just opened the app to check on you. "
                + "Say something that fits how you feel right now.";
        String fallback = pet.reactToSpending(pet.getMood().equals("SICK"));
        return speak(pet, event, fallback);
    }

    /** Builds the prompt, asks the AI, logs the reply, or falls back to the preset line. */
    private String speak(Pet pet, String event, String fallback) {
        String prompt = buildPrompt(pet, event);
        try {
            String reply = clean(ai.ask(prompt));
            if (reply.isEmpty()) {
                throw new AIServiceException("The AI returned an empty reply.");
            }
            AIHelper.logReply(pet.getUserId(), "PET", reply);
            lastUsedAI = true;
            return reply;
        } catch (AIServiceException e) {
            lastUsedAI = false;
            return fallback;
        }
    }

    /** Builds the prompt text sent to the AI. */
    private String buildPrompt(Pet pet, String event) {
        return "You are " + pet.getPersonality() + " named " + pet.getName()
                + ", a virtual pet in a student budgeting app. "
                + "Your health is " + pet.getHealth() + " out of 100, so you feel "
                + pet.getMood() + ". "
                + event + " "
                + "Reply in character in at most 40 words (two short sentences) in English, "
                + "and include one practical money tip. "
                + "Do not use emojis, markdown or quotation marks.";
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
            String part = result.substring(0, MAX_REPLY_LENGTH);
            int end = Math.max(part.lastIndexOf(". "),
                    Math.max(part.lastIndexOf("! "), part.lastIndexOf("? ")));
            if (end > 40) {
                result = part.substring(0, end + 1);      // stop after a full sentence
            } else {
                int cut = part.lastIndexOf(' ');
                result = part.substring(0, cut > 0 ? cut : part.length()) + "...";
            }
        }
        return result;
    }
}