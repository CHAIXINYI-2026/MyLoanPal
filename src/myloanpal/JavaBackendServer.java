package myloanpal;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

public class JavaBackendServer {

    private static HttpServer server;

    public static void start(int port) {
        if (server != null) return;
        try {
            server = HttpServer.create(new InetSocketAddress(port), 0);

            server.createContext("/api/status", ex -> {
                sendJson(ex, 200, "{\"status\":\"online\",\"backend\":\"100% Pure Java\",\"database\":\"Supabase Cloud\"}");
            });

            server.createContext("/api/ai", ex -> {
                if ("OPTIONS".equalsIgnoreCase(ex.getRequestMethod())) {
                    sendJson(ex, 200, "{}");
                    return;
                }
                String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                String prompt = extractJsonField(body, "prompt");
                if (prompt.isEmpty()) prompt = "Give a short 2-sentence student budgeting tip.";
                try {
                    AIHelper ai = new AIHelper();
                    String reply = ai.ask(prompt);
                    AIHelper.logReply("WEB_USER", "WEB_ADVICE", reply);
                    sendJson(ex, 200, "{\"reply\":\"" + escapeJson(reply) + "\"}");
                } catch (Exception e) {
                    sendJson(ex, 200, "{\"reply\":\"Mochi (Java Offline): Track daily meals first—saving RM 5 a day builds RM 150/month for your loan!\"}");
                }
            });

            server.createContext("/api/transactions", ex -> {
                if ("OPTIONS".equalsIgnoreCase(ex.getRequestMethod())) {
                    sendJson(ex, 200, "{}");
                    return;
                }
                TransactionManager tm = new TransactionManager();
                tm.loadAll();
                if ("GET".equalsIgnoreCase(ex.getRequestMethod())) {
                    Transaction[] all = tm.getAllTransactions();
                    StringBuilder sb = new StringBuilder("[");
                    for (int i = 0; i < all.length; i++) {
                        if (i > 0) sb.append(",");
                        Transaction t = all[i];
                        String type = (t instanceof Income) ? "INCOME" : "EXPENSE";
                        sb.append(String.format("{\"user_id\":\"%s\",\"type\":\"%s\",\"category\":\"%s\",\"amount\":%.2f,\"date\":\"%s\",\"note\":\"%s\"}",
                                escapeJson(t.getUserId()), type, escapeJson(t.getCategory()), t.getAmount(), escapeJson(t.getDate()), escapeJson(t.getNote())));
                    }
                    sb.append("]");
                    sendJson(ex, 200, sb.toString());
                } else if ("POST".equalsIgnoreCase(ex.getRequestMethod())) {
                    String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                    try {
                        tm.tryAddTransactionFromStrings(
                                extractJsonField(body, "type"),
                                extractJsonField(body, "date"),
                                extractJsonField(body, "category"),
                                extractJsonField(body, "amount"),
                                extractJsonField(body, "note"),
                                extractJsonField(body, "user_id")
                        );
                        tm.saveAll();
                        sendJson(ex, 200, "{\"success\":true}");
                    } catch (Exception e) {
                        sendJson(ex, 400, "{\"error\":\"" + escapeJson(e.getMessage()) + "\"}");
                    }
                }
            });

            server.createContext("/api/users", ex -> {
                if ("OPTIONS".equalsIgnoreCase(ex.getRequestMethod())) {
                    sendJson(ex, 200, "{}");
                    return;
                }
                CloudSyncService.pullAllFromCloud();
                UserManager um = new UserManager();
                if ("GET".equalsIgnoreCase(ex.getRequestMethod())) {
                    User[] all = um.getUsers();
                    StringBuilder sb = new StringBuilder("[");
                    for (int i = 0; i < um.getUserCount(); i++) {
                        if (i > 0) sb.append(",");
                        sb.append(String.format("{\"user_id\":\"%s\",\"role\":\"%s\",\"name\":\"%s\"}",
                                escapeJson(all[i].getUserId()), escapeJson(all[i].getRole()), escapeJson(all[i].getName())));
                    }
                    sb.append("]");
                    sendJson(ex, 200, sb.toString());
                } else if ("POST".equalsIgnoreCase(ex.getRequestMethod())) {
                    String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                    try {
                        User created = um.register(
                                extractJsonField(body, "name"),
                                extractJsonField(body, "password"),
                                extractJsonField(body, "password")
                        );
                        sendJson(ex, 200, String.format("{\"user_id\":\"%s\",\"name\":\"%s\"}",
                                escapeJson(created.getUserId()), escapeJson(created.getName())));
                    } catch (Exception e) {
                        sendJson(ex, 400, "{\"error\":\"" + escapeJson(e.getMessage()) + "\"}");
                    }
                }
            });

            server.setExecutor(null);
            server.start();
            System.out.println("[JavaBackendServer] 100% Java API running at http://localhost:" + port);
        } catch (IOException e) {
            System.out.println("[JavaBackendServer] Port " + port + " busy or unavailable: " + e.getMessage());
        }
    }

    private static void sendJson(HttpExchange ex, int code, String json) throws IOException {
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        ex.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        ex.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        ex.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        ex.sendResponseHeaders(code, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static String extractJsonField(String json, String key) {
        String target = "\"" + key + "\"";
        int idx = json.indexOf(target);
        if (idx < 0) return "";
        int colon = json.indexOf(":", idx + target.length());
        int startQuote = json.indexOf("\"", colon + 1);
        if (startQuote < 0) {
            int end = json.indexOf(",", colon + 1);
            if (end < 0) end = json.indexOf("}", colon + 1);
            return end > colon ? json.substring(colon + 1, end).trim() : "";
        }
        int endQuote = json.indexOf("\"", startQuote + 1);
        return endQuote > startQuote ? json.substring(startQuote + 1, endQuote) : "";
    }

    private static String escapeJson(String s) {
        return s == null ? "" : s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n");
    }
}