import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public class PassStore {
    private final Path path;
    public PassStore(Path path) { this.path = path; }

    public void add(PassRecord pass) throws IOException {
        Files.createDirectories(path.toAbsolutePath().getParent());
        try (BufferedWriter w = Files.newBufferedWriter(path, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            w.write(pass.toLine()); w.newLine();
        }
    }

    // TODO 1 completed: malformed records are skipped; valid matching record is returned.
    public PassRecord find(String id) throws IOException {
        if (!Files.exists(path)) return null;
        try (BufferedReader r = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            while ((line = r.readLine()) != null) {
                try {
                    PassRecord p = PassRecord.parse(line);
                    if (p.passId().equals(id)) return p;
                } catch (RuntimeException damaged) {
                    System.err.println("Skipping damaged line: " + line);
                }
            }
        }
        return null;
    }

    public List<PassRecord> listByRoute(int route) throws IOException {
        List<PassRecord> out = new ArrayList<>();
        if (!Files.exists(path)) return out;
        try (BufferedReader r = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            while ((line = r.readLine()) != null) {
                try { PassRecord p = PassRecord.parse(line); if (p.routeNumber() == route) out.add(p); }
                catch (RuntimeException damaged) { System.err.println("Skipping damaged line: " + line); }
            }
        }
        return out;
    }
}
