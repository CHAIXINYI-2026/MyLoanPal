package myloanpal;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Scanner;

/**
 * Sends every AI request through ask(String prompt) using HttpURLConnection.
 * JSON is built and parsed by hand with String methods. Any failure is reported
 * as AIServiceException so the caller can show a fallback message.
 */
public class AIHelper {
    private static final String CONFIG_FILE = "config.txt";
    private static final String KEY_PREFIX = "API_KEY=";
    private static final String PLACEHOLDER = "put-your-key-here";
    private static final String API_URL = "https://api.ilmu.ai/v1/chat/completions";
    private static final String MODEL = "ilmu-mini-v3.3";
    private static final String LOG_FILE = "data/ai_log.txt";

    /** Sends the prompt to the AI service and returns the reply text. */
    public String ask(String prompt) throws AIServiceException {
        String key = readApiKey();
        String body = "{\"model\":\"" + MODEL + "\",\"messages\":[{\"role\":\"user\",\"content\":\""
                + escapeJson(prompt) + "\"}]}";
        String response = sendRequest(key, body);
        return extractContent(response);
    }

    /** Appends one AI reply to ai_log.txt. Call this for every reply shown to a user. */
    public static void logReply(String userId, String promptType, String reply) {
        try {
            File file = new File(LOG_FILE);
            File dir = file.getParentFile();
            if (dir != null && !dir.exists()) {
                dir.mkdirs();
            }
            String time = new SimpleDateFormat("yyyy-MM-dd HH:mm").format(new Date());
            String clean = reply.replace("|", " ").replace("\r", " ").replace("\n", " ");
            FileWriter writer = new FileWriter(file, true);
            writer.write(time + "|" + userId + "|" + promptType + "|" + clean + "\n");
            writer.close();
        } catch (IOException e) {
            System.out.println("Warning: could not write ai_log.txt.");
        }
    }

    // ---------- reading the key ----------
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

    // ---------- HTTP ----------
    /** Sends the JSON body with POST and returns the raw JSON reply. */
    private String sendRequest(String key, String body) throws AIServiceException {
        HttpURLConnection conn = null;
        try {
            URL url = URI.create(API_URL).toURL();
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(30000);
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("Authorization", "Bearer " + key);
            conn.setDoOutput(true);

            OutputStream out = conn.getOutputStream();
            out.write(body.getBytes(StandardCharsets.UTF_8));
            out.close();

            int code = conn.getResponseCode();
            if (code >= 200 && code < 300) {
                return readAll(conn.getInputStream());
            }
            String detail = "";
            if (conn.getErrorStream() != null) {
                detail = readAll(conn.getErrorStream());
            }
            if (code == 401 || code == 403) {
                throw new AIServiceException("The API key was rejected (HTTP " + code + ").");
            }
            throw new AIServiceException("AI service error (HTTP " + code + "). " + detail);
        } catch (IOException e) {
            throw new AIServiceException("Cannot reach the AI service. Check your internet connection.", e);
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    private String readAll(InputStream stream) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            sb.append(line).append("\n");
        }
        reader.close();
        return sb.toString();
    }

    // ---------- JSON by hand ----------
    /** Escapes a text so it can sit inside a JSON string. */
    private String escapeJson(String text) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '"') {
                sb.append("\\\"");
            } else if (c == '\\') {
                sb.append("\\\\");
            } else if (c == '\n') {
                sb.append("\\n");
            } else if (c == '\r') {
                sb.append("\\r");
            } else if (c == '\t') {
                sb.append("\\t");
            } else if (c < 0x20) {
                sb.append(String.format("\\u%04x", (int) c));
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    /** Finds the "content" text inside the first "message" of the reply and unescapes it. */
    private String extractContent(String json) throws AIServiceException {
        int messagePos = json.indexOf("\"message\"");
        int keyPos = json.indexOf("\"content\"", messagePos < 0 ? 0 : messagePos);
        if (keyPos < 0) {
            throw new AIServiceException("The AI reply had no content field.");
        }
        int colon = json.indexOf(':', keyPos + 9);
        int i = colon + 1;
        while (colon >= 0 && i < json.length() && Character.isWhitespace(json.charAt(i))) {
            i++;
        }
        if (colon < 0 || i >= json.length() || json.charAt(i) != '"') {
            throw new AIServiceException("The AI reply had no text.");
        }
        i++;   // skip the opening quote

        StringBuilder sb = new StringBuilder();
        while (i < json.length()) {
            char c = json.charAt(i);
            if (c == '"') {
                return sb.toString().trim();
            }
            if (c == '\\' && i + 1 < json.length()) {
                char n = json.charAt(i + 1);
                if (n == 'n') {
                    sb.append('\n');
                    i += 2;
                } else if (n == 't') {
                    sb.append('\t');
                    i += 2;
                } else if (n == 'r') {
                    i += 2;
                } else if (n == 'u' && i + 6 <= json.length()) {
                    try {
                        sb.append((char) Integer.parseInt(json.substring(i + 2, i + 6), 16));
                    } catch (NumberFormatException e) {
                        throw new AIServiceException("The AI reply contained a bad character code.");
                    }
                    i += 6;
                } else {
                    sb.append(n);   // handles \" \\ and \/
                    i += 2;
                }
            } else {
                sb.append(c);
                i++;
            }
        }
        throw new AIServiceException("The AI reply was cut off.");
    }
}