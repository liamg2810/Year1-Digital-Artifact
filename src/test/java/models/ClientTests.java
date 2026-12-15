package models;

import liam.mmu.data.Context;
import liam.mmu.data.models.Client;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

public class ClientTests {
    @Test
    @DisplayName("Can not add duplicate client IDs")
    public void duplicateIdTest() {
        var client = new Client(1, "Test Client");

        Context.Clients.add(client);

        assertThrows(IllegalArgumentException.class, () -> {
            Context.Clients.add(client);
        });
    }

    @Test
    @DisplayName("Can add and find a client by ID")
    public void canAddAndFindClient() {
        var client = new Client(1, "Test Client");

        Context.Clients.add(client);

        assertSame(client, Context.Clients.findById(1));
    }

    @Test
    @DisplayName("Finding a client that does not exist returns null")
    public void findInexistentClient() {
        assertNull(Context.Clients.findById(99));
    }

    @Test
    @DisplayName("Removing a client removes it from the set")
    public void canRemoveClient() {
        Context.Clients.add(new Client(1, "Test Client"));

        Context.Clients.remove(1);

        assertNull(Context.Clients.findById(1));
        assertTrue(Context.Clients.getAll().isEmpty());
    }

    @Test
    @DisplayName("Different client IDs can both be added")
    public void multipleClientsAdded() {
        Context.Clients.add(new Client(1, "First Client"));
        Context.Clients.add(new Client(2, "Second Client"));

        assertEquals(2, Context.Clients.getAll().size());
    }

    @AfterEach
    void cleanUp() {
        for (Client client : new ArrayList<>(Context.Clients.getAll())) {
            Context.Clients.remove(client.get_clientId());
        }
    }
}
