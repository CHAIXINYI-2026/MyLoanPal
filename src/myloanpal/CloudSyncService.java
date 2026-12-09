package myloanpal;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 100% Pure Java Cloud Sync Engine (Plain Arrays Only) connecting MyLoanPal to Supabase.
 */
public class CloudSyncService {

    private static final String SUPABASE_URL = "https://bttfxvtrfphtnhgtuaqq.supabase.co";
    private static final String SUPABASE_KEY = "sb_publishable_evpugQG1SJ1c2MMH2mAA5A_QdDo3nRa";
    private static final HttpClient HTTP = HttpClient.newHttpClient();

    private static final int MAX_RECORDS = 2000;
    private static final int MAX_FIELDS = 32;

    /** Pulls latest cloud data from Supabase into local data/*.txt before UI loads. */
    public static void pullAllFromCloud() {
        try {
            String[][] keys = new String[MAX_RECORDS][MAX_FIELDS];
            String[][] vals = new String[MAX_RECORDS][MAX_FIELDS];
            int[] fieldCounts = new int[MAX_RECORDS];

            // 1. users
            int userRows = fetchTable("users", keys, vals, fieldCounts);
            if (userRows > 0) {
                String[] lines = new String[userRows];
                for (int i = 0; i < userRows; i++) {
                    lines[i] = getField(keys[i], vals[i], fieldCounts[i], "user_id", "") + "|"
                            + getField(keys[i], vals[i], fieldCounts[i], "role", "STUDENT") + "|"
                            + getField(keys[i], vals[i], fieldCounts[i], "name", "") + "|"
                            + getField(keys[i], vals[i], fieldCounts[i], "password", "");
                }
                FileManager.writeLinesDirect("data/users.txt", lines, userRows);
            }

            // 2. transactions (Java format: E|Date|Category|Amount|Note|UserID)
            int txRows = fetchTable("transactions", keys, vals, fieldCounts);
            if (txRows > 0) {
                String[] lines = new String[txRows];
                for (int i = 0; i < txRows; i++) {
                    String rawType = getField(keys[i], vals[i], fieldCounts[i], "type", "EXPENSE").toUpperCase();
                    String shortType = rawType.startsWith("I") ? "I" : "E";
                    lines[i] = shortType + "|"
                            + getField(keys[i], vals[i], fieldCounts[i], "date", "") + "|"
                            + getField(keys[i], vals[i], fieldCounts[i], "category", "") + "|"
                            + getField(keys[i], vals[i], fieldCounts[i], "amount", "0") + "|"
                            + getField(keys[i], vals[i], fieldCounts[i], "note", "-") + "|"
                            + getField(keys[i], vals[i], fieldCounts[i], "user_id", "");
                }
                FileManager.writeLinesDirect("data/transactions.txt", lines, txRows);
            }

            // 3. pets
            int petRows = fetchTable("pets", keys, vals, fieldCounts);
            if (petRows > 0) {
                String[] lines = new String[petRows];
                for (int i = 0; i < petRows; i++) {
                    String health = getField(keys[i], vals[i], fieldCounts[i], "happiness", "90");
                    String hunger = getField(keys[i], vals[i], fieldCounts[i], "hunger", "80");
                    String coins = getField(keys[i], vals[i], fieldCounts[i], "coins", "200");
                    lines[i] = getField(keys[i], vals[i], fieldCounts[i], "user_id", "") + "|CAT|"
                            + getField(keys[i], vals[i], fieldCounts[i], "pet_name", "Mochi") + "|"
                            + health + "|1|"
                            + hunger + "|"
                            + coins + "|||0";
                }
                FileManager.writeLinesDirect("data/pets.txt", lines, petRows);
            }

            // 4. categories
            int catRows = fetchTable("categories", keys, vals, fieldCounts);
            if (catRows > 0) {
                String[] lines = new String[catRows];
                for (int i = 0; i < catRows; i++) {
                    lines[i] = getField(keys[i], vals[i], fieldCounts[i], "type", "EXPENSE") + "|"
                            + getField(keys[i], vals[i], fieldCounts[i], "name", "");
                }
                FileManager.writeLinesDirect("data/categories.txt", lines, catRows);
            }

            // 5. loans
            int loanRows = fetchTable("loans", keys, vals, fieldCounts);
            if (loanRows > 0) {
                String[] lines = new String[loanRows];
                for (int i = 0; i < loanRows; i++) {
                    lines[i] = getField(keys[i], vals[i], fieldCounts[i], "loan_id", "") + "|"
                            + getField(keys[i], vals[i], fieldCounts[i], "user_id", "") + "|"
                            + getField(keys[i], vals[i], fieldCounts[i], "loan_type", "") + "|"
                            + getField(keys[i], vals[i], fieldCounts[i], "principal", "0") + "|"
                            + getField(keys[i], vals[i], fieldCounts[i], "rate", "0") + "|"
                            + getField(keys[i], vals[i], fieldCounts[i], "months", "12") + "|"
                            + getField(keys[i], vals[i], fieldCounts[i], "balance", "0");
                }
                FileManager.writeLinesDirect("data/loans.txt", lines, loanRows);
            }

            // 6. savings_pools
            int poolRows = fetchTable("savings_pools", keys, vals, fieldCounts);
            if (poolRows > 0) {
                String[] lines = new String[poolRows];
                for (int i = 0; i < poolRows; i++) {
                    lines[i] = getField(keys[i], vals[i], fieldCounts[i], "pool_id", "") + "|"
                            + getField(keys[i], vals[i], fieldCounts[i], "user_id", "") + "|"
                            + getField(keys[i], vals[i], fieldCounts[i], "goal_name", "") + "|"
                            + getField(keys[i], vals[i], fieldCounts[i], "target_amount", "0") + "|"
                            + getField(keys[i], vals[i], fieldCounts[i], "current_amount", "0");
                }
                FileManager.writeLinesDirect("data/savings_pools.txt", lines, poolRows);
            }

            System.out.println("[CloudSync] Successfully synced latest data from Supabase.");
        } catch (Exception e) {
            System.out.println("[CloudSync] Offline mode (using local cache): " + e.getMessage());
        }
    }

