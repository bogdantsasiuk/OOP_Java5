import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ReportService {

    public List<Student> search(List<Student> students, SearchCriteria criteria) {
        return students.stream().filter(criteria::matches).collect(Collectors.toList());
    }

    public double totalCost(List<? extends Notification> notifications) {
        return notifications.stream().mapToDouble(Notification::getCost).sum();
    }

    public <T> void transferAll(List<? super T> target, List<? extends T> source) {
        target.addAll(source);
    }

    public String describePerson(Person p) {
        return switch (p) {
            case Student s -> {
                StudentReportRow row = StudentReportRow.from(s);
                yield "[Студент] " + row;
            }
            case Teacher t -> "[Викладач] " + t.getName() + ", " + t.getDescription();
        };
    }

    public void printPeopleReport(List<? extends Person> people) {
        System.out.println("=== ЗВІТ ПО ЛЮДЯХ ===");
        int students = 0, teachers = 0;
        for (Person p : people) {
            System.out.println(describePerson(p));
            if (p instanceof Student s && s.getStatus().isScholarshipEligible()) {
                System.out.println("    -> має право на підвищену стипендію +"
                        + s.getStatus().getScholarshipPercent() + "%");
            }
            if (p instanceof Student) students++;
            else if (p instanceof Teacher) teachers++;
        }
        System.out.println("Разом: студентів " + students + ", викладачів " + teachers);
    }

    public List<CourseStats> courseStats(List<Course> courses) {
        List<CourseStats> result = new ArrayList<>();
        for (Course c : courses) {
            double avg = c.getEnrolledStudents().stream()
                    .flatMap(s -> s.getGrade(c.getTitle()).stream())
                    .mapToInt(Integer::intValue)
                    .average().orElse(0.0);
            String teacher = c.getTeacher() != null ? c.getTeacher().getName() : "—";
            result.add(new CourseStats(c.getTitle(), teacher, c.getEnrolledStudents().size(), avg));
        }
        return result;
    }

    public void printCourseStats(List<Course> courses) {
        System.out.println("=== СТАТИСТИКА ПО КУРСАХ ===");
        for (CourseStats cs : courseStats(courses)) {
            System.out.println(cs);
        }
    }
}
