import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Демонстрація всіх пунктів ЛР4 на об'єктах предметної області (університет + сповіщення).
 * Працює на власних тимчасових даних і НЕ чіпає файл university_data.ser.
 */
public class Lab4Demo {

    public static void run() {
        Teacher teacher = new Teacher("T1", "Іваненко І.І.", "0501111111", "Кафедра ІТ");
        Student anna = new Student("S1", "Анна", "0502222222", "ФІТ");
        Student petro = new Student("S2", "Петро", "0503333333", "ФЕУ");
        Student olya = new Student("S3", "Оля", "0504444444", "ФІТ");
        Course oop = new Course("ООП", teacher);
        oop.enrollStudent(anna);
        oop.enrollStudent(petro);
        anna.setGrade("ООП", 95);
        anna.setGrade("Бази даних", 91);
        petro.setGrade("ООП", 78);
        olya.setGrade("ООП", 45);

        demoPolymorphism(teacher, anna, petro, olya);
        demoEnums(anna, petro, olya);
        demoObjectMethods(teacher, anna, oop);
        demoCopy(oop, teacher, anna);
        demoRecords(anna, petro, olya);
        demoTypeDispatch(teacher, anna, petro, olya, oop);
    }

    private static void title(String text) {
        System.out.println("\n################ " + text + " ################");
    }

    // п.1: абстрактний клас + поліморфізм
    private static void demoPolymorphism(Teacher t, Student a, Student p, Student o) {
        title("П.1 Абстрактний клас Person: поліморфізм");
        List<Person> people = List.of(t, a, p, o);          // посилання базового типу
        for (Person person : people) {                       // виклик через Person, не через Student/Teacher
            System.out.println(person.getRole() + " " + person.getName()
                    + " | " + person.getDescription()
                    + " | макс. годин/тиждень: " + person.getMaxWeeklyHours());
        }
        System.out.println("-- Notification (абстрактний): getChannel() у нащадків різний --");
        List<Notification> list = List.of(
                new SmsNotification("0502222222", "УНІВЕРСИТЕТ", "Вас зараховано на курс ООП"),
                new PushNotification("0502222222", "Журнал", "Нова оцінка!", "Ви отримали 95 балів"));
        for (Notification n : list) {
            System.out.println(n + " -> " + n.getChannel().getDisplayName());
        }
    }

    // п.2: enum з полями та методами
    private static void demoEnums(Student a, Student p, Student o) {
        title("П.2 Enum: AcademicStatus та NotificationChannel");
        for (Student s : List.of(a, p, o)) {
            AcademicStatus st = s.getStatus();
            System.out.printf("%s: сер. бал %.1f -> %s, стипендія +%d%%, право на підвищену: %b%n",
                    s.getName(), s.getAverage(), st.getLabel(), st.getScholarshipPercent(),
                    st.isScholarshipEligible());
        }
        String longText = "x".repeat(350);
        for (NotificationChannel ch : NotificationChannel.values()) {
            System.out.printf("Канал %s: текст 350 символів = %d сегм., вартість %.2f грн%n",
                    ch.getDisplayName(), ch.segmentsFor(longText), ch.costFor(longText));
        }
    }

    // п.3: toString / equals / hashCode
    private static void demoObjectMethods(Teacher t, Student a, Course oop) {
        title("П.3 toString / equals / hashCode");
        Student annaClone = new Student("S1", "Анна (інша копія)", "000", "ІНШИЙ");
        System.out.println("Person.equals (однаковий id): " + a.equals(annaClone));
        System.out.println("hashCode збігаються: " + (a.hashCode() == annaClone.hashCode()));
        Set<Person> set = new HashSet<>(List.of(a));
        set.add(annaClone);
        System.out.println("HashSet з двох студентів з id=S1 має розмір: " + set.size() + " (дублікат відсіяно)");

        Course sameCourse = new Course("ООП", new Teacher("T1", "Інше ім'я", "1", "Інша"));
        Course otherTeacher = new Course("ООП", new Teacher("T2", "Петренко", "2", "ІТ"));
        System.out.println("Course.equals (назва + id викладача збігаються): " + oop.equals(sameCourse));
        System.out.println("Course.equals (інший викладач): " + oop.equals(otherTeacher));

        MessageContent m1 = new MessageContent("Привіт", "Текст");
        MessageContent m2 = new MessageContent("Привіт", "Текст");
        System.out.println("MessageContent: " + m1 + " equals " + m1.equals(m2)
                + ", hash збігається: " + (m1.hashCode() == m2.hashCode()));
        System.out.println("toString: " + oop);
    }

