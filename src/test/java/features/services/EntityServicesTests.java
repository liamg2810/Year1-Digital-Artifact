package features.services;

import liam.mmu.data.Context;
import liam.mmu.data.models.Client;
import liam.mmu.data.models.Clinic;
import liam.mmu.data.models.Clinician;
import liam.mmu.data.models.Manager;
import liam.mmu.data.models.Patient;
import liam.mmu.features.helpers.InputHelper;
import liam.mmu.features.services.ClientService;
import liam.mmu.features.services.ClinicService;
import liam.mmu.features.services.ClinicianService;
import liam.mmu.features.services.ManagerService;
import liam.mmu.features.services.PatientService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

public class EntityServicesTests {

    @Test
    @DisplayName("ClientService creates and updates clients")
    public void clientCreateAndUpdate() {
        Client client = ClientService.create("Acme Corp");

        assertEquals(1, client.getClientId());
        assertEquals("Acme Corp", client.getCompanyName());

        ClientService.update(client.getClientId(), "Acme Health");
        assertEquals("Acme Health", client.getCompanyName());

        assertThrows(IllegalArgumentException.class, () -> ClientService.update(999, "Missing"));
        assertThrows(IllegalArgumentException.class, () -> ClientService.update(client.getClientId(), "  "));
        assertEquals("Acme Health", client.getCompanyName());
    }

    @Test
    @DisplayName("ManagerService creates and updates managers atomically")
    public void managerCreateAndUpdate() {
        Client c1 = ClientService.create("Client One");
        Client c2 = ClientService.create("Client Two");
        Manager manager = ManagerService.create(c1.getClientId(), "John", "Doe");

        assertEquals(1, manager.getManagerId());

        ManagerService.update(manager.getManagerId(), c2.getClientId(), "Jane", "Roe");
        assertEquals(c2.getClientId(), manager.getClientId());
        assertEquals("Jane Roe", manager.getFullName());

        // Failed update (missing client) must not partially mutate manager fields
        assertThrows(IllegalArgumentException.class,
                () -> ManagerService.update(manager.getManagerId(), 999, "Bad", "Update"));
        assertEquals(c2.getClientId(), manager.getClientId());
        assertEquals("Jane Roe", manager.getFullName());
    }

    @Test
    @DisplayName("PatientService creates and updates patients atomically")
    public void patientCreateAndUpdate() {
        Client client = ClientService.create("Client One");
        Manager m1 = ManagerService.create(client.getClientId(), "John", "Doe");
        Manager m2 = ManagerService.create(client.getClientId(), "Mary", "Roe");
        Patient patient = PatientService.create(m1.getManagerId(), "Alice", "Brown");

        assertEquals(1, patient.getPatientId());

        PatientService.update(patient.getPatientId(), m2.getManagerId(), "Alicia", "Smith");
        assertEquals(m2.getManagerId(), patient.getManagerId());
        assertEquals("Alicia Smith", patient.getFullName());

        assertThrows(IllegalArgumentException.class,
                () -> PatientService.update(patient.getPatientId(), 999, "Bad", "Update"));
        assertEquals(m2.getManagerId(), patient.getManagerId());
        assertEquals("Alicia Smith", patient.getFullName());
    }

    @Test
    @DisplayName("ClinicService creates and updates clinics")
    public void clinicCreateAndUpdate() {
        Clinic clinic = ClinicService.create("Manchester");

        assertEquals(1, clinic.getClinicId());

        ClinicService.update(clinic.getClinicId(), "London");
        assertEquals("London", clinic.getLocation());

        assertThrows(IllegalArgumentException.class, () -> ClinicService.update(999, "Leeds"));
    }

    @Test
    @DisplayName("ClinicianService creates and updates clinicians atomically")
    public void clinicianCreateAndUpdate() {
        Clinic clinic1 = ClinicService.create("Manchester");
        Clinic clinic2 = ClinicService.create("London");
        Clinician clinician = ClinicianService.create(clinic1.getClinicId(), "Alice", "Jones");

        assertEquals(1, clinician.getClinicianId());

        ClinicianService.update(clinician.getClinicianId(), clinic2.getClinicId(), "Bob", "Brown");
        assertEquals(clinic2.getClinicId(), clinician.getClinicId());
        assertEquals("Bob Brown", clinician.getFullName());

        assertThrows(IllegalArgumentException.class,
                () -> ClinicianService.update(clinician.getClinicianId(), 999, "Bad", "Clinician"));
        assertEquals(clinic2.getClinicId(), clinician.getClinicId());
        assertEquals("Bob Brown", clinician.getFullName());
    }

    @Test
    @DisplayName("Interactive create and update flows persist entities via InputHelper")
    public void interactiveCreateAndUpdate() {
        InputHelper.setScanner(new Scanner("North Care\n"));
        Client created = ClientService.createInteractive();
        assertNotNull(created);
        assertEquals("North Care", created.getCompanyName());

        InputHelper.setScanner(new Scanner(created.getClientId() + "\nSouth Care\n"));
        Client updated = ClientService.updateInteractive();
        assertNotNull(updated);
        assertEquals("South Care", updated.getCompanyName());
    }

    @Test
    @DisplayName("TC-009: PatientService.createInteractive prompts re-entry when manager ID does not exist")
    public void interactivePatientCreationRetriesInvalidManagerId() {
        Client client = ClientService.create("Acme");
        Manager manager = ManagerService.create(client.getClientId(), "John", "Doe");

        InputHelper.setScanner(new Scanner(
                "999\n" +
                manager.getManagerId() + "\n" +
                "Jane\n" +
                "Smith\n"));

        Patient created = PatientService.createInteractive();

        assertNotNull(created);
        assertEquals(manager.getManagerId(), created.getManagerId());
        assertEquals("Jane Smith", created.getFullName());
        assertEquals(1, Context.patients.getAll().size());
    }

    @Test
    @DisplayName("TC-009: PatientService.createInteractive allows cancelling with 0 when manager ID is invalid")
    public void interactivePatientCreationAllowsCancelWithZero() {
        InputHelper.setScanner(new Scanner("999\n0\n"));

        Patient created = PatientService.createInteractive();

        assertNull(created);
        assertTrue(Context.patients.getAll().isEmpty());
    }

    @AfterEach
    void tearDown() {
        InputHelper.resetScanner();
        Context.reset();
    }
}
