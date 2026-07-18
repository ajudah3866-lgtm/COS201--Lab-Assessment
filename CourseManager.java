import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Manages the internal list of courses and all operations on it:
 * adding, displaying, searching, totalling units, and saving/loading
 * the list from a text file.
 */
public class CourseManager {

    private final List<Course> courses = new ArrayList<>();
    private static final String DEFAULT_FILE = "courses.txt";

    /**
     * Adds a new course after checking that the code isn't already used.
     * Returns false if a course with the same code already exists.
     */
    public boolean addCourse(String code, String title, int units) {
        if (findByCode(code) != null) {
            return false;
        }
        courses.add(new Course(code, title, units));
        return true;
    }

    /**
     * Iterative search used internally by addCourse (fast, simple loop).
     */
    private Course findByCode(String code) {
        String target = code.trim().toUpperCase();
        for (Course c : courses) {
            if (c.getCode().equals(target)) {
                return c;
            }
        }
        return null;
    }

    /**
     * Public search feature used by the menu. Implemented recursively
     * to satisfy the "recursive search" requirement, walking the list
     * one index at a time until it finds a match or runs out of courses.
     */
    public Course searchByCode(String code) {
        return searchRecursive(code.trim().toUpperCase(), 0);
    }

    private Course searchRecursive(String target, int index) {
        if (index >= courses.size()) {
            return null; // base case: reached the end without a match
        }
        Course current = courses.get(index);
        if (current.getCode().equals(target)) {
            return current; // base case: found it
        }
        return searchRecursive(target, index + 1); // recursive step
    }

    public List<Course> getAllCourses() {
        return courses;
    }

    public boolean isEmpty() {
        return courses.isEmpty();
    }

    /**
     * Adds up the units of every stored course using a simple loop.
     */
    public int computeTotalUnits() {
        int total = 0;
        for (Course c : courses) {
            total += c.getUnits();
        }
        return total;
    }

    /**
     * Saves all courses to the given file, one course per line.
     */
    public void saveToFile(String fileName) throws IOException {
        String name = (fileName == null || fileName.isBlank()) ? DEFAULT_FILE : fileName.trim();
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(name))) {
            for (Course c : courses) {
                writer.write(c.toFileLine());
                writer.newLine();
            }
        }
    }

    /**
     * Loads courses from the given file, replacing whatever is currently
     * stored. Skips and reports any malformed lines instead of crashing.
     */
    public int loadFromFile(String fileName) throws IOException {
        String name = (fileName == null || fileName.isBlank()) ? DEFAULT_FILE : fileName.trim();
        File file = new File(name);
        if (!file.exists()) {
            throw new FileNotFoundException("File not found: " + name);
        }

        List<Course> loaded = new ArrayList<>();
        int skipped = 0;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                try {
                    loaded.add(Course.fromFileLine(line));
                } catch (IllegalArgumentException e) {
                    // Malformed line (e.g. bad units value) - skip it, keep going.
                    skipped++;
                }
            }
        }

        courses.clear();
        courses.addAll(loaded);
        return skipped;
    }
}
