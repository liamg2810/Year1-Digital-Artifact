package liam.mmu.data.sets;

import liam.mmu.data.DbSet;

import java.util.function.ObjIntConsumer;
import java.util.function.ToIntFunction;

/**
 * Shared {@link DbSet} base for entities keyed by an auto-incrementing integer ID.
 *
 * @param <T> the entity type
 */
public abstract class AutoIncrementDbSet<T> extends DbSet<T, Integer> {

    private final ToIntFunction<T> idGetter;
    private final ObjIntConsumer<T> idSetter;
    private final String entityName;
    private int nextId = 1;

    protected AutoIncrementDbSet(String entityName, ToIntFunction<T> idGetter, ObjIntConsumer<T> idSetter) {
        this.entityName = entityName;
        this.idGetter = idGetter;
        this.idSetter = idSetter;
    }

    @Override
    public T findById(Integer id) {
        if (id == null) {
            return null;
        }
        for (T entity : objects) {
            if (idGetter.applyAsInt(entity) == id) {
                return entity;
            }
        }
        return null;
    }

    @Override
    public void add(T entity) {
        if (entity == null) {
            throw new IllegalArgumentException(entityName + " must not be null");
        }
        if (idGetter.applyAsInt(entity) != 0) {
            throw new IllegalArgumentException(entityName + " ID is already assigned");
        }
        validateBeforeAdd(entity);
        idSetter.accept(entity, nextId++);
        objects.add(entity);
    }

    @Override
    public void remove(Integer id) {
        if (id == null) {
            return;
        }
        validateBeforeRemove(id);
        objects.removeIf(entity -> idGetter.applyAsInt(entity) == id);
    }

    @Override
    public void clear() {
        objects.clear();
        nextId = 1;
    }

    /**
     * Hook for subclasses to enforce foreign-key or domain invariants before adding.
     */
    protected void validateBeforeAdd(T entity) {
    }

    /**
     * Hook for subclasses to enforce referential integrity before removing.
     */
    protected void validateBeforeRemove(int id) {
    }
}
