package models;

import liam.mmu.data.Context;
import liam.mmu.data.models.Appointment;
import liam.mmu.data.models.Client;
import liam.mmu.data.models.Clinic;
import liam.mmu.data.models.Clinician;
import liam.mmu.data.models.Manager;
import liam.mmu.data.models.Patient;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

public class ClinicianTests {

    @Test
    @DisplayName("Clinician full name and fields are stored correctly")
    public void clinicianNameDisplayedCorrectly() {
        var clinician = new Clinician(1, "Alice", "Jones");

        assertEquals("Alice Jones", clinician.getFullName());
        assertEquals("Alice", clinician.getFirstName());
        assertEquals("Jones", clinician.getLastName());
        assertEquals(1, clinician.getClinicId());
    }

    @Test
    @DisplayName("Rejects null or blank names on construction and update")
    public void invalidNamesRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Clinician(1, null, "Jones"));
        assertThrows(IllegalArgumentException.class, () -> new Clinician(1, "  ", "Jones"));
        assertThrows(IllegalArgumentException.class, () -> new Clinician(1, "Alice", null));
        assertThrows(IllegalArgumentException.class, () -> new Clinician(1, "Alice", " "));

        var clinician = new Clinician(1, "Alice", "Jones");
        assertThrows(IllegalArgumentException.class, () -> clinician.setFirstName(" "));
        assertThrows(IllegalArgumentException.class, () -> clinician.setLastName(null));

        clinician.setFirstName("Alicia");
        clinician.setLastName("Brown");
        assertEquals("Alicia Brown", clinician.getFullName());
    }

    @Test
    @DisplayName("Clinician cannot be added to a clinic that does not exist")
    public void clinicianNotAddedToInexistentClinic() {
        var clinician = new Clinician(99, "Alice", "Jones");

        assertThrows(IllegalArgumentException.class, () -> Context.clinicians.add(clinician));
    }

    @Test
    @DisplayName("Can add and find a clinician with auto-incremented ID when the clinic exists")
    public void canAddAndFindClinician() {
        var clinic = new Clinic("Manchester");
        Context.clinics.add(clinic);
        var clinician = new Clinician(clinic.getClinicId(), "Alice", "Jones");

        Context.clinicians.add(clinician);

        assertEquals(1, clinician.getClinicianId());
        assertSame(clinician, Context.clinicians.findById(1));
    }

    @Test
    @DisplayName("Cannot add the same already-persisted clinician twice")
    public void duplicateInstanceRejected() {
        var clinic = new Clinic("Manchester");
        Context.clinics.add(clinic);
        var clinician = new Clinician(clinic.getClinicId(), "Alice", "Jones");

        Context.clinicians.add(clinician);

        assertThrows(IllegalArgumentException.class, () -> Context.clinicians.add(clinician));
    }

    @Test
    @DisplayName("Removing a clinician with no appointments removes it from the set")
    public void canRemoveClinician() {
        var clinic = new Clinic("Manchester");
        Context.clinics.add(clinic);
        var clinician = new Clinician(clinic.getClinicId(), "Alice", "Jones");
        Context.clinicians.add(clinician);

        Context.clinicians.remove(clinician.getClinicianId());

        assertNull(Context.clinicians.findById(clinician.getClinicianId()));
    }

    @Test
    @DisplayName("Removing a clinician referenced by an appointment throws IllegalStateException")
    public void cannotRemoveClinicianWithAppointments() {
        var client = new Client("Test Client");
        Context.clients.add(client);
        var manager = new Manager(client.getClientId(), "John", "Doe");
        Context.managers.add(manager);
        var patient = new Patient(manager.getManagerId(), "Jane", "Smith");
        Context.patients.add(patient);
        var clinic = new Clinic("Manchester");
        Context.clinics.add(clinic);
        var clinician = new Clinician(clinic.getClinicId(), "Alice", "Jones");
        Context.clinicians.add(clinician);
        Context.appointments.add(new Appointment(
                clinician.getClinicianId(),
                new Date(1_700_000_000_000L),
                patient.getPatientId(),
                Duration.ofMinutes(30)
        ));

        assertThrows(IllegalStateException.class, () -> Context.clinicians.remove(clinician.getClinicianId()));
        assertNotNull(Context.clinicians.findById(clinician.getClinicianId()));
    }

    @AfterEach
    void cleanUp() {
        Context.reset();
    }
}
