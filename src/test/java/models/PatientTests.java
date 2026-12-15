package models;

import liam.mmu.data.Context;
import liam.mmu.data.models.Patient;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

public class PatientTests {
    @Test
    @DisplayName("Patients full name is displayed correctly")
    public void patientNameDisplayedCorrectly() {
        var patient = new Patient(1, 1, "Jane", "Smith");

        assertEquals("Jane Smith", patient.getFullName());
    }

    @Test
    @DisplayName("Can add and find a patient by ID")
    public void canAddAndFindPatient() {
        var patient = new Patient(1, 1, "Jane", "Smith");

        Context.Patients.add(patient);

        assertSame(patient, Context.Patients.findById(1));
    }

    @Test
    @DisplayName("Can not add duplicate patient IDs")
    public void duplicateIdTest() {
        var patient = new Patient(1, 1, "Jane", "Smith");

        Context.Patients.add(patient);

        assertThrows(IllegalArgumentException.class, () -> Context.Patients.add(patient));
    }

    @Test
    @DisplayName("Removing a patient removes it from the set")
    public void canRemovePatient() {
        Context.Patients.add(new Patient(1, 1, "Jane", "Smith"));

        Context.Patients.remove(1);

        assertNull(Context.Patients.findById(1));
    }

    @AfterEach
    void cleanUp() {
        for (Patient patient : new ArrayList<>(Context.Patients.getAll())) {
            Context.Patients.remove(patient.get_patientId());
        }
    }
}
