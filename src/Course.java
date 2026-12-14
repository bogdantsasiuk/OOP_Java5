import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Course implements Serializable, Identifiable<String> {
    private static final long serialVersionUID = 1L;
    public static final int MAX_STUDENTS = 30;
    private final String title;
    private final Teacher teacher;
    private final List<Student> enrolledStudents;

    public Course(String title, Teacher teacher) {
        this.title = title;
        this.teacher = teacher;
        this.enrolledStudents = new ArrayList<>();
    }

    private Course(String title, Teacher teacher, List<Student> sharedStudents) {
        this.title = title;
        this.teacher = teacher;
        this.enrolledStudents = sharedStudents;
    }

    public Course(Course other) {
        this.title = other.title;
        this.teacher = other.teacher == null ? null : new Teacher(other.teacher);
        this.enrolledStudents = new ArrayList<>();
        for (Student s : other.enrolledStudents) {
            this.enrolledStudents.add(new Student(s));
        }
    }

    public Course shallowCopy() {
        return new Course(title, teacher, enrolledStudents);
    }

    @Override
    public String getId() { return title; }

    public String getTitle() { return title; }
    public Teacher getTeacher() { return teacher; }
    public List<Student> getEnrolledStudents() { return Collections.unmodifiableList(enrolledStudents); }

    public boolean sharesStudentListWith(Course other) {
        return this.enrolledStudents == other.enrolledStudents;
    }

    public void ensureCapacity() throws CourseFullException {
        if (enrolledStudents.size() >= MAX_STUDENTS) {
            throw new CourseFullException(title, MAX_STUDENTS);
        }
    }

    public void enrollStudent(Student student) {
        if (!enrolledStudents.contains(student)) { // contains тепер працює через Person.equals (за id)
            enrolledStudents.add(student);
        }
    }

    @Override
    public String toString() {
        return "Курс: " + title + " | Викладач: " + (teacher != null ? teacher.getName() : "Немає") +
                " | Студентів: " + enrolledStudents.size();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Course course = (Course) o;
        return Objects.equals(title, course.title) && Objects.equals(teacher, course.teacher);
    }

    @Override
    public int hashCode() {
        return Objects.hash(title, teacher);
    }
}
