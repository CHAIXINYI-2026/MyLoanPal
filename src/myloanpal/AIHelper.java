
package myloanpal;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

/**
 * Sends every AI request through ask(String prompt).
 * Version 1: only reads the API key and throws AIServiceException when it is missing.
 */
public class AIHelper {
    private static final String CONFIG_FILE = "config.txt";
    private static final String KEY_PREFIX = "API_KEY=";
    private static final String PLACEHOLDER = "put-your-key-here";

    /** Reads the API key from config.txt, or throws if it is missing or still a placeholder. */
    private String readApiKey() throws AIServiceException {
        File file = new File(CONFIG_FILE);
        if (!file.exists()) {
            throw new AIServiceException("config.txt not found. AI features are unavailable.");
        }
        try {
            Scanner in = new Scanner(file);
            while (in.hasNextLine()) {
                String line = in.nextLine().trim();
                if (line.startsWith(KEY_PREFIX)) {
                    String key = line.substring(KEY_PREFIX.length()).trim();
                    in.close();
                    if (key.isEmpty() || key.equals(PLACEHOLDER)) {
                        throw new AIServiceException("No API key set in config.txt.");
                    }
                    return key;
                }
            }
            in.close();
        } catch (FileNotFoundException e) {
            throw new AIServiceException("Cannot read config.txt.", e);
        }
        throw new AIServiceException("API_KEY line not found in config.txt.");
    }

    /** Sends the prompt to the AI service and returns the reply text. */
    public String ask(String prompt) throws AIServiceException {
        String key = readApiKey();
        // Version 2 (later): build JSON, call HttpURLConnection, parse the reply.
        throw new AIServiceException("AI call not implemented yet.");
    }
}