    /** Pushes a modified local file asynchronously to Supabase. */
    public static void pushFileAsync(String path, String[] lines, int count) {
        new Thread(() -> {
            try {
                String cleanPath = path.replace("\\", "/").toLowerCase();

                if (cleanPath.endsWith("users.txt")) {
                    StringBuilder json = new StringBuilder("[");
                    boolean first = true;
                    for (int i = 0; i < count; i++) {
                        if (lines[i] == null || lines[i].trim().isEmpty()) continue;
                        String[] p = lines[i].split("\\|", -1);
                        if (p.length < 4) continue;
                        if (!first) json.append(",");
                        first = false;
                        json.append(String.format("{\"user_id\":\"%s\",\"role\":\"%s\",\"name\":\"%s\",\"password\":\"%s\"}",
                                esc(p[0].trim()), esc(p[1].trim()), esc(p[2].trim()), esc(p[3].trim())));
                    }
                    json.append("]");
                    if (!first) postJson("/rest/v1/users?on_conflict=user_id", json.toString(), "resolution=merge-duplicates");

                } else if (cleanPath.endsWith("transactions.txt")) {
                    String[] uniqueUserIds = new String[MAX_RECORDS];
                    int uniqueUserCount = 0;
                    StringBuilder json = new StringBuilder("[");
                    boolean first = true;

                    for (int i = 0; i < count; i++) {
                        if (lines[i] == null || lines[i].trim().isEmpty()) continue;
                        String[] p = lines[i].split("\\|", -1);
                        if (p.length < 6) continue;
                        String uid = p[5].trim();
                        uniqueUserCount = addUniqueString(uniqueUserIds, uniqueUserCount, uid);

                        String fullType = p[0].trim().equalsIgnoreCase("I") ? "INCOME" : "EXPENSE";
                        if (!first) json.append(",");
                        first = false;
                        json.append(String.format("{\"user_id\":\"%s\",\"type\":\"%s\",\"category\":\"%s\",\"amount\":%s,\"date\":\"%s\",\"note\":\"%s\"}",
                                esc(uid), fullType, esc(p[2].trim()), p[3].trim(), esc(p[1].trim()), esc(p[4].trim())));
                    }
                    json.append("]");
                    for (int i = 0; i < uniqueUserCount; i++) {
                        deleteAll("/rest/v1/transactions?user_id=eq." + uniqueUserIds[i]);
                    }
                    if (!first) postJson("/rest/v1/transactions", json.toString(), null);

                } else if (cleanPath.endsWith("pets.txt")) {
                    StringBuilder json = new StringBuilder("[");
                    boolean first = true;
                    for (int i = 0; i < count; i++) {
                        if (lines[i] == null || lines[i].trim().isEmpty()) continue;
                        String[] p = lines[i].split("\\|", -1);
                        if (p.length < 7) continue;
                        if (!first) json.append(",");
                        first = false;
                        json.append(String.format("{\"user_id\":\"%s\",\"pet_name\":\"%s\",\"happiness\":%s,\"hunger\":%s,\"coins\":%s}",
                                esc(p[0].trim()), esc(p[2].trim()), p[3].trim(), p[5].trim(), p[6].trim()));
                    }
                    json.append("]");
                    if (!first) postJson("/rest/v1/pets?on_conflict=user_id", json.toString(), "resolution=merge-duplicates");

                } else if (cleanPath.endsWith("categories.txt")) {
                    deleteAll("/rest/v1/categories?id=neq.0");
                    StringBuilder json = new StringBuilder("[");
                    boolean first = true;
                    for (int i = 0; i < count; i++) {
                        if (lines[i] == null || lines[i].trim().isEmpty()) continue;
                        String[] p = lines[i].split("\\|", -1);
                        if (p.length < 2) continue;
                        if (!first) json.append(",");
                        first = false;
                        json.append(String.format("{\"type\":\"%s\",\"name\":\"%s\"}",
                                esc(p[0].trim()), esc(p[1].trim())));
                    }
                    json.append("]");
                    if (!first) postJson("/rest/v1/categories", json.toString(), null);

                } else if (cleanPath.endsWith("loans.txt")) {
                    String[] uniqueUserIds = new String[MAX_RECORDS];
                    int uniqueUserCount = 0;
                    StringBuilder json = new StringBuilder("[");
                    boolean first = true;

                    for (int i = 0; i < count; i++) {
                        if (lines[i] == null || lines[i].trim().isEmpty()) continue;
                        String[] p = lines[i].split("\\|", -1);
                        if (p.length < 7) continue;
                        String uid = p[1].trim();
                        uniqueUserCount = addUniqueString(uniqueUserIds, uniqueUserCount, uid);

                        if (!first) json.append(",");
                        first = false;
                        json.append(String.format(
                                "{\"loan_id\":\"%s\",\"user_id\":\"%s\",\"loan_type\":\"%s\",\"principal\":%s,\"rate\":%s,\"months\":%s,\"balance\":%s}",
                                esc(p[0].trim()), esc(uid), esc(p[2].trim()),
                                p[3].trim(), p[4].trim(), p[5].trim(), p[6].trim()));
                    }
                    json.append("]");
                    for (int i = 0; i < uniqueUserCount; i++) {
                        deleteAll("/rest/v1/loans?user_id=eq." + uniqueUserIds[i]);
                    }
                    if (!first) postJson("/rest/v1/loans", json.toString(), null);

                } else if (cleanPath.endsWith("savings_pools.txt")) {
                    String[] uniqueUserIds = new String[MAX_RECORDS];
                    int uniqueUserCount = 0;
                    StringBuilder json = new StringBuilder("[");
                    boolean first = true;

                    for (int i = 0; i < count; i++) {
                        if (lines[i] == null || lines[i].trim().isEmpty()) continue;
                        String[] p = lines[i].split("\\|", -1);
                        if (p.length < 5) continue;
                        String uid = p[1].trim();
                        uniqueUserCount = addUniqueString(uniqueUserIds, uniqueUserCount, uid);

                        if (!first) json.append(",");
                        first = false;
                        json.append(String.format(
                                "{\"pool_id\":\"%s\",\"user_id\":\"%s\",\"goal_name\":\"%s\",\"target_amount\":%s,\"current_amount\":%s}",
                                esc(p[0].trim()), esc(uid), esc(p[2].trim()),
                                p[3].trim(), p[4].trim()));
                    }
                    json.append("]");
                    for (int i = 0; i < uniqueUserCount; i++) {
                        deleteAll("/rest/v1/savings_pools?user_id=eq." + uniqueUserIds[i]);
                    }
                    if (!first) postJson("/rest/v1/savings_pools", json.toString(), null);
                }
            } catch (Exception e) {
                System.err.println("[CloudSync Push Warning] " + e.getMessage());
            }
        }).start();
    }

