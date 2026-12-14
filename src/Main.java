import java.util.InputMismatchException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        try {
            runMenu(scanner);
        } finally {
            scanner.close();
        }
    }

    private static void runMenu(Scanner scanner) {
        NotificationCenter notifCenter = new NotificationCenter("Система сповіщень Університету");

        UniversityService uniService = new UniversityService(notifCenter);
        ReportService reportService = new ReportService();

        while (true) {
            System.out.println("\n=== СИСТЕМА УПРАВЛІННЯ НАВЧАЛЬНИМ ПРОЦЕСОМ ===");
            System.out.println("1. Додати студента");
            System.out.println("2. Додати викладача та курс");
            System.out.println("3. Записати студента на курс");
            System.out.println("4. Виставити оцінку студенту");
            System.out.println("5. Показати всі курси (з пагінацією)");
            System.out.println("6. Показати всіх студентів (Залікові книжки)");
            System.out.println("7. Обробити чергу сповіщень");
            System.out.println("8. [ЛР4] Пошук студентів (record SearchCriteria)");
            System.out.println("9. [ЛР4] Звіт по людях і курсах (switch по типу)");
            System.out.println("10. [ЛР4] Статистика сповіщень (enum + pattern matching)");
            System.out.println("11. [ЛР4] Копіювання курсу: shallow vs deep");
            System.out.println("12. [ЛР4] Повна демонстрація всіх завдань ЛР4");
            System.out.println("13. [ЛР5] Демонстрація винятків, Optional, generics");
            System.out.println("0. Вихід (дані зберігаються автоматично)");

            int choice = readInt(scanner, "Оберіть дію: ");

            switch (choice) {
                case 1:
                    System.out.print("Ім'я студента: ");
                    String sName = scanner.nextLine();
                    System.out.print("Номер телефону: ");
                    String sPhone = scanner.nextLine();
                    System.out.print("Факультет (напр. ФІТ, ФЕУ, ФПН): ");
                    String sFac = scanner.nextLine();
                    uniService.addStudent(new Student(String.valueOf(System.currentTimeMillis()), sName, sPhone, sFac));
                    System.out.println("Студента додано!");
                    break;
                case 2:
                    System.out.print("Ім'я викладача: ");
                    String tName = scanner.nextLine();
                    System.out.print("Кафедра: ");
                    String tDep = scanner.nextLine();
                    Teacher teacher = new Teacher(String.valueOf(System.currentTimeMillis()), tName, "000", tDep);
                    uniService.addTeacher(teacher);

                    System.out.print("Назва курсу, який він читає: ");
                    String cTitle = scanner.nextLine();
                    uniService.addCourse(new Course(cTitle, teacher));
                    System.out.println("Викладача та курс створено!");
                    break;
                case 3:
                    System.out.print("Ім'я студента: ");
                    String enrollStudentName = scanner.nextLine();
                    System.out.print("Назва курсу: ");
                    String enrollCourseTitle = scanner.nextLine();
                    try {
                        Student enrolling = uniService.studentRepository()
                                .findFirst(s -> s.getName().equalsIgnoreCase(enrollStudentName.trim()))
                                .orElseThrow(() -> new EntityNotFoundException("Студент", enrollStudentName.trim()));
                        Course enrollCourse = uniService.courseRepository().requireById(enrollCourseTitle.trim());
                        uniService.enrollStudentInCourse(enrolling, enrollCourse);
                        System.out.println("Студента " + enrolling.getName() + " записано на курс " + enrollCourse.getTitle());
                    } catch (EntityNotFoundException | CourseFullException e) {
                        System.out.println("Помилка: " + e.getMessage());
                    }
                    break;
                case 4:
                    System.out.print("Ім'я студента: ");
                    String gradeStudentName = scanner.nextLine();
                    System.out.print("Назва курсу для оцінки: ");
                    String gradeCourseTitle = scanner.nextLine();
                    int gradeValue = readInt(scanner, "Оцінка: ");
                    try {
                        Student graded = uniService.studentRepository()
                                .findFirst(s -> s.getName().equalsIgnoreCase(gradeStudentName.trim()))
                                .orElseThrow(() -> new EntityNotFoundException("Студент", gradeStudentName.trim()));
                        uniService.gradeStudent(graded, gradeCourseTitle.trim(), gradeValue);
                        System.out.println("Оцінку виставлено!");
                    } catch (EntityNotFoundException | InvalidInputException e) {
                        System.out.println("Помилка: " + e.getMessage());
                    }
                    break;
                case 5:
                    int page = readInt(scanner, "Введіть номер сторінки: ");
                    try {
                        uniService.displayCoursesWithPagination(page, 2);
                    } catch (InvalidInputException e) {
                        System.out.println("Помилка: " + e.getMessage());
                    }
                    break;
                case 6:
                    System.out.println("--- Список студентів ---");
                    for (Student s : uniService.getStudents()) {
                        System.out.println(s);
                    }
                    break;
                case 7:
                    notifCenter.processAllNotifications();
                    break;
                case 8:
                    System.out.print("Частина імені (Enter - пропустити): ");
                    String qName = scanner.nextLine();
                    System.out.print("Факультет (Enter - пропустити): ");
                    String qFac = scanner.nextLine();
                    System.out.print("Мінімальний середній бал (Enter - пропустити): ");
                    String qAvg = scanner.nextLine().trim();
                    try {
                        SearchCriteria criteria = new SearchCriteria(qName, qFac,
                                qAvg.isEmpty() ? null : Double.valueOf(qAvg));
                        System.out.println("Критерії: " + criteria);
                        var found = reportService.search(uniService.getStudents(), criteria);
                        if (found.isEmpty()) System.out.println("Нікого не знайдено.");
                        found.forEach(f -> System.out.println(StudentReportRow.from(f)));
                    } catch (IllegalArgumentException e) {
                        System.out.println("Помилка: " + e.getMessage());
                    }
                    break;
                case 9:
                    reportService.printPeopleReport(uniService.getAllPeople());
                    reportService.printCourseStats(uniService.getCourses());
                    break;
                case 10:
                    notifCenter.printStatistics();
                    break;
                case 11:
                    if (uniService.getCourses().isEmpty()) {
                        System.out.println("Спочатку додайте курс!");
                        break;
                    }
                    Course orig = uniService.getCourses().get(0);
                    Course shallow = orig.shallowCopy();
                    Course deep = new Course(orig);
                    System.out.println("Оригінал: " + orig);
                    System.out.println("Спільний список студентів: shallow=" + shallow.sharesStudentListWith(orig)
                            + ", deep=" + deep.sharesStudentListWith(orig));
                    Student extra = new Student("COPY-" + System.currentTimeMillis(), "Тимчасовий", "000", "ФІТ");
                    orig.enrollStudent(extra);
                    System.out.println("Після додавання студента в оригінал -> оригінал: "
                            + orig.getEnrolledStudents().size() + ", shallow: " + shallow.getEnrolledStudents().size()
                            + ", deep: " + deep.getEnrolledStudents().size());
                    System.out.println("(тимчасового студента буде збережено тільки якщо далі щось змінити; "
                            + "для чистоти даних перезапустіть програму)");
                    break;
                case 12:
                    Lab4Demo.run();
                    break;
                case 13:
                    Lab5Demo.run();
                    break;
                case 0:
                    System.out.println("Вихід із програми. Всі дані збережено у university_data.ser");
                    return;
                default:
                    System.out.println("Невідома команда.");
            }
        }
    }

    private static int readInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                int value = scanner.nextInt();
                scanner.nextLine();
                return value;
            } catch (InputMismatchException e) {
                System.out.println("Помилка введення: потрібно ввести ціле число.");
                scanner.nextLine();
            }
        }
    }
}
