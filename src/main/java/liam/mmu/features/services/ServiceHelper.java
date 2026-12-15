package liam.mmu.features.services;

import liam.mmu.data.DbSet;

import java.util.function.Supplier;

/**
 * Shared entity lookup and interactive error-handling helpers for service classes.
 */
final class ServiceHelper {

    private ServiceHelper() {
    }

    static <T> T requireFound(DbSet<T, Integer> set, int id, String entityName) {
        T entity = set.findById(id);
        if (entity == null) {
            throw new IllegalArgumentException(entityName + " ID not found: " + id);
        }
        return entity;
    }

    static <T> T executeInteractive(Supplier<T> action) {
        try {
            T result = action.get();
            System.out.println("Success: " + result);
            return result;
        } catch (IllegalArgumentException | IllegalStateException ex) {
            System.out.println("Error: " + ex.getMessage());
            return null;
        }
    }
}
