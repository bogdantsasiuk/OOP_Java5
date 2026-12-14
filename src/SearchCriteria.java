/**
 * ЛР4 (п.5): record — параметри пошуку студентів (DTO / value-object).
 * Порожні рядки та null означають "фільтр не застосовується".
 */
public record SearchCriteria(String nameQuery, String faculty, Double minAverage) {

    // компактний конструктор: нормалізація та валідація
    public SearchCriteria {
        nameQuery = nameQuery == null ? "" : nameQuery.trim();
        faculty = faculty == null ? "" : faculty.trim().toUpperCase();
        if (minAverage != null && (minAverage < 0 || minAverage > 100)) {
            throw new IllegalArgumentException("Середній бал має бути в межах 0..100");
        }
    }

    public boolean matches(Student s) {
        boolean nameOk = nameQuery.isEmpty()
                || s.getName().toLowerCase().contains(nameQuery.toLowerCase());
        boolean facultyOk = faculty.isEmpty()
                || s.getFaculty().equalsIgnoreCase(faculty);
        boolean avgOk = minAverage == null || s.getAverage() >= minAverage;
        return nameOk && facultyOk && avgOk;
    }
}
