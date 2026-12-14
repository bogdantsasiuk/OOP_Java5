public class CourseFullException extends UniversityException {
    private static final long serialVersionUID = 1L;
    private final String courseTitle;
    private final int capacity;

    public CourseFullException(String courseTitle, int capacity) {
        super("Курс «" + courseTitle + "» заповнено: немає вільних місць (максимум " + capacity + ")");
        this.courseTitle = courseTitle;
        this.capacity = capacity;
    }

    public String getCourseTitle() { return courseTitle; }
    public int getCapacity() { return capacity; }
}
