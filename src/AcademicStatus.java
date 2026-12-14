public enum AcademicStatus {

    EXCELLENT("Відмінник", 90.0, 100),
    GOOD("Хорошист", 75.0, 25),
    SATISFACTORY("Задовільно", 60.0, 0),
    AT_RISK("Під загрозою відрахування", 0.0, 0),
    NO_GRADES("Оцінок ще немає", -1.0, 0);

    private final String label;
    private final double minAverage;
    private final int scholarshipPercent;

    AcademicStatus(String label, double minAverage, int scholarshipPercent) {
        this.label = label;
        this.minAverage = minAverage;
        this.scholarshipPercent = scholarshipPercent;
    }

    public String getLabel() { return label; }
    public double getMinAverage() { return minAverage; }
    public int getScholarshipPercent() { return scholarshipPercent; }

    public boolean isScholarshipEligible() {
        return scholarshipPercent > 0;
    }

    public static AcademicStatus fromAverage(double average) {
        for (AcademicStatus status : values()) {
            if (average >= status.minAverage) {
                return status;
            }
        }
        return NO_GRADES;
    }
}
