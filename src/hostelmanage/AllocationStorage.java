package hostelmanage;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;

public interface AllocationStorage {
    void save(List<Student> students) throws IOException;
    List<Student> load() throws IOException;
}

class FileAllocationStorage implements AllocationStorage {

    private final Path filePath;

    public FileAllocationStorage() {
        this("hostel_data.txt");
    }

    public FileAllocationStorage(String fileName) {
        this.filePath = Paths.get(fileName);
    }

    @Override
    public void save(List<Student> students) throws IOException {
        try (BufferedWriter bw = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8)) {
            for (Student s : students) {
                String line = String.join(",",
                        escapeCsv(s.getId()),
                        escapeCsv(s.getName()),
                        escapeCsv(s.getDepartment()),
                        escapeCsv(s.getRoom().getRoomNumber()),
                        escapeCsv(s.getAddedDate().toString()),
                        String.valueOf(s.getPaymentDue())
                );
                bw.write(line);
                bw.newLine();
            }
        }
    }

    @Override
    public List<Student> load() throws IOException {
        ArrayList<Student> list = new ArrayList<>();
        if (!Files.exists(filePath)) {
            return list;
        }

        HashSet<String> seenIds = new HashSet<>();

        try (BufferedReader br = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;

            while ((line = br.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) {
                    continue;
                }

                String[] d = parseCsvLine(line, lineNumber);
                if (d.length != 6) {
                    throw new IOException("Invalid data format on line " + lineNumber
                            + " (expected 6 fields, found " + d.length + ").");
                }

                try {
                    Room room = new Room(d[3]);
                    LocalDate addedDate = LocalDate.parse(d[4].trim());
                    int paymentDue = Integer.parseInt(d[5].trim());

                    Student s = new Student(d[0], d[1], d[2], room, addedDate, paymentDue);
                    String key = s.getId().toLowerCase(Locale.ROOT);
                    if (!seenIds.add(key)) {
                        throw new IOException("Duplicate student ID on line " + lineNumber + ": " + s.getId());
                    }
                    list.add(s);
                } catch (DateTimeParseException | NumberFormatException | IllegalArgumentException ex) {
                    throw new IOException("Invalid data on line " + lineNumber + ": " + ex.getMessage(), ex);
                }
            }
        }

        return list;
    }

    private String escapeCsv(String value) {
        String clean = value.replace("\r", " ").replace("\n", " ");
        if (clean.contains(",") || clean.contains("\"")) {
            return "\"" + clean.replace("\"", "\"\"") + "\"";
        }
        return clean;
    }

    private String[] parseCsvLine(String line, int lineNumber) throws IOException {
        ArrayList<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (inQuotes) {
                if (ch == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        current.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    current.append(ch);
                }
            } else {
                if (ch == '"') {
                    inQuotes = true;
                } else if (ch == ',') {
                    fields.add(current.toString());
                    current.setLength(0);
                } else {
                    current.append(ch);
                }
            }
        }

        if (inQuotes) {
            throw new IOException("Unclosed quote on line " + lineNumber + ".");
        }

        fields.add(current.toString());
        return fields.toArray(new String[0]);
    }
}