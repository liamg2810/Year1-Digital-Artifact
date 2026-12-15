package models;

import liam.mmu.data.Context;
import liam.mmu.data.models.Clinic;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

public class ClinicTests {
    @Test
    @DisplayName("Can add and find a clinic by ID")
    public void canAddAndFindClinic() {
        var clinic = new Clinic(1, "Manchester");

        Context.Clinics.add(clinic);

        assertSame(clinic, Context.Clinics.findById(1));
    }

    @Test
    @DisplayName("Can not add duplicate clinic IDs")
    public void duplicateIdTest() {
        var clinic = new Clinic(1, "Manchester");

        Context.Clinics.add(clinic);

        assertThrows(IllegalArgumentException.class, () -> Context.Clinics.add(clinic));
    }

    @Test
    @DisplayName("Removing a clinic removes it from the set")
    public void canRemoveClinic() {
        Context.Clinics.add(new Clinic(1, "Manchester"));

        Context.Clinics.remove(1);

        assertNull(Context.Clinics.findById(1));
    }

    @AfterEach
    void cleanUp() {
        for (Clinic clinic : new ArrayList<>(Context.Clinics.getAll())) {
            Context.Clinics.remove(clinic.get_clinicId());
        }
    }
}
