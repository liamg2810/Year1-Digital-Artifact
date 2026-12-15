package features.search;

import liam.mmu.data.Context;
import liam.mmu.data.models.Client;
import liam.mmu.features.helpers.InputHelper;
import liam.mmu.features.search.ClientSearch;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

public class ClientSearchTests {

    private Client acme;
    private Client beta;

    @BeforeEach
    void setUp() {
        acme = new Client("Acme Health Ltd");
        beta = new Client("Beta Care Group");
        Context.clients.add(acme);
        Context.clients.add(beta);
    }

    @Test
    @DisplayName("findById returns matching client or null")
    public void findById() {
        assertSame(acme, ClientSearch.findById(acme.getClientId()));
        assertNull(ClientSearch.findById(999));
    }

    @Test
    @DisplayName("findByCompanyName performs case-insensitive partial matching")
    public void findByCompanyName() {
        List<Client> matches = ClientSearch.findByCompanyName("health");

        assertEquals(List.of(acme), matches);
        assertEquals(2, ClientSearch.findByCompanyName("a").size());
        assertTrue(ClientSearch.findByCompanyName("   ").isEmpty());
        assertTrue(ClientSearch.findByCompanyName(null).isEmpty());
    }

    @Test
    @DisplayName("Interactive search supports searching by company name")
    public void interactiveSearchByCompanyName() {
        InputHelper.setScanner(new Scanner("2\nbeta\n"));

        List<Client> results = ClientSearch.search();

        assertEquals(List.of(beta), results);
    }

    @Test
    @DisplayName("Interactive search returns empty list when choosing Back")
    public void interactiveSearchBack() {
        InputHelper.setScanner(new Scanner("0\n"));

        List<Client> results = ClientSearch.search();

        assertTrue(results.isEmpty());
    }

    @AfterEach
    void tearDown() {
        InputHelper.resetScanner();
        Context.reset();
    }
}
