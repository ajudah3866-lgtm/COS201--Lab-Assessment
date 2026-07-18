import java.io.IOException;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

/**
 * Student Course Management System - console entry point.
 * Presents a text menu and delegates the real work to CourseManager.
 */
public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static final CourseManager manager = new CourseManager();

    public static void main(String[] args) {
        System.out.println("=================================================");
        System.out.println("   STUDENT COURSE MANAGEMENT SYSTEM (Mini)");
        System.out.println("=================================================");
        showMenu(); // kicks off the recursive menu loop
    }

    /**
     * Displays the menu and handles one choice, then calls itself again
     * to show the menu once more - this recursion replaces a while(true)
     * loop for repeatedly displaying the menu, as required by the spec.
     */
    private static void showMenu() {
        System.out.println();
        System.out.println("------------------- MENU -----------------------");
        System.out.println("1. Add Course");
        System.out.println("2. View All Courses");
        System.out.println("3. Search Course by Code");
        System.out.println("4. Compute Total Units");
        System.out.println("5. Save to File");
        System.out.println("6. Load from File");
        System.out.println("7. Exit Program");
        System.out.println("-------------------------------------------------");
        System.out.print("Enter your choice (1-7): ");

        int choice = readInt();

        switch (choice) {
            case 1 -> addCourse();
            case 2 -> viewAllCourses();
            case 3 -> searchCourse();
            case 4 -> computeTotalUnits();
            case 5 -> saveToFile();
            case 6 -> loadFromFile();
            case 7 -> {
                System.out.println("Goodbye! Thanks for using the Course Manager.");
                return; // base case: stop the recursion, program ends
            }
            default -> System.out.println("Invalid choice. Please enter a number between 1 and 7.");
        }

        showMenu(); // recursive call: show the menu again for the next action
    }

    private static void addCourse() {
        System.out.print("Enter course code (e.g. CSC101): ");
        String code = scanner.nextLine().trim();
        if (code.isEmpty()) {
            System.out.println("Course code cannot be empty. Add course cancelled.");
            return;
        }

        System.out.print("Enter course title: ");
        String title = scanner.nextLine().trim();
        if (title.isEmpty()) {
            System.out.println("Course title cannot be empty. Add course cancelled.");
            return;
        }

        System.out.print("Enter number of units: ");
        int units = readInt();
        if (units <= 0) {
            System.out.println("Units must be a positive number. Add course cancelled.");
            return;
        }

        boolean added = manager.addCourse(code, title, units);
        if (added) {
            System.out.println("Course added successfully: " + code.toUpperCase());
        } else {
            System.out.println("A course with code " + code.toUpperCase() + " already exists.");
        }
    }

    private static void viewAllCourses() {
        if (manager.isEmpty()) {
            System.out.println("No courses recorded yet.");
            return;
        }
        System.out.println("\nCODE       TITLE                          UNITS");
        System.out.println("-------------------------------------------------");
        List<Course> all = manager.getAllCourses();
        for (Course c : all) {
            System.out.println(c);
        }
        System.out.println("-------------------------------------------------");
        System.out.println("Total courses: " + all.size());
    }

    private static void searchCourse() {
        if (manager.isEmpty()) {
            System.out.println("No courses recorded yet.");
            return;
        }
        System.out.print("Enter course code to search: ");
        String code = scanner.nextLine().trim();
        if (code.isEmpty()) {
            System.out.println("Course code cannot be empty.");
            return;
        }

        Course found = manager.searchByCode(code);
        if (found != null) {
            System.out.println("Course found: " + found);
        } else {
            System.out.println("No course found with code " + code.toUpperCase());
        }
    }

    private static void computeTotalUnits() {
        if (manager.isEmpty()) {
            System.out.println("No courses recorded yet. Total units: 0");
            return;
        }
        int total = manager.computeTotalUnits();
        System.out.println("Total units across all courses: " + total);
    }

    private static void saveToFile() {
        System.out.print("Enter file name to save to (leave blank for 'courses.txt'): ");
        String fileName = scanner.nextLine().trim();
        try {
            manager.saveToFile(fileName);
            System.out.println("Courses saved successfully.");
        } catch (IOException e) {
            System.out.println("Error saving file: " + e.getMessage());
        }
    }

    private static void loadFromFile() {
        System.out.print("Enter file name to load from (leave blank for 'courses.txt'): ");
        String fileName = scanner.nextLine().trim();
        try {
            int skipped = manager.loadFromFile(fileName);
            System.out.println("Courses loaded successfully.");
            if (skipped > 0) {
                System.out.println("Note: " + skipped + " line(s) were malformed and skipped.");
            }
        } catch (IOException e) {
            System.out.println("Error loading file: " + e.getMessage());
        }
    }

    /**
     * Reads an integer from the console safely, re-prompting on invalid
     * input instead of letting the program crash on bad data.
     */
    private static int readInt() {
        while (true) {
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.print("Invalid number, please try again: ");
            }
        }
    }
}
