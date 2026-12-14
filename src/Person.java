import java.io.Serializable;
import java.util.Objects;

public abstract sealed class Person implements Serializable, Identifiable<String> permits Student, Teacher {
    private static final long serialVersionUID = 1L;
    protected String id;
    protected String name;
    protected String phone;

    public Person(String id, String name, String phone) {
        this.id = id;
        this.name = name;
        this.phone = phone;
    }

    protected Person(Person other) {
        this.id = other.id;
        this.name = other.name;
        this.phone = other.phone;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getPhone() { return phone; }

    public abstract String getRole();
    public abstract String getDescription();
    public abstract int getMaxWeeklyHours();

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Person person = (Person) o;
        return Objects.equals(id, person.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
