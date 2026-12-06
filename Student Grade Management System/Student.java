import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class Student {
    private String id;
    private String name;
    private final Map<String, Double> grades;

    public Student(String id, String name) {
        setId(id);
        setName(name);
        this.grades = new LinkedHashMap<>();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Student ID cannot be empty.");
        }
        this.id = id.trim();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Student name cannot be empty.");
        }
        this.name = name.trim();
    }

    public Map<String, Double> getGrades() {
        return Collections.unmodifiableMap(grades);
    }

    public void addOrUpdateGrade(String course, double score) {
        if (course == null || course.trim().isEmpty()) {
            throw new IllegalArgumentException("Course name cannot be empty.");
        }
        if (score < 0.0 || score > 100.0) {
            throw new IllegalArgumentException("Score must be between 0.0 and 100.0.");
        }
        grades.put(course.trim().toUpperCase(), score);
    }

    public double calculateAverageScore() {
        if (grades.isEmpty()) return 0.0;
        double sum = 0.0;
        for (double score : grades.values()) {
            sum += score;
        }
        return sum / grades.size();
    }

    public double calculateGPA() {
        if (grades.isEmpty()) return 0.0;
        double totalPoints = 0.0;
        for (double score : grades.values()) {
            totalPoints += scoreToGradePoint(score);
        }
        return totalPoints / grades.size();
    }

    private double scoreToGradePoint(double score) {
        if (score >= 90) return 4.0;
        if (score >= 80) return 3.0;
        if (score >= 70) return 2.0;
        if (score >= 60) return 1.0;
        return 0.0;
    }

    public String getLetterGrade() {
        if (grades.isEmpty()) return "N/A";
        double avg = calculateAverageScore();
        if (avg >= 90) return "A";
        if (avg >= 80) return "B";
        if (avg >= 70) return "C";
        if (avg >= 60) return "D";
        return "F";
    }
}