    // п.4: shallow vs deep copy
    private static void demoCopy(Course original, Teacher teacher, Student anna) {
        title("П.4 Поверхневе та глибоке копіювання Course");
        Course shallow = original.shallowCopy();
        Course deep = new Course(original);

        System.out.println("Спільний список студентів: shallow=" + shallow.sharesStudentListWith(original)
                + ", deep=" + deep.sharesStudentListWith(original));
        System.out.println("Той самий об'єкт викладача: shallow="
                + (shallow.getTeacher() == original.getTeacher())
                + ", deep=" + (deep.getTeacher() == original.getTeacher())
                + " (але deep.equals: " + deep.getTeacher().equals(original.getTeacher()) + ")");

        System.out.println("\nДО змін: оригінал=" + original.getEnrolledStudents().size()
                + ", shallow=" + shallow.getEnrolledStudents().size()
                + ", deep=" + deep.getEnrolledStudents().size() + " студентів");

        // 1) додаємо нового студента в ОРИГІНАЛ
        original.enrollStudent(new Student("S9", "Новий студент", "0509999999", "ФІТ"));
        System.out.println("Після додавання студента в оригінал: оригінал="
                + original.getEnrolledStudents().size()
                + ", shallow=" + shallow.getEnrolledStudents().size() + " (змінився!)"
                + ", deep=" + deep.getEnrolledStudents().size() + " (не змінився)");

        // 2) змінюємо оцінку студента в ОРИГІНАЛІ
        original.getEnrolledStudents().get(0).setGrade("ООП", 10);
        System.out.println("Після зміни оцінки Анни в оригіналі на 10: оригінал="
                + original.getEnrolledStudents().get(0).getGrade("ООП").orElse(null)
                + ", shallow=" + shallow.getEnrolledStudents().get(0).getGrade("ООП").orElse(null) + " (змінилась!)"
                + ", deep=" + deep.getEnrolledStudents().get(0).getGrade("ООП").orElse(null) + " (залишилась 95)");
        anna.setGrade("ООП", 95); // повертаємо як було
    }

    // п.5: records
    private static void demoRecords(Student a, Student p, Student o) {
        title("П.5 Records: SearchCriteria, StudentReportRow, CourseStats");
        List<Student> all = List.of(a, p, o);
        ReportService rs = new ReportService();

        SearchCriteria c1 = new SearchCriteria("  ", "ФІТ", 50.0);
        SearchCriteria c2 = new SearchCriteria(null, "фіт", 50.0);
        System.out.println("record toString: " + c1);
        System.out.println("record equals (після нормалізації): " + c1.equals(c2) + " -> hash "
                + (c1.hashCode() == c2.hashCode()));
        System.out.println("Результат пошуку ФІТ, бал >= 50: "
                + rs.search(all, c1).stream().map(Student::getName).toList());
        try {
            new SearchCriteria("", "", 150.0);
        } catch (IllegalArgumentException e) {
            System.out.println("Валідація в компактному конструкторі: " + e.getMessage());
        }
        System.out.println("StudentReportRow: " + StudentReportRow.from(a));
    }

    // п.6: обробка списку базового типу з визначенням конкретного типу
    private static void demoTypeDispatch(Teacher t, Student a, Student p, Student o, Course oop) {
        title("П.6 Різна поведінка залежно від конкретного типу");
        ReportService rs = new ReportService();
        List<Person> people = new ArrayList<>(List.of(t, a, p, o));
        rs.printPeopleReport(people);
        rs.printCourseStats(List.of(oop));

        NotificationCenter center = new NotificationCenter("Демо-центр");
        center.addNotification(new SmsNotification("0502222222", "УНІВЕРСИТЕТ", "Вас зараховано на курс ООП"));
        center.addNotification(new PushNotification("0502222222", "Журнал", "Нова оцінка!", "95 балів"));
        center.addNotification(new EmergencyAlert("0503333333", "Тривога", "Негайно в укриття", 4));
        center.printStatistics();
        System.out.println();
        center.processAllNotifications();
    }
}
