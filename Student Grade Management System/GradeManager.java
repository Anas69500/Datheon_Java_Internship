import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class GradeManager {
    private static final String CSV_FILE = "sample_student_grades.csv";
    private static final String REPORT_FILE = "report_cards.txt";

    private final List<Student> students;
    private final Scanner scanner;

    public GradeManager() {
        this.students = new ArrayList<>();
        this.scanner = new Scanner(System.in);
    }

    public static void main(String[] args) {
        GradeManager manager = new GradeManager();
        manager.loadFromCSV(CSV_FILE);
        manager.run();
    }

    public void loadFromCSV(String filePath) {
        File file = new File(filePath);
        if (!file.exists()) {
            System.out.println("Warning: '" + filePath + "' not found. Starting with an empty list.");
            return;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String headerLine = br.readLine();
            if (headerLine == null)
                return;

            // Extract subject names from headers: [student_id, name, math_score,
            // science_score, english_score, computer_score]
            String[] headers = headerLine.split(",");
            String[] subjects = new String[headers.length - 2];
            for (int i = 2; i < headers.length; i++) {
                subjects[i - 2] = headers[i].trim()
                        .replace("_score", "")
                        .toUpperCase();
            }

            String line;
            int count = 0;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty())
                    continue;

                String[] values = line.split(",");
                if (values.length < 2)
                    continue;

                String id = values[0].trim();
                String name = values[1].trim();

                if (findStudentById(id) != null)
                    continue;

                Student student = new Student(id, name);
                // Map values[2..5] to subjects[0..3]
                for (int i = 2; i < values.length && (i - 2) < subjects.length; i++) {
                    String scoreText = values[i].trim();
                    if (!scoreText.isEmpty()) {
                        double score = Double.parseDouble(scoreText);
                        student.addOrUpdateGrade(subjects[i - 2], score);
                    }
                }
                students.add(student);
                count++;
            }
            System.out.println("[Loaded] " + count + " student records from '" + filePath + "'.");
        } catch (IOException | IllegalArgumentException e) {
            System.out.println("Error reading CSV: " + e.getMessage());
        }
    }

    public void run() {
        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Select an option (1-5): ");

            switch (choice) {
                case 1 -> addStudent();
                case 2 -> recordMarks();
                case 3 -> computeClassMetrics();
                case 4 -> generateReportCards();
                case 5 -> {
                    System.out.println("Exiting Student Grade Management System. Goodbye!");
                    running = false;
                }
                default -> System.out.println("Invalid option. Please enter a number between 1 and 5.");
            }
        }
        scanner.close();
    }

    private void printMenu() {
        System.out.println("\n==========================================");
        System.out.println("     STUDENT GRADE MANAGEMENT SYSTEM      ");
        System.out.println("==========================================");
        System.out.println("1. Add Student");
        System.out.println("2. Record Marks");
        System.out.println("3. Compute Class Average & Median");
        System.out.println("4. Generate Report Cards");
        System.out.println("5. Exit");
        System.out.println("==========================================");
    }

    private void addStudent() {
        System.out.print("Enter Student ID: ");
        String id = scanner.nextLine().trim();

        if (findStudentById(id) != null) {
            System.out.println("Error: Student ID '" + id + "' already exists.");
            return;
        }

        System.out.print("Enter Student Name: ");
        String name = scanner.nextLine().trim();

        try {
            Student student = new Student(id, name);
            students.add(student);
            System.out.println("Success: Added " + student.getName() + " (ID: " + student.getId() + ").");
        } catch (IllegalArgumentException e) {
            System.out.println("Validation Error: " + e.getMessage());
        }
    }

    private void recordMarks() {
        if (students.isEmpty()) {
            System.out.println("No students found. Please add a student first.");
            return;
        }

        System.out.print("Enter Student ID: ");
        String id = scanner.nextLine().trim();
        Student student = findStudentById(id);

        if (student == null) {
            System.out.println("Error: Student ID '" + id + "' not found.");
            return;
        }

        System.out.print("Enter Course Name (e.g., MATH, SCIENCE, ENGLISH, COMPUTER): ");
        String course = scanner.nextLine().trim();
        double score = readDouble("Enter Marks (0.0 - 100.0): ");

        try {
            student.addOrUpdateGrade(course, score);
            System.out.printf("Success: Recorded %.2f in %s for %s.%n",
                    score, course.toUpperCase(), student.getName());
        } catch (IllegalArgumentException e) {
            System.out.println("Validation Error: " + e.getMessage());
        }
    }

    private void computeClassMetrics() {
        List<Double> averages = new ArrayList<>();
        double totalGPA = 0.0;

        for (Student s : students) {
            if (!s.getGrades().isEmpty()) {
                averages.add(s.calculateAverageScore());
                totalGPA += s.calculateGPA();
            }
        }

        if (averages.isEmpty()) {
            System.out.println("No graded students available to compute metrics.");
            return;
        }

        double sum = 0.0;
        for (double avg : averages) {
            sum += avg;
        }
        double classAverage = sum / averages.size();
        double classMeanGPA = totalGPA / averages.size();

        Collections.sort(averages);
        int n = averages.size();
        double classMedian = (n % 2 == 1)
                ? averages.get(n / 2)
                : (averages.get((n / 2) - 1) + averages.get(n / 2)) / 2.0;

        System.out.println("\n+----------------------------------------+");
        System.out.println("|         COHORT ACADEMIC METRICS        |");
        System.out.println("+----------------------------------------+");
        System.out.println(String.format("| %-24s | %11d |", "Total Registered", students.size()));
        System.out.println(String.format("| %-24s | %11d |", "Graded Students", n));
        System.out.println(String.format("| %-24s | %10.2f%% |", "Class Average Score", classAverage));
        System.out.println(String.format("| %-24s | %10.2f%% |", "Class Median Score", classMedian));
        System.out.println(String.format("| %-24s | %11.2f |", "Cohort Mean GPA (4.0)", classMeanGPA));
        System.out.println("+----------------------------------------+");
    }

    private void generateReportCards() {
        if (students.isEmpty()) {
            System.out.println("No student records available.");
            return;
        }

        StringBuilder sb = new StringBuilder();
        String title = "======================================= ACADEMIC REPORT CARDS =======================================";
        String divider = "+------+--------------------+------------------------------------------------+---------+-------+-------+";

        sb.append("\n").append(title).append("\n");
        sb.append(divider).append("\n");
        sb.append(String.format("| %-4s | %-18s | %-46s | %-7s | %-5s | %-5s |%n",
                "ID", "Student Name", "Course Grades", "Avg (%)", "GPA", "Grade"));
        sb.append(divider).append("\n");

        for (Student s : students) {
            String courseSummary = formatCourses(s.getGrades());
            String avgStr = s.getGrades().isEmpty() ? "N/A" : String.format("%.2f%%", s.calculateAverageScore());
            String gpaStr = s.getGrades().isEmpty() ? "N/A" : String.format("%.2f", s.calculateGPA());

            sb.append(String.format("| %-4s | %-18s | %-46s | %7s | %5s | %-5s |%n",
                    truncate(s.getId(), 4),
                    truncate(s.getName(), 18),
                    truncate(courseSummary, 46),
                    avgStr,
                    gpaStr,
                    s.getLetterGrade()));
        }
        sb.append(divider).append("\n");

        // Print to console
        System.out.print(sb.toString());

        // Export to report_cards.txt
        try (PrintWriter writer = new PrintWriter(new FileWriter(REPORT_FILE))) {
            writer.print(sb.toString());
            System.out.println("[Saved] Report cards exported to '" + REPORT_FILE + "' in your project folder.");
        } catch (IOException e) {
            System.out.println("Error saving report file: " + e.getMessage());
        }
    }

    private Student findStudentById(String id) {
        for (Student s : students) {
            if (s.getId().equalsIgnoreCase(id)) {
                return s;
            }
        }
        return null;
    }

    private String formatCourses(Map<String, Double> grades) {
        if (grades.isEmpty())
            return "No marks recorded";
        List list = new ArrayList<>();
        for (Map.Entry<String, Double> entry : grades.entrySet()) {
            list.add(String.format("%s:%.0f", entry.getKey(), entry.getValue()));
        }
        return String.join(", ", list);
    }

    private String truncate(String text, int maxLen) {
        if (text.length() <= maxLen)
            return text;
        return text.substring(0, maxLen - 3) + "...";
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a whole number.");
            }
        }
    }

    private double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Double.parseDouble(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a valid number.");
            }
        }
    }
}