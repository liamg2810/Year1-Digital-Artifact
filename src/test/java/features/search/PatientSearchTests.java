package features.search;

import liam.mmu.data.Context;
import liam.mmu.data.models.Client;
import liam.mmu.data.models.Manager;
import liam.mmu.data.models.Patient;
import liam.mmu.features.helpers.InputHelper;
import liam.mmu.features.search.PatientSearch;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

public class PatientSearchTests {

    private Manager managerA;
    private Manager managerB;
    private Patient alice;
    private Patient bob;

    @BeforeEach
    void setUp() {
        var client = new Client("Acme");
        Context.clients.add(client);
        managerA = new Manager(client.getClientId(), "John", "Doe");
        managerB = new Manager(client.getClientId(), "Mary", "Roe");
        Context.managers.add(managerA);
        Context.managers.add(managerB);

        alice = new Patient(managerA.getManagerId(), "Alice", "Brown");
        bob = new Patient(managerB.getManagerId(), "Bob", "Taylor");
        Context.patients.add(alice);
        Context.patients.add(bob);
    }

    @Test
    @DisplayName("findById returns matching patient or null")
    public void findById() {
        assertSame(alice, PatientSearch.findById(alice.getPatientId()));
        assertNull(PatientSearch.findById(999));
    }

    @Test
    @DisplayName("findByName matches full name case-insensitively")
    public void findByName() {
        assertEquals(List.of(alice), PatientSearch.findByName("alice b"));
        assertEquals(List.of(bob), PatientSearch.findByName("TAYLOR"));
        assertTrue(PatientSearch.findByName(null).isEmpty());
    }

    @Test
    @DisplayName("findByManagerId returns patients assigned to that manager")
    public void findByManagerId() {
        assertEquals(List.of(bob), PatientSearch.findByManagerId(managerB.getManagerId()));
        assertTrue(PatientSearch.findByManagerId(999).isEmpty());
    }

    @Test
    @DisplayName("Interactive search supports searching by name")
    public void interactiveSearchByName() {
        InputHelper.setScanner(new Scanner("2\nalice\n"));

        List<Patient> results = PatientSearch.search();

        assertEquals(List.of(alice), results);
    }

    @AfterEach
    void tearDown() {
        InputHelper.resetScanner();
        Context.reset();
    }
}
