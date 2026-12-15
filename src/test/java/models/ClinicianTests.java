package models;

import liam.mmu.data.Context;
import liam.mmu.data.models.Clinic;
import liam.mmu.data.models.Clinician;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

public class ClinicianTests {
    @Test
    @DisplayName("Clinicians full name is displayed correctly")
    public void clinicianNameDisplayedCorrectly() {
        var clinician = new Clinician(1, 1, "Alice", "Jones");

        assertEquals("Alice Jones", clinician.getFullName());
    }

    @Test
    @DisplayName("Clinician can not be added to a clinic that does not exist")
    public void clinicianNotAddedToInexistentClinic() {
        var clinician = new Clinician(1, 99, "Alice", "Jones");

        assertThrows(IllegalArgumentException.class, () -> Context.Clinicians.add(clinician));
    }

    @Test
    @DisplayName("Can add and find a clinician when the clinic exists")
    public void canAddAndFindClinician() {
        Context.Clinics.add(new Clinic(1, "Manchester"));
        var clinician = new Clinician(1, 1, "Alice", "Jones");

        Context.Clinicians.add(clinician);

        assertSame(clinician, Context.Clinicians.findById(1));
    }

    @Test
    @DisplayName("Can not add duplicate clinician IDs")
    public void duplicateIdTest() {
        Context.Clinics.add(new Clinic(1, "Manchester"));
        var clinician = new Clinician(1, 1, "Alice", "Jones");

        Context.Clinicians.add(clinician);

        assertThrows(IllegalArgumentException.class, () -> Context.Clinicians.add(clinician));
    }

    @AfterEach
    void cleanUp() {
        for (Clinician clinician : new ArrayList<>(Context.Clinicians.getAll())) {
            Context.Clinicians.remove(clinician.get_clinicianId());
        }
        for (Clinic clinic : new ArrayList<>(Context.Clinics.getAll())) {
            Context.Clinics.remove(clinic.get_clinicId());
        }
    }
}
