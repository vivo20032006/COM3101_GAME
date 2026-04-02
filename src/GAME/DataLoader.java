import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * UTILITY – loads board slot data from an external plain-text CSV file.
 *
 * Expected line format:  slotNumber,slotName,landPrice
 * Lines starting with '#' are treated as comments and ignored.
 *
 * The loader first tries a relative file path (NetBeans project root),
 * then falls back to the Java classpath (src/ folder).
 */
public class DataLoader {

    public static List<Slot> loadSlots(String filename) throws IOException {
        List<Slot> slots = new ArrayList<>();

        BufferedReader reader = openReader(filename);
        try {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                line = line.trim();

                // Skip blank lines and comment lines
                if (line.isEmpty() || line.startsWith("#")) continue;

                // Split into exactly 3 parts: number, name, price
                String[] parts = line.split(",", 3);
                if (parts.length < 3) {
                    System.err.println("Warning: Skipping malformed line "
                            + lineNumber + ": " + line);
                    continue;
                }

                try {
                    int    slotNumber = Integer.parseInt(parts[0].trim());
                    String slotName   = parts[1].trim();
                    int    landPrice  = Integer.parseInt(parts[2].trim());
                    slots.add(new Slot(slotNumber, slotName, landPrice));
                } catch (NumberFormatException e) {
                    System.err.println("Warning: Invalid number on line "
                            + lineNumber + ": " + line);
                }
            }
        } finally {
            reader.close();
        }

        if (slots.isEmpty()) {
            throw new IOException(
                "No valid slot data found in '" + filename + "'.");
        }
        return slots;
    }

    /**
     * Tries to open the file as a relative path first (NetBeans project root),
     * then as a classpath resource (src/ folder).
     */
    private static BufferedReader openReader(String filename) throws IOException {
        // 1. Relative path (project root in NetBeans)
        File file = new File(filename);
        if (file.exists()) {
            return new BufferedReader(new FileReader(file));
        }

        // 2. Classpath resource (placed inside src/)
        InputStream is = DataLoader.class
                .getClassLoader()
                .getResourceAsStream(filename);
        if (is != null) {
            return new BufferedReader(new InputStreamReader(is));
        }

        throw new FileNotFoundException(
            "Cannot find '" + filename + "'.\n"
          + "Place it in the NetBeans project root folder "
          + "(next to the src/ directory).");
    }
}