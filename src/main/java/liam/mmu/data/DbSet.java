package liam.mmu.data;

import java.util.ArrayList;
import java.util.List;

public abstract class DbSet<T, TId> {

    protected List<T> objects = new ArrayList<>();

    public abstract T findById(TId id);

    public abstract void add(T entity);

    public abstract void remove(TId id);

    public abstract List<T> getAll();

}
