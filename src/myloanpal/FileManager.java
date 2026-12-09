package myloanpal;

/**
 * Generic helpers for reading and writing the .txt data files.
 */

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class FileManager {

    public static String[] readLines(String path) {
        File file = new File(path);
        if (!file.exists()) {
            return new String[0];
        }

        int validCount = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String trimmed = line.trim();
                if (!trimmed.isEmpty() && !trimmed.startsWith("#")) {
                    validCount++;
                }
            }
        } catch (IOException e) {
            System.out.println("Warning: Failed to read file " + path + " - " + e.getMessage());
            return new String[0];
        }

        String[] result = new String[validCount];

        int index = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String trimmed = line.trim();
                if (!trimmed.isEmpty() && !trimmed.startsWith("#")) {
                    result[index] = line;
                    index++;
                }
            }
        } catch (IOException e) {
            System.out.println("Warning: Failed to read file " + path + " - " + e.getMessage());
            return new String[0];
        }

        return result;
    }

   public static void writeLines(String path, String[] lines, int count) {
    writeLinesDirect(path, lines, count);
    CloudSyncService.pushFileAsync(path, lines, count);
}

public static void writeLinesDirect(String path, String[] lines, int count) {
    ensureDirectoryExists(path);
    try (BufferedWriter bw = new BufferedWriter(new FileWriter(path, false))) {
        for (int i = 0; i < count; i++) {
            if (lines[i] != null) {
                bw.write(lines[i]);
                bw.newLine();
            }
        }
    } catch (IOException e) {
        System.out.println("Error: Failed to write file " + path + " - " + e.getMessage());
    }
}

    public static void appendLine(String path, String line) {
        ensureDirectoryExists(path);
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(path, true))) {
            if (line != null) {
                bw.write(line);
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error: Failed to append to file " + path + " - " + e.getMessage());
        }
    }

    private static void ensureDirectoryExists(String path) {
        new File("data").mkdirs();
        File file = new File(path);
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
    }
}
