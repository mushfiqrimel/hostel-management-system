package hostelmanage;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;

public class HostelManager {

    private final ArrayList<Student> students = new ArrayList<>();

    // Returns a read-only snapshot to preserve encapsulation
    public List<Student> getStudents() {
        return Collections.unmodifiableList(new ArrayList<>(students));
    }

    public boolean exists(String id) {
        return findById(id) != null;
    }

    public Student findById(String id) {
        if (id == null || id.isBlank()) {
            return null;
        }
        String target = id.trim();
        for (Student s : students) {
            if (s.getId().equalsIgnoreCase(target)) {
                return s;
            }
        }
        return null;
    }

    public void addStudent(Student s) {
        if (s == null) {
            throw new IllegalArgumentException("Student cannot be null.");
        }
        if (exists(s.getId())) {
            throw new IllegalArgumentException("Student ID already exists: " + s.getId());
        }
        students.add(s);
    }

    public boolean removeStudent(String id) {
        Student s = findById(id);
        if (s != null) {
            students.remove(s);
            return true;
        }
        return false;
    }

    // Replaces existing data only after validating the full loaded list
    public void replaceAll(List<Student> loadedStudents) {
        if (loadedStudents == null) {
            throw new IllegalArgumentException("Student list cannot be null.");
        }

        ArrayList<Student> validated = new ArrayList<>();
        HashSet<String> seenIds = new HashSet<>();

        for (Student s : loadedStudents) {
            if (s == null) {
                throw new IllegalArgumentException("Student entry cannot be null.");
            }
            String key = s.getId().toLowerCase(Locale.ROOT);
            if (!seenIds.add(key)) {
                throw new IllegalArgumentException("Duplicate student ID found: " + s.getId());
            }
            validated.add(s);
        }

        students.clear();
        students.addAll(validated);
    }
}