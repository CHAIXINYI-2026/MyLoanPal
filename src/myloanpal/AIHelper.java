package myloanpal;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;

public class AIHelper {

    private static final String VERCEL_AI_ENDPOINT = "https://myloanpal-ai-proxy.vercel.app/api/ai";
    private static final String LOG_FILE = "data/ai_log.txt";
    private static final int TIMEOUT_MS = 25000;

    public String ask(String prompt) throws AIServiceException {
        if (prompt == null || prompt.trim().isEmpty()) {
            throw new AIServiceException("Prompt cannot be empty.");
        }

        HttpURLConnection conn = null;
        try {
            URL url = new URL(VERCEL_AI_ENDPOINT);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setConnectTimeout(TIMEOUT_MS);
            conn.setReadTimeout(TIMEOUT_MS);
            conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            conn.setDoOutput(true);

            String jsonBody = "{\"prompt\":\"" + escapeJson(prompt) + "\"}";
            try (OutputStream os = conn.getOutputStream()) {
                os.write(jsonBody.getBytes(StandardCharsets.UTF_8));
            }

            int status = conn.getResponseCode();
            InputStream stream = (status >= 200 && status < 300)
                    ? conn.getInputStream()
                    : conn.getErrorStream();

            String responseText = readStream(stream);
            if (status < 200 || status >= 300) {
                System.err.println("[AIHelper Error] HTTP " + status + " -> " + responseText);
                throw new AIServiceException("AI proxy returned HTTP " + status);
            }

            String reply = extractJsonField(responseText, "reply");
            if (reply == null || reply.trim().isEmpty()) {
                System.err.println("[AIHelper Error] Missing 'reply' field in -> " + responseText);
                throw new AIServiceException("Empty reply from AI proxy.");
            }
            return reply.trim();

        } catch (IOException e) {
            System.err.println("[AIHelper Error] IOException -> " + e.getMessage());
            throw new AIServiceException("Network unavailable: " + e.getMessage());
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    public static void logReply(String userId, String source, String reply) {
        try {
            File file = new File(LOG_FILE);
            if (file.getParentFile() != null) {
                file.getParentFile().mkdirs();
            }
            String time = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
            try (FileWriter fw = new FileWriter(file, true)) {
                fw.write("[" + time + "] [" + userId + "] [" + source + "] "
                        + reply.replace("\n", " ") + System.lineSeparator());
            }
        } catch (IOException ignored) {
        }
    }

    private String readStream(InputStream is) throws IOException {
        if (is == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line).append('\n');
            }
        }
        return sb.toString();
    }

    private String escapeJson(String text) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            switch (c) {
                case '\\': sb.append("\\\\"); break;
                case '"':  sb.append("\\\""); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c >= 32 && c <= 126) {
                        sb.append(c);
                    }
            }
        }
        return sb.toString();
    }

    private String extractJsonField(String json, String key) {
        String pattern = "\"" + key + "\"";
        int keyIdx = json.indexOf(pattern);
        if (keyIdx < 0) {
            return null;
        }
        int colonIdx = json.indexOf(':', keyIdx + pattern.length());
        if (colonIdx < 0) {
            return null;
        }
        int startQuote = json.indexOf('"', colonIdx + 1);
        if (startQuote < 0) {
            return null;
        }
        StringBuilder out = new StringBuilder();
        boolean escaping = false;
        for (int i = startQuote + 1; i < json.length(); i++) {
            char c = json.charAt(i);
            if (escaping) {
                if (c == 'n') out.append('\n');
                else if (c == 'r') out.append('\r');
                else if (c == 't') out.append('\t');
                else out.append(c);
                escaping = false;
            } else if (c == '\\') {
                escaping = true;
            } else if (c == '"') {
                return out.toString();
            } else {
                out.append(c);
            }
        }
        return out.toString();
    }
}