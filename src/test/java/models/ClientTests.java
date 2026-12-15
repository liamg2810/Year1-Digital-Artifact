package models;

import liam.mmu.data.Context;
import liam.mmu.data.models.Client;
import liam.mmu.data.models.Manager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ClientTests {

    @Test
    @DisplayName("Can add and find a client with auto-incremented ID")
    public void canAddAndFindClient() {
        var client = new Client("Test Client");

        Context.clients.add(client);

        assertEquals(1, client.getClientId());
        assertEquals("Test Client", client.getCompanyName());
        assertSame(client, Context.clients.findById(1));
    }

    @Test
    @DisplayName("Adding multiple clients auto-increments IDs monotonically even after removal")
    public void autoIncrementIdsAreMonotonic() {
        var first = new Client("First Client");
        var second = new Client("Second Client");
        Context.clients.add(first);
        Context.clients.add(second);

        Context.clients.remove(second.getClientId());

        var third = new Client("Third Client");
        Context.clients.add(third);

        assertEquals(1, first.getClientId());
        assertEquals(2, second.getClientId());
        assertEquals(3, third.getClientId());
        assertEquals(2, Context.clients.getAll().size());
    }

    @Test
    @DisplayName("Cannot add the same already-persisted client instance twice")
    public void duplicateInstanceRejected() {
        var client = new Client("Test Client");
        Context.clients.add(client);

        assertThrows(IllegalArgumentException.class, () -> Context.clients.add(client));
    }

    @Test
    @DisplayName("Cannot add null client")
    public void nullClientRejected() {
        assertThrows(IllegalArgumentException.class, () -> Context.clients.add(null));
    }

    @Test
    @DisplayName("Rejects null or blank company name on construction and update")
    public void invalidCompanyNameRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Client(null));
        assertThrows(IllegalArgumentException.class, () -> new Client("   "));

        var client = new Client("Valid Co");
        assertThrows(IllegalArgumentException.class, () -> client.setCompanyName(null));
        assertThrows(IllegalArgumentException.class, () -> client.setCompanyName("  "));

        client.setCompanyName("Updated Co");
        assertEquals("Updated Co", client.getCompanyName());
    }

    @Test
    @DisplayName("Finding a client that does not exist returns null")
    public void findInexistentClient() {
        assertNull(Context.clients.findById(99));
    }

    @Test
    @DisplayName("Removing a client with no managers removes it from the set")
    public void canRemoveClient() {
        var client = new Client("Test Client");
        Context.clients.add(client);

        Context.clients.remove(client.getClientId());

        assertNull(Context.clients.findById(client.getClientId()));
        assertTrue(Context.clients.getAll().isEmpty());
    }

    @Test
    @DisplayName("Removing a client referenced by a manager throws IllegalStateException")
    public void cannotRemoveClientWithManagers() {
        var client = new Client("Test Client");
        Context.clients.add(client);
        Context.managers.add(new Manager(client.getClientId(), "John", "Doe"));

        assertThrows(IllegalStateException.class, () -> Context.clients.remove(client.getClientId()));
        assertNotNull(Context.clients.findById(client.getClientId()));
    }

    @AfterEach
    void cleanUp() {
        Context.reset();
    }
}