    private static int addUniqueString(String[] arr, int count, String value) {
        if (value == null || value.isEmpty() || count >= arr.length) return count;
        for (int i = 0; i < count; i++) {
            if (arr[i].equals(value)) return count;
        }
        arr[count] = value;
        return count + 1;
    }

    private static int fetchTable(String table, String[][] keys, String[][] vals, int[] fieldCounts) throws Exception {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(SUPABASE_URL + "/rest/v1/" + table + "?select=*"))
                .header("apikey", SUPABASE_KEY)
                .header("Authorization", "Bearer " + SUPABASE_KEY)
                .GET()
                .build();
        HttpResponse<String> res = HTTP.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        return parseJsonArray(res.body(), keys, vals, fieldCounts);
    }

    private static void postJson(String endpoint, String jsonBody, String prefer) throws Exception {
        HttpRequest.Builder b = HttpRequest.newBuilder()
                .uri(URI.create(SUPABASE_URL + endpoint))
                .header("apikey", SUPABASE_KEY)
                .header("Authorization", "Bearer " + SUPABASE_KEY)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody, StandardCharsets.UTF_8));
        if (prefer != null) b.header("Prefer", prefer);
        HTTP.send(b.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }

    private static void deleteAll(String endpoint) throws Exception {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(SUPABASE_URL + endpoint))
                .header("apikey", SUPABASE_KEY)
                .header("Authorization", "Bearer " + SUPABASE_KEY)
                .DELETE()
                .build();
        HTTP.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }

    private static int parseJsonArray(String json, String[][] keys, String[][] vals, int[] fieldCounts) {
        if (json == null || !json.trim().startsWith("[")) return 0;
        int rowCount = 0;
        Matcher objMatcher = Pattern.compile("\\{([^{}]*)\\}").matcher(json);
        while (objMatcher.find() && rowCount < MAX_RECORDS) {
            int fCount = 0;
            Matcher kvMatcher = Pattern.compile("\"([^\"]+)\"\\s*:\\s*(\"([^\"]*)\"|[^,}]+)").matcher(objMatcher.group(1));
            while (kvMatcher.find() && fCount < MAX_FIELDS) {
                String k = kvMatcher.group(1);
                String v = kvMatcher.group(3) != null ? kvMatcher.group(3) : kvMatcher.group(2).trim();
                if ("null".equals(v)) v = "";
                keys[rowCount][fCount] = k;
                vals[rowCount][fCount] = v;
                fCount++;
            }
            fieldCounts[rowCount] = fCount;
            rowCount++;
        }
        return rowCount;
    }

    private static String getField(String[] rowKeys, String[] rowVals, int fieldCount, String targetKey, String def) {
        for (int i = 0; i < fieldCount; i++) {
            if (targetKey.equals(rowKeys[i])) {
                return rowVals[i] == null ? def : rowVals[i];
            }
        }
        return def;
    }

    private static String esc(String s) {
        return s == null ? "" : s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}