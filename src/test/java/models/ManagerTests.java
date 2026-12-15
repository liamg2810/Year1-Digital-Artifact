package models;

import liam.mmu.data.Context;
import liam.mmu.data.models.Manager;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class ManagerTests {
    @Test
    @DisplayName("Managers full name is displayed correctly")
    public void managerNameDisplayedCorrectly() {
        var manager = new Manager(1, 123, "John", "Doe");

        assertEquals("John Doe", manager.getFullName());
    }

    @Test
    @DisplayName("Manager can not be added to client that does not exist")
    public void managerNotAddedToInexistentClient() {
        var manager = new Manager(1, 123, "John", "Doe");

        assertThrows(IllegalArgumentException.class, () -> {
            Context.Managers.add(manager);
        });
    }

    @AfterAll
    static void cleanUp() {
        var managers = new ArrayList<>(Context.Managers.getAll());

        for (Manager manager : managers) {
            Context.Managers.remove(manager.get_managerId());
        }
    }
}
