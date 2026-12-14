public class InvalidInputException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    private final String fieldName;
    private final String rejectedValue;

    public InvalidInputException(String fieldName, String rejectedValue, String reason) {
        super("Некоректне значення поля «" + fieldName + "»: " + rejectedValue + " — " + reason);
        this.fieldName = fieldName;
        this.rejectedValue = rejectedValue;
    }

    public String getFieldName() { return fieldName; }
    public String getRejectedValue() { return rejectedValue; }
}
