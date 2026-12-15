package liam.mmu.data;

import java.util.ArrayList;
import java.util.List;

/**
 * Base in-memory collection abstraction for domain entities.
 *
 * @param <T>   the entity type
 * @param <TId> the identifier type
 */
public abstract class DbSet<T, TId> {

    protected final List<T> objects = new ArrayList<>();

    public abstract T findById(TId id);

    public abstract void add(T entity);

    public abstract void remove(TId id);

    public List<T> getAll() {
        return List.copyOf(objects);
    }

    public abstract void clear();
}
