import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class LogService {

    private final String filePath;
    private final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public LogService(String filePath) {
        this.filePath = filePath;
        // ensure file exists
        try {
            File f = new File(filePath);
            if (!f.exists()) {
                try (FileWriter fw = new FileWriter(f)) {
                    fw.write("");
                }
            }
        } catch (Exception ignored) {}
    }

    public void log(String message) {
        String line = "[" + LocalDateTime.now().format(fmt) + "] " + message;
        try (FileWriter fw = new FileWriter(filePath, true)) {
            fw.write(line + System.lineSeparator());
        } catch (IOException e) {
            System.out.println("Log write error: " + e.getMessage());
        }
    }

    public String getAll() {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line).append("\n");
            }
        } catch (IOException e) {
            return "(No logs found)";
        }
        return sb.toString().trim();
    }
}
