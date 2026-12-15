package models;

import liam.mmu.data.Context;
import liam.mmu.data.models.Client;
import liam.mmu.data.models.Manager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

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

    @Test
    @DisplayName("Can add and find a manager when the client exists")
    public void canAddAndFindManager() {
        Context.Clients.add(new Client(1, "Test Client"));
        var manager = new Manager(1, 1, "John", "Doe");

        Context.Managers.add(manager);

        assertSame(manager, Context.Managers.findById(1));
    }

    @Test
    @DisplayName("Can not add duplicate manager IDs")
    public void duplicateIdTest() {
        Context.Clients.add(new Client(1, "Test Client"));
        var manager = new Manager(1, 1, "John", "Doe");

        Context.Managers.add(manager);

        assertThrows(IllegalArgumentException.class, () -> Context.Managers.add(manager));
    }

    @Test
    @DisplayName("Removing a manager removes it from the set")
    public void canRemoveManager() {
        Context.Clients.add(new Client(1, "Test Client"));
        Context.Managers.add(new Manager(1, 1, "John", "Doe"));

        Context.Managers.remove(1);

        assertNull(Context.Managers.findById(1));
    }

    @Test
    @DisplayName("Finding a manager that does not exist returns null")
    public void findInexistentManager() {
        assertNull(Context.Managers.findById(99));
    }

    @AfterEach
    void cleanUp() {
        for (Manager manager : new ArrayList<>(Context.Managers.getAll())) {
            Context.Managers.remove(manager.get_managerId());
        }
        for (Client client : new ArrayList<>(Context.Clients.getAll())) {
            Context.Clients.remove(client.get_clientId());
        }
    }
}
