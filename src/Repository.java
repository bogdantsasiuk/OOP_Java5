import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;

public class Repository<T extends Identifiable<ID>, ID> {
    private final String entityName;
    private final List<T> items;

    public Repository(String entityName, List<T> items) {
        this.entityName = entityName;
        this.items = items;
    }

    public Optional<T> findById(ID id) {
        return items.stream()
                .filter(item -> Objects.equals(item.getId(), id))
                .findFirst();
    }

    public T requireById(ID id) throws EntityNotFoundException {
        return findById(id).orElseThrow(
                () -> new EntityNotFoundException(entityName, String.valueOf(id)));
    }

    public Optional<T> findFirst(Predicate<? super T> predicate) {
        return items.stream().filter(predicate).findFirst();
    }

    public List<T> findAll() {
        return Collections.unmodifiableList(items);
    }

    public void add(T item) {
        items.add(item);
    }

    public int size() {
        return items.size();
    }
}
