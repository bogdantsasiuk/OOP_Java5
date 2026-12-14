import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class Lab5Demo {

    public static void run() {
        Teacher teacher = new Teacher("T1", "Іваненко І.І.", "0501111111", "Кафедра ІТ");
        Student anna = new Student("S1", "Анна", "0502222222", "ФІТ");
        Student petro = new Student("S2", "Петро", "0503333333", "ФЕУ");
        anna.setGrade("ООП", 95);
        petro.setGrade("ООП", 78);
        Course oop = new Course("ООП", teacher);
        oop.enrollStudent(anna);
        oop.enrollStudent(petro);

        demoExceptions(teacher, anna, petro);
        demoOptional(anna, petro);
        demoGenerics(anna, petro, oop);
        demoWildcards(anna, petro, teacher);
    }

    private static void title(String text) {
        System.out.println("\n################ " + text + " ################");
    }

    private static void demoExceptions(Teacher teacher, Student anna, Student petro) {
        title("П.1 Ієрархія винятків: UniversityException (checked) і InvalidInputException (unchecked)");

        Repository<Student, String> students = new Repository<>("Студент", new ArrayList<>(List.of(anna, petro)));
        try {
            System.out.println("Знайдено: " + students.requireById("S1").getName());
            students.requireById("S404");
            System.out.println("Цей рядок не виконається");
        } catch (EntityNotFoundException e) {
            System.out.println("Перехоплено EntityNotFoundException: " + e.getMessage());
            System.out.println("  тип сутності=" + e.getEntityType() + ", id=" + e.getEntityId());
        } finally {
            System.out.println("  finally: перевірка пошуку завершена");
        }

        Course full = new Course("Перевантажений курс", teacher);
        for (int i = 1; i <= Course.MAX_STUDENTS; i++) {
            full.enrollStudent(new Student("F" + i, "Студент " + i, "0", "ФІТ"));
        }
        try {
            full.ensureCapacity();
        } catch (CourseFullException e) {
            System.out.println("Перехоплено CourseFullException: " + e.getMessage());
            System.out.println("  курс=" + e.getCourseTitle() + ", місткість=" + e.getCapacity());
        }

        try {
            Validation.requireGrade(150);
        } catch (InvalidInputException e) {
            System.out.println("Перехоплено InvalidInputException (unchecked): " + e.getMessage());
            System.out.println("  поле=" + e.getFieldName() + ", значення=" + e.getRejectedValue());
        }
        try {
            Validation.requirePage(0);
        } catch (InvalidInputException e) {
            System.out.println("Перехоплено InvalidInputException для сторінки: " + e.getMessage());
        }
        try {
            students.requireById("S777");
        } catch (UniversityException | InvalidInputException e) {
            System.out.println("Multi-catch (базовий checked клас) перехопив: " + e.getMessage());
        }
    }

    private static void demoOptional(Student anna, Student petro) {
        title("П.2 Optional замість null");

        Optional<Integer> present = anna.getGrade("ООП");
        Optional<Integer> missing = anna.getGrade("Фізика");
        System.out.println("getGrade(ООП) -> " + present + " | getGrade(Фізика) -> " + missing);
        System.out.println("orElse: " + missing.map(g -> "оцінка " + g).orElse("оцінки немає"));
        present.ifPresent(g -> System.out.println("ifPresent: Анна має оцінку " + g));
        missing.ifPresentOrElse(
                g -> System.out.println("ifPresentOrElse: " + g),
                () -> System.out.println("ifPresentOrElse: з Фізики оцінки немає"));

        Repository<Student, String> students = new Repository<>("Студент", new ArrayList<>(List.of(anna, petro)));
        Optional<Student> found = students.findFirst(s -> s.getName().equals("Петро"));
        System.out.println("findFirst(Петро) isPresent=" + found.isPresent());
        System.out.println("findById(S99) -> " + students.findById("S99"));
        try {
            Student s = students.findFirst(x -> x.getName().equals("Невідомий"))
                    .orElseThrow(() -> new EntityNotFoundException("Студент", "Невідомий"));
            System.out.println(s);
        } catch (EntityNotFoundException e) {
            System.out.println("orElseThrow: " + e.getMessage());
        }
    }

    private static void demoGenerics(Student anna, Student petro, Course oop) {
        title("П.3 Generic Repository<T extends Identifiable<ID>, ID> для двох сутностей");

        Repository<Student, String> students = new Repository<>("Студент", new ArrayList<>(List.of(anna, petro)));
        Repository<Course, String> courses = new Repository<>("Курс", new ArrayList<>(List.of(oop)));

        System.out.println("Студентів у репозиторії: " + students.size() + ", курсів: " + courses.size());
        System.out.println("Студент за id: " + students.findById("S2").map(Student::getName).orElse("—"));
        System.out.println("Курс за назвою (ID=String): " + courses.findById("ООП").map(Course::getTitle).orElse("—"));
        System.out.println("Курс з ідентифікатором Фізика: " + courses.findById("Фізика").isPresent());
    }

    private static void demoWildcards(Student anna, Student petro, Teacher teacher) {
        title("П.4 Wildcards: ? extends (читання) і ? super (запис)");

        ReportService rs = new ReportService();
        List<Notification> notifications = List.of(
                new SmsNotification("0502222222", "УНІВЕРСИТЕТ", "Вас зараховано на курс ООП"),
                new PushNotification("0502222222", "Журнал", "Нова оцінка!", "Ви отримали 95 балів"));
        System.out.println("Загальна вартість сповіщень (List<? extends Notification>): "
                + rs.totalCost(notifications) + " грн");

        List<Person> people = new ArrayList<>();
        rs.transferAll(people, List.of(anna, petro));
        rs.transferAll(people, List.of(teacher));
        System.out.println("Зібрано у List<Person> через List<? super Student>: " + people.size() + " осіб");
        people.forEach(p -> System.out.println("  " + p.getRole() + ": " + p.getName()));
    }
}
