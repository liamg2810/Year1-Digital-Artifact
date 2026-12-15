package liam.mmu.features.services;

import liam.mmu.data.DbSet;
import liam.mmu.features.helpers.InputHelper;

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

    /**
     * Prompts for an entity ID until an existing entity is found or {@code 0} is entered to cancel.
     *
     * @return the matching entity, or {@code null} if cancelled
     */
    static <T> T promptExistingEntity(DbSet<T, Integer> set, String label) {
        System.out.println("Enter " + label + " (or 0 to cancel):");
        while (true) {
            int id = InputHelper.readInt();
            if (id == 0) {
                System.out.println("Cancelled.");
                return null;
            }
            T entity = set.findById(id);
            if (entity != null) {
                return entity;
            }
            System.out.println(label + " not found (ID: " + id + "). Please enter a valid ID or 0 to cancel:");
        }
    }

    static <T> T executeInteractive(Supplier<T> action) {
        try {
            T result = action.get();
            if (result != null) {
                System.out.println("Success: " + result);
            }
            return result;
        } catch (IllegalArgumentException | IllegalStateException ex) {
            System.out.println("Could not complete action: " + ex.getMessage());
            return null;
        }
    }
}
