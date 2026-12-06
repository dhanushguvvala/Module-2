import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Student Management System
 * Uses a LinkedHashMap (id -> Student) for fast lookup and insertion order,
 * and an ArrayList for searching and sorting.
 */
public class StudentManagementSystem {

    // ---------- Model ----------
    static class Student {
        private final int id;
        private String name;
        private int age;
        private String course;
        private double marks;

        Student(int id, String name, int age, String course, double marks) {
            this.id = id;
            this.name = name;
            this.age = age;
            this.course = course;
            this.marks = marks;
        }

        int getId() { return id; }
        String getName() { return name; }
        int getAge() { return age; }
        String getCourse() { return course; }
        double getMarks() { return marks; }

        void setName(String name) { this.name = name; }
        void setAge(int age) { this.age = age; }
        void setCourse(String course) { this.course = course; }
        void setMarks(double marks) { this.marks = marks; }

        @Override
        public String toString() {
            return String.format("| %-5d | %-20s | %-4d | %-15s | %-7.2f |",
                    id, name, age, course, marks);
        }
    }

    // ---------- Service (collection logic) ----------
    static class StudentManager {
        private final Map<Integer, Student> students = new LinkedHashMap<>();

        boolean addStudent(Student s) {
            if (students.containsKey(s.getId())) return false;
            students.put(s.getId(), s);
            return true;
        }

        Student findById(int id) {
            return students.get(id);
        }

        List<Student> searchByName(String keyword) {
            List<Student> result = new ArrayList<>();
            for (Student s : students.values()) {
                if (s.getName().toLowerCase().contains(keyword.toLowerCase())) {
                    result.add(s);
                }
            }
            return result;
        }

        boolean deleteStudent(int id) {
            return students.remove(id) != null;
        }

        List<Student> getAll() {
            return new ArrayList<>(students.values());
        }

        List<Student> getSortedByMarks() {
            List<Student> list = getAll();
            list.sort(Comparator.comparingDouble(Student::getMarks).reversed());
            return list;
        }

        List<Student> getSortedByName() {
            List<Student> list = getAll();
            list.sort(Comparator.comparing(s -> s.getName().toLowerCase()));
            return list;
        }

        boolean isEmpty() {
            return students.isEmpty();
        }
    }

    // ---------- UI ----------
    private static final Scanner sc = new Scanner(System.in);
    private static final StudentManager manager = new StudentManager();

    public static void main(String[] args) {
        // Sample data so you can test immediately
        manager.addStudent(new Student(1, "Arun Kumar", 20, "Java", 85.5));
        manager.addStudent(new Student(2, "Priya Sharma", 21, "Python", 92.0));
        manager.addStudent(new Student(3, "Rahul Reddy", 22, "Web Dev", 78.25));

        int choice;
        do {
            printMenu();
            choice = readInt("Enter your choice: ");
            switch (choice) {
                case 1 -> addStudent();
                case 2 -> displayStudents(manager.getAll(), "All Students");
                case 3 -> searchById();
                case 4 -> searchByName();
                case 5 -> updateStudent();
                case 6 -> deleteStudent();
                case 7 -> displayStudents(manager.getSortedByMarks(), "Students by Marks (High to Low)");
                case 8 -> displayStudents(manager.getSortedByName(), "Students by Name (A to Z)");
                case 0 -> System.out.println("Goodbye!");
                default -> System.out.println("Invalid choice. Try again.");
            }
        } while (choice != 0);
    }

    private static void printMenu() {
        System.out.println("\n===== STUDENT MANAGEMENT SYSTEM =====");
        System.out.println("1. Add Student");
        System.out.println("2. View All Students");
        System.out.println("3. Search by ID");
        System.out.println("4. Search by Name");
        System.out.println("5. Update Student");
        System.out.println("6. Delete Student");
        System.out.println("7. Sort by Marks");
        System.out.println("8. Sort by Name");
        System.out.println("0. Exit");
    }

    private static void addStudent() {
        int id = readInt("Enter ID: ");
        if (manager.findById(id) != null) {
            System.out.println("A student with this ID already exists.");
            return;
        }
        String name = readString("Enter name: ");
        int age = readInt("Enter age: ");
        String course = readString("Enter course: ");
        double marks = readDouble("Enter marks (0-100): ");

        manager.addStudent(new Student(id, name, age, course, marks));
        System.out.println("Student added successfully.");
    }

    private static void searchById() {
        int id = readInt("Enter ID to search: ");
        Student s = manager.findById(id);
        if (s == null) {
            System.out.println("No student found with ID " + id);
        } else {
            displayStudents(List.of(s), "Search Result");
        }
    }

    private static void searchByName() {
        String keyword = readString("Enter name or part of name: ");
        displayStudents(manager.searchByName(keyword), "Search Results");
    }

    private static void updateStudent() {
        int id = readInt("Enter ID of student to update: ");
        Student s = manager.findById(id);
        if (s == null) {
            System.out.println("No student found with ID " + id);
            return;
        }
        System.out.println("Leave a field blank to keep the current value.");

        String name = readOptional("New name [" + s.getName() + "]: ");
        if (!name.isEmpty()) s.setName(name);

        String age = readOptional("New age [" + s.getAge() + "]: ");
        if (!age.isEmpty()) {
            try { s.setAge(Integer.parseInt(age)); }
            catch (NumberFormatException e) { System.out.println("Invalid age, kept old value."); }
        }

        String course = readOptional("New course [" + s.getCourse() + "]: ");
        if (!course.isEmpty()) s.setCourse(course);

        String marks = readOptional("New marks [" + s.getMarks() + "]: ");
        if (!marks.isEmpty()) {
            try { s.setMarks(Double.parseDouble(marks)); }
            catch (NumberFormatException e) { System.out.println("Invalid marks, kept old value."); }
        }
        System.out.println("Student updated successfully.");
    }

    private static void deleteStudent() {
        int id = readInt("Enter ID to delete: ");
        if (manager.deleteStudent(id)) {
            System.out.println("Student deleted.");
        } else {
            System.out.println("No student found with ID " + id);
        }
    }

    private static void displayStudents(List<Student> list, String title) {
        System.out.println("\n--- " + title + " ---");
        if (list.isEmpty()) {
            System.out.println("No records to display.");
            return;
        }
        String line = "+-------+----------------------+------+-----------------+---------+";
        System.out.println(line);
        System.out.println(String.format("| %-5s | %-20s | %-4s | %-15s | %-7s |",
                "ID", "Name", "Age", "Course", "Marks"));
        System.out.println(line);
        for (Student s : list) System.out.println(s);
        System.out.println(line);
        System.out.println("Total: " + list.size());
    }

    // ---------- Input helpers (safe against bad input) ----------
    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    private static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Double.parseDouble(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private static String readString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = sc.nextLine().trim();
            if (!input.isEmpty()) return input;
            System.out.println("This field cannot be empty.");
        }
    }

    private static String readOptional(String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }
}