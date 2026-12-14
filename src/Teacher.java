public final class Teacher extends Person {
    private static final long serialVersionUID = 1L;
    private String department;

    public Teacher(String id, String name, String phone, String department) {
        super(id, name, phone);
        this.department = department;
    }

    public Teacher(Teacher other) {
        super(other);
        this.department = other.department;
    }

    public String getDepartment() { return department; }

    @Override
    public String getRole() { return "Викладач"; }

    @Override
    public String getDescription() { return "кафедра " + department; }

    @Override
    public int getMaxWeeklyHours() { return 18; } // викладацьке навантаження

    @Override
    public String toString() {
        return "Викладач: " + name + " (Кафедра: " + department + ")";
    }
}
