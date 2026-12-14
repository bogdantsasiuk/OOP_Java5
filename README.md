# Лабораторна робота №4 — Поліморфізм, абстрактні класи, enum, records

## Що зроблено

| № | Вимога | Реалізація |
|---|--------|-----------|
| 1 | Абстрактна ієрархія, ≥2 абстрактні методи | `Person` (abstract, **sealed**) має 3 абстрактні методи: `getRole()`, `getDescription()`, `getMaxWeeklyHours()` — у `Student` і `Teacher` реалізовані по-різному. Також `Notification` отримав абстрактний `getChannel()`. Усюди викликається через посилання базового типу (`List<Person>`, `List<Notification>`). |
| 2 | enum з полями та методами | `AcademicStatus` (label, minAverage, scholarshipPercent; `fromAverage()`, `isScholarshipEligible()`) — статус студента за середнім балом. `NotificationChannel` (назва, ціна сегмента, ліміт символів; `segmentsFor()`, `costFor()`) — використовується для підрахунку вартості сповіщень. |
| 3 | toString/equals/hashCode ≥3 класи | `Person` (за `id`), `Course` (за `title` + `teacher`), `MessageContent` (за `title` + `body`). Обґрунтування — в коментарях над методами. toString також у `Student`, `Teacher`, `Course`, `Notification`. |
| 4 | Shallow vs deep copy | `Course`: `shallowCopy()` (ділить `Teacher` і список студентів з оригіналом) та конструктор копіювання `Course(Course)` (глибока копія; використовує `Student(Student)` та `Teacher(Teacher)`). Доказ — `Lab4Demo.demoCopy`: після змін в оригіналі shallow-копія змінюється, deep — ні. |
| 5 | ≥2 records | `SearchCriteria` (з валідацією в компактному конструкторі та методом `matches`), `StudentReportRow`, `CourseStats`. |
| 6 | Різна поведінка за типом | `ReportService.describePerson` — `switch` з pattern matching по `Person` (sealed → без `default`); `instanceof` з pattern matching у звіті; `NotificationCenter.describe` — `switch` по типу сповіщення; `NotificationCenter.printStatistics` — `switch` по enum `NotificationChannel`. |

## Змінені / нові файли
**Нові:** `AcademicStatus`, `NotificationChannel`, `SearchCriteria`, `StudentReportRow`, `CourseStats`, `ReportService`, `Lab4Demo`.
**Змінені:** `Person`, `Student`, `Teacher`, `Course`, `MessageContent`, `Notification`, `SmsNotification`, `PushNotification`, `EmergencyAlert`, `NotificationCenter`, `UniversityService`, `Main`.

Формат збереження (`university_data.ser`) не змінився: у серіалізовані класи нові поля не додавались.
Вимоги до середовища: Java 21+ (pattern matching для switch).
