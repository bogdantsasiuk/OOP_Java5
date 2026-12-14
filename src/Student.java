import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public final class Student extends Person {
    private static final long serialVersionUID = 1L;
    private String faculty;
    private Map<String, Integer> gradebook;

    public Student(String id, String name, String phone, String faculty) {
        super(id, name, phone);
        this.faculty = faculty;
        this.gradebook = new HashMap<>();
    }

    public Student(Student other) {
        super(other);
        this.faculty = other.faculty;
        this.gradebook = new HashMap<>(other.gradebook);
    }

    public void setGrade(String courseName, int grade) {
        gradebook.put(courseName, grade);
    }

    public Optional<Integer> getGrade(String courseName) { return Optional.ofNullable(gradebook.get(courseName)); }
    public String getFaculty() { return faculty; }
    public Map<String, Integer> getGradebook() { return Collections.unmodifiableMap(gradebook); }

    public double getAverage() {
        return gradebook.values().stream().mapToInt(Integer::intValue).average().orElse(0.0);
    }

    public AcademicStatus getStatus() {
        if (gradebook.isEmpty()) return AcademicStatus.NO_GRADES;
        return AcademicStatus.fromAverage(getAverage());
    }

    @Override
    public String getRole() { return "Студент"; }

    @Override
    public String getDescription() {
        return "факультет " + faculty + ", сер. бал " + String.format("%.1f", getAverage())
                + ", статус: " + getStatus().getLabel();
    }

    @Override
    public int getMaxWeeklyHours() { return 30; }

    @Override
    public String toString() {
        return "Студент: " + name + " (Факультет: " + faculty + ") | Заліковка: " + gradebook;
    }
}
