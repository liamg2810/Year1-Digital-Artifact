package models;

import liam.mmu.data.Context;
import liam.mmu.data.models.Clinic;
import liam.mmu.data.models.Clinician;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ClinicTests {

    @Test
    @DisplayName("Can add and find a clinic with auto-incremented ID")
    public void canAddAndFindClinic() {
        var clinic = new Clinic("Manchester");

        Context.clinics.add(clinic);

        assertEquals(1, clinic.getClinicId());
        assertEquals("Manchester", clinic.getLocation());
        assertSame(clinic, Context.clinics.findById(1));
    }

    @Test
    @DisplayName("Rejects null or blank location on construction and update")
    public void invalidLocationRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Clinic(null));
        assertThrows(IllegalArgumentException.class, () -> new Clinic("   "));

        var clinic = new Clinic("Manchester");
        assertThrows(IllegalArgumentException.class, () -> clinic.setLocation(null));
        assertThrows(IllegalArgumentException.class, () -> clinic.setLocation(" "));

        clinic.setLocation("London");
        assertEquals("London", clinic.getLocation());
    }

    @Test
    @DisplayName("Cannot add the same already-persisted clinic twice")
    public void duplicateInstanceRejected() {
        var clinic = new Clinic("Manchester");
        Context.clinics.add(clinic);

        assertThrows(IllegalArgumentException.class, () -> Context.clinics.add(clinic));
    }

    @Test
    @DisplayName("Removing a clinic with no clinicians removes it from the set")
    public void canRemoveClinic() {
        var clinic = new Clinic("Manchester");
        Context.clinics.add(clinic);

        Context.clinics.remove(clinic.getClinicId());

        assertNull(Context.clinics.findById(clinic.getClinicId()));
    }

    @Test
    @DisplayName("Removing a clinic referenced by a clinician throws IllegalStateException")
    public void cannotRemoveClinicWithClinicians() {
        var clinic = new Clinic("Manchester");
        Context.clinics.add(clinic);
        Context.clinicians.add(new Clinician(clinic.getClinicId(), "Alice", "Jones"));

        assertThrows(IllegalStateException.class, () -> Context.clinics.remove(clinic.getClinicId()));
        assertNotNull(Context.clinics.findById(clinic.getClinicId()));
    }

    @AfterEach
    void cleanUp() {
        Context.reset();
    }
}
