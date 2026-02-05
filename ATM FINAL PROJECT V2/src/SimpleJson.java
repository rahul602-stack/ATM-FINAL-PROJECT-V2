import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class SimpleJson {

    // ---------- FILE I/O ----------
    public static String readFile(String path) {
        try {
            return Files.readString(Path.of(path));
        } catch (IOException e) {
            return null;
        }
    }

    public static void writeFile(String path, String content) {
        try {
            Files.writeString(Path.of(path), content);
        } catch (IOException ignored) {}
    }

    // ---------- JSON HELPERS ----------
    public static int getInt(String json, String key, int defaultValue) {
        try {
            String value = extract(json, key);
            return value == null ? defaultValue : Integer.parseInt(value);
        } catch (Exception e) {
            return defaultValue;
        }
    }

    public static boolean getBoolean(String json, String key, boolean defaultValue) {
        try {
            String value = extract(json, key);
            return value == null ? defaultValue : Boolean.parseBoolean(value);
        } catch (Exception e) {
            return defaultValue;
        }
    }

    public static String getString(String json, String key, String defaultValue) {
        try {
            String value = extract(json, key);
            return value == null ? defaultValue : value;
        } catch (Exception e) {
            return defaultValue;
        }
    }

    // ---------- INTERNAL ----------
    private static String extract(String json, String key) {
        String search = "\"" + key + "\"";
        int idx = json.indexOf(search);
        if (idx == -1) return null;

        int colon = json.indexOf(":", idx);
        if (colon == -1) return null;

        int start = colon + 1;
        while (start < json.length() && (json.charAt(start) == ' ' || json.charAt(start) == '\"')) {
            start++;
        }

        int end = start;
        while (end < json.length()
                && json.charAt(end) != ','
                && json.charAt(end) != '\n'
                && json.charAt(end) != '\"'
                && json.charAt(end) != '}') {
            end++;
        }

        return json.substring(start, end).trim();
    }
}
