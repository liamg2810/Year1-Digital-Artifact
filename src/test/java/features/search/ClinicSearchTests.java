package features.search;

import liam.mmu.data.Context;
import liam.mmu.data.models.Clinic;
import liam.mmu.features.helpers.InputHelper;
import liam.mmu.features.search.ClinicSearch;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

public class ClinicSearchTests {

    private Clinic manchester;
    private Clinic london;

    @BeforeEach
    void setUp() {
        manchester = new Clinic("Manchester Central");
        london = new Clinic("London Bridge");
        Context.clinics.add(manchester);
        Context.clinics.add(london);
    }

    @Test
    @DisplayName("findById returns matching clinic or null")
    public void findById() {
        assertSame(manchester, ClinicSearch.findById(manchester.getClinicId()));
        assertNull(ClinicSearch.findById(999));
    }

    @Test
    @DisplayName("findByLocation matches location case-insensitively")
    public void findByLocation() {
        assertEquals(List.of(manchester), ClinicSearch.findByLocation("manchester"));
        assertEquals(List.of(london), ClinicSearch.findByLocation("BRIDGE"));
        assertTrue(ClinicSearch.findByLocation("").isEmpty());
        assertTrue(ClinicSearch.findByLocation(null).isEmpty());
    }

    @Test
    @DisplayName("Interactive search supports searching by location")
    public void interactiveSearchByLocation() {
        InputHelper.setScanner(new Scanner("2\nlondon\n"));

        List<Clinic> results = ClinicSearch.search();

        assertEquals(List.of(london), results);
    }

    @AfterEach
    void tearDown() {
        InputHelper.resetScanner();
        Context.reset();
    }
}
