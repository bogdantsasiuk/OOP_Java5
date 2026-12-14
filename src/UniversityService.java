import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class UniversityService {
    private UniversityStorage storage;
    private final String FILE_NAME = "university_data.ser";
    private NotificationCenter notificationCenter;
    private Repository<Student, String> studentRepository;
    private Repository<Course, String> courseRepository;

    public UniversityService(NotificationCenter notificationCenter) {
        this.notificationCenter = notificationCenter;
        loadData();
        this.studentRepository = new Repository<>("Студент", storage.students);
        this.courseRepository = new Repository<>("Курс", storage.courses);
    }

    public void addStudent(Student student) {
        studentRepository.add(student);
        saveData();
    }

    public void addTeacher(Teacher teacher) {
        storage.teachers.add(teacher);
        saveData();
    }

    public void addCourse(Course course) {
        courseRepository.add(course);
        saveData();
    }

    public void enrollStudentInCourse(Student student, Course course) throws CourseFullException {
        course.ensureCapacity();
        course.enrollStudent(student);
        saveData();

        Notification notif = new SmsNotification(
                student.getPhone(),
                "УНІВЕРСИТЕТ",
                "Вас успішно зараховано на курс: " + course.getTitle()
        );
        notificationCenter.addNotification(notif);
    }

    public void gradeStudent(Student student, String courseTitle, int grade)
            throws EntityNotFoundException, InvalidInputException {
        Validation.requireGrade(grade);
        courseRepository.requireById(courseTitle);
        student.setGrade(courseTitle, grade);
        saveData();

        Notification notif = new PushNotification(
                student.getPhone(),
                "Електронний Журнал",
                "Нова оцінка!",
                "Ви отримали " + grade + " балів з курсу " + courseTitle
        );
        notificationCenter.addNotification(notif);
    }

    public void displayCoursesWithPagination(int pageNumber, int pageSize) throws InvalidInputException {
        Validation.requirePage(pageNumber);
        List<Course> courses = storage.courses;
        int totalCourses = courses.size();
        int startIndex = (pageNumber - 1) * pageSize;
        int endIndex = Math.min(startIndex + pageSize, totalCourses);

        System.out.println("=== Каталог курсів (Сторінка " + pageNumber + ") ===");
        if (startIndex >= totalCourses) {
            System.out.println("Ця сторінка порожня.");
            return;
        }

        for (int i = startIndex; i < endIndex; i++) {
            System.out.println((i + 1) + ". " + courses.get(i).toString());
        }
    }

    public Repository<Student, String> studentRepository() { return studentRepository; }
    public Repository<Course, String> courseRepository() { return courseRepository; }

    public List<Student> getStudents() { return storage.students; }
    public List<Course> getCourses() { return storage.courses; }
    public List<Teacher> getTeachers() { return storage.teachers; }

    public List<Person> getAllPeople() {
        List<Person> all = new ArrayList<>();
        all.addAll(storage.teachers);
        all.addAll(storage.students);
        return all;
    }

    private void saveData() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            oos.writeObject(storage);
        } catch (IOException e) {
            System.out.println("Помилка збереження даних: " + e.getMessage());
        }
    }

    private void loadData() {
        File file = new File(FILE_NAME);
        if (file.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(FILE_NAME))) {
                storage = (UniversityStorage) ois.readObject();
            } catch (IOException | ClassNotFoundException e) {
                System.out.println("Помилка завантаження даних: " + e.getMessage());
                storage = new UniversityStorage();
            }
        } else {
            storage = new UniversityStorage();
        }
    }
}
