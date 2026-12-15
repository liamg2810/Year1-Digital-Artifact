package models;

import liam.mmu.data.Context;
import liam.mmu.data.models.Appointment;
import liam.mmu.data.models.Client;
import liam.mmu.data.models.Clinic;
import liam.mmu.data.models.Clinician;
import liam.mmu.data.models.Manager;
import liam.mmu.data.models.Patient;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

public class PatientTests {
    private int managerId;

    @BeforeEach
    void setUp() {
        var client = new Client("Test Client");
        Context.clients.add(client);
        var manager = new Manager(client.getClientId(), "John", "Doe");
        Context.managers.add(manager);
        managerId = manager.getManagerId();
    }

    @Test
    @DisplayName("Patient full name and fields are stored correctly")
    public void patientNameDisplayedCorrectly() {
        var patient = new Patient(managerId, "Jane", "Smith");

        assertEquals("Jane Smith", patient.getFullName());
        assertEquals("Jane", patient.getFirstName());
        assertEquals("Smith", patient.getLastName());
        assertEquals(managerId, patient.getManagerId());
    }

    @Test
    @DisplayName("Rejects null or blank names on construction and update")
    public void invalidNamesRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Patient(managerId, null, "Smith"));
        assertThrows(IllegalArgumentException.class, () -> new Patient(managerId, "  ", "Smith"));
        assertThrows(IllegalArgumentException.class, () -> new Patient(managerId, "Jane", null));
        assertThrows(IllegalArgumentException.class, () -> new Patient(managerId, "Jane", "  "));

        var patient = new Patient(managerId, "Jane", "Smith");
        assertThrows(IllegalArgumentException.class, () -> patient.setFirstName(" "));
        assertThrows(IllegalArgumentException.class, () -> patient.setLastName(null));

        patient.setFirstName("Janet");
        patient.setLastName("Jones");
        assertEquals("Janet Jones", patient.getFullName());
    }

    @Test
    @DisplayName("Patient cannot be added to a manager that does not exist")
    public void patientNotAddedToInexistentManager() {
        var patient = new Patient(999, "Jane", "Smith");

        assertThrows(IllegalArgumentException.class, () -> Context.patients.add(patient));
    }

    @Test
    @DisplayName("Can add and find a patient with auto-incremented ID when manager exists")
    public void canAddAndFindPatient() {
        var patient = new Patient(managerId, "Jane", "Smith");

        Context.patients.add(patient);

        assertEquals(1, patient.getPatientId());
        assertSame(patient, Context.patients.findById(1));
    }

    @Test
    @DisplayName("Cannot add the same already-persisted patient twice")
    public void duplicateInstanceRejected() {
        var patient = new Patient(managerId, "Jane", "Smith");
        Context.patients.add(patient);

        assertThrows(IllegalArgumentException.class, () -> Context.patients.add(patient));
    }

    @Test
    @DisplayName("Removing a patient with no appointments removes it from the set")
    public void canRemovePatient() {
        var patient = new Patient(managerId, "Jane", "Smith");
        Context.patients.add(patient);

        Context.patients.remove(patient.getPatientId());

        assertNull(Context.patients.findById(patient.getPatientId()));
    }

    @Test
    @DisplayName("Removing a patient referenced by an appointment throws IllegalStateException")
    public void cannotRemovePatientWithAppointments() {
        var clinic = new Clinic("Manchester");
        Context.clinics.add(clinic);
        var clinician = new Clinician(clinic.getClinicId(), "Alice", "Jones");
        Context.clinicians.add(clinician);
        var patient = new Patient(managerId, "Jane", "Smith");
        Context.patients.add(patient);
        Context.appointments.add(new Appointment(
                clinician.getClinicianId(),
                new Date(1_700_000_000_000L),
                patient.getPatientId(),
                Duration.ofMinutes(30)
        ));

        assertThrows(IllegalStateException.class, () -> Context.patients.remove(patient.getPatientId()));
        assertNotNull(Context.patients.findById(patient.getPatientId()));
    }

    @AfterEach
    void cleanUp() {
        Context.reset();
    }
}
