package features.search;

import liam.mmu.data.Context;
import liam.mmu.data.models.Clinic;
import liam.mmu.data.models.Clinician;
import liam.mmu.features.helpers.InputHelper;
import liam.mmu.features.search.ClinicianSearch;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

public class ClinicianSearchTests {

    private Clinic clinicA;
    private Clinic clinicB;
    private Clinician alice;
    private Clinician bob;

    @BeforeEach
    void setUp() {
        clinicA = new Clinic("Manchester");
        clinicB = new Clinic("London");
        Context.clinics.add(clinicA);
        Context.clinics.add(clinicB);

        alice = new Clinician(clinicA.getClinicId(), "Alice", "Jones");
        bob = new Clinician(clinicB.getClinicId(), "Bob", "Brown");
        Context.clinicians.add(alice);
        Context.clinicians.add(bob);
    }

    @Test
    @DisplayName("findById returns matching clinician or null")
    public void findById() {
        assertSame(alice, ClinicianSearch.findById(alice.getClinicianId()));
        assertNull(ClinicianSearch.findById(999));
    }

    @Test
    @DisplayName("findByName matches full name case-insensitively")
    public void findByName() {
        assertEquals(List.of(alice), ClinicianSearch.findByName("alice j"));
        assertEquals(List.of(bob), ClinicianSearch.findByName("BROWN"));
        assertTrue(ClinicianSearch.findByName(null).isEmpty());
    }

    @Test
    @DisplayName("findByClinicId returns clinicians assigned to that clinic")
    public void findByClinicId() {
        assertEquals(List.of(bob), ClinicianSearch.findByClinicId(clinicB.getClinicId()));
        assertTrue(ClinicianSearch.findByClinicId(999).isEmpty());
    }

    @Test
    @DisplayName("Interactive search supports searching by clinic ID")
    public void interactiveSearchByClinicId() {
        InputHelper.setScanner(new Scanner("3\n" + clinicA.getClinicId() + "\n"));

        List<Clinician> results = ClinicianSearch.search();

        assertEquals(List.of(alice), results);
    }

    @AfterEach
    void tearDown() {
        InputHelper.resetScanner();
        Context.reset();
    }
}
