public final class Validation {

    private Validation() {
    }

    public static int requireGrade(int grade) {
        if (grade < 0 || grade > 100) {
            throw new InvalidInputException("оцінка", String.valueOf(grade), "має бути в межах 0..100");
        }
        return grade;
    }

    public static int requirePage(int page) {
        if (page < 1) {
            throw new InvalidInputException("номер сторінки", String.valueOf(page), "має бути не менше 1");
        }
        return page;
    }
}
