
public record StudentReportRow(String name, String faculty, double average, AcademicStatus status) {

    public static StudentReportRow from(Student s) {
        return new StudentReportRow(s.getName(), s.getFaculty(), s.getAverage(), s.getStatus());
    }

    @Override
    public String toString() {
        return String.format("%-15s | %-5s | сер. бал %.1f | %s (стипендія +%d%%)",
                name, faculty, average, status.getLabel(), status.getScholarshipPercent());
    }
}
