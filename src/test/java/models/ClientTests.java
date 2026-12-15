package models;

import liam.mmu.data.Context;
import liam.mmu.data.models.Client;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertThrows;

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

    @AfterAll
    static void cleanUp() {
        var clients = new ArrayList<>(Context.Clients.getAll());

        for (Client client : clients) {
            Context.Clients.remove(client.get_clientId());
        }
    }
}
