package models;

import liam.mmu.data.Context;
import liam.mmu.data.models.Client;
import liam.mmu.data.models.Manager;
import liam.mmu.data.models.Patient;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ManagerTests {

    @Test
    @DisplayName("Manager full name and fields are stored correctly")
    public void managerNameDisplayedCorrectly() {
        var manager = new Manager(1, "John", "Doe");

        assertEquals("John Doe", manager.getFullName());
        assertEquals("John", manager.getFirstName());
        assertEquals("Doe", manager.getLastName());
        assertEquals(1, manager.getClientId());
    }

    @Test
    @DisplayName("Rejects null or blank names on construction and update")
    public void invalidNamesRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Manager(1, null, "Doe"));
        assertThrows(IllegalArgumentException.class, () -> new Manager(1, "   ", "Doe"));
        assertThrows(IllegalArgumentException.class, () -> new Manager(1, "John", null));
        assertThrows(IllegalArgumentException.class, () -> new Manager(1, "John", "  "));

        var manager = new Manager(1, "John", "Doe");
        assertThrows(IllegalArgumentException.class, () -> manager.setFirstName(""));
        assertThrows(IllegalArgumentException.class, () -> manager.setLastName(" "));

        manager.setFirstName("Jane");
        manager.setLastName("Roe");
        assertEquals("Jane Roe", manager.getFullName());
    }

    @Test
    @DisplayName("Manager cannot be added to a client that does not exist")
    public void managerNotAddedToInexistentClient() {
        var manager = new Manager(123, "John", "Doe");

        assertThrows(IllegalArgumentException.class, () -> Context.managers.add(manager));
    }

    @Test
    @DisplayName("Can add and find a manager with auto-incremented ID when the client exists")
    public void canAddAndFindManager() {
        var client = new Client("Test Client");
        Context.clients.add(client);
        var manager = new Manager(client.getClientId(), "John", "Doe");

        Context.managers.add(manager);

        assertEquals(1, manager.getManagerId());
        assertSame(manager, Context.managers.findById(1));
    }

    @Test
    @DisplayName("Cannot add the same already-persisted manager twice")
    public void duplicateInstanceRejected() {
        var client = new Client("Test Client");
        Context.clients.add(client);
        var manager = new Manager(client.getClientId(), "John", "Doe");

        Context.managers.add(manager);

        assertThrows(IllegalArgumentException.class, () -> Context.managers.add(manager));
    }

    @Test
    @DisplayName("Removing a manager with no patients removes it from the set")
    public void canRemoveManager() {
        var client = new Client("Test Client");
        Context.clients.add(client);
        var manager = new Manager(client.getClientId(), "John", "Doe");
        Context.managers.add(manager);

        Context.managers.remove(manager.getManagerId());

        assertNull(Context.managers.findById(manager.getManagerId()));
    }

    @Test
    @DisplayName("Removing a manager referenced by a patient throws IllegalStateException")
    public void cannotRemoveManagerWithPatients() {
        var client = new Client("Test Client");
        Context.clients.add(client);
        var manager = new Manager(client.getClientId(), "John", "Doe");
        Context.managers.add(manager);
        Context.patients.add(new Patient(manager.getManagerId(), "Jane", "Smith"));

        assertThrows(IllegalStateException.class, () -> Context.managers.remove(manager.getManagerId()));
        assertNotNull(Context.managers.findById(manager.getManagerId()));
    }

    @Test
    @DisplayName("Finding a manager that does not exist returns null")
    public void findInexistentManager() {
        assertNull(Context.managers.findById(99));
    }

    @AfterEach
    void cleanUp() {
        Context.reset();
    }
}
