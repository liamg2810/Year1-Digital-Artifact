package features.search;

import liam.mmu.data.Context;
import liam.mmu.data.models.Client;
import liam.mmu.data.models.Manager;
import liam.mmu.features.helpers.InputHelper;
import liam.mmu.features.search.ManagerSearch;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

public class ManagerSearchTests {

    private Client clientA;
    private Client clientB;
    private Manager john;
    private Manager jane;

    @BeforeEach
    void setUp() {
        clientA = new Client("Client A");
        clientB = new Client("Client B");
        Context.clients.add(clientA);
        Context.clients.add(clientB);

        john = new Manager(clientA.getClientId(), "John", "Doe");
        jane = new Manager(clientB.getClientId(), "Jane", "Smith");
        Context.managers.add(john);
        Context.managers.add(jane);
    }

    @Test
    @DisplayName("findById returns matching manager or null")
    public void findById() {
        assertSame(john, ManagerSearch.findById(john.getManagerId()));
        assertNull(ManagerSearch.findById(999));
    }

    @Test
    @DisplayName("findByName matches first, last, or full name case-insensitively")
    public void findByName() {
        assertEquals(List.of(john), ManagerSearch.findByName("john d"));
        assertEquals(List.of(jane), ManagerSearch.findByName("SMITH"));
        assertTrue(ManagerSearch.findByName("").isEmpty());
        assertTrue(ManagerSearch.findByName(null).isEmpty());
    }

    @Test
    @DisplayName("findByClientId returns managers belonging to that client")
    public void findByClientId() {
        assertEquals(List.of(john), ManagerSearch.findByClientId(clientA.getClientId()));
        assertTrue(ManagerSearch.findByClientId(999).isEmpty());
    }

    @Test
    @DisplayName("Interactive search supports searching by client ID")
    public void interactiveSearchByClientId() {
        InputHelper.setScanner(new Scanner("3\n" + clientB.getClientId() + "\n"));

        List<Manager> results = ManagerSearch.search();

        assertEquals(List.of(jane), results);
    }

    @AfterEach
    void tearDown() {
        InputHelper.resetScanner();
        Context.reset();
    }
}
