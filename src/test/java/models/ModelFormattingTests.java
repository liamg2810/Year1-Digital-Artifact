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
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

public class ModelFormattingTests {

    @Test
    @DisplayName("Entities format cleanly with human-readable details and parent names")
    public void cleanConsoleFormattingForAllEntities() {
        var client = new Client("Acme Health");
        Context.clients.add(client);
        var manager = new Manager(client.getClientId(), "John", "Doe");
        Context.managers.add(manager);
        var patient = new Patient(manager.getManagerId(), "Jane", "Smith");
        Context.patients.add(patient);
        var clinic = new Clinic("Manchester");
        Context.clinics.add(clinic);
        var clinician = new Clinician(clinic.getClinicId(), "Alice", "Jones");
        Context.clinicians.add(clinician);

        Date date = Date.from(LocalDateTime.of(2026, 12, 21, 10, 30)
                .atZone(ZoneId.systemDefault())
                .toInstant());
        var appointment = new Appointment(clinician.getClinicianId(), date, patient.getPatientId(), Duration.ofMinutes(45));
        Context.appointments.add(appointment);

        assertEquals("Client #1 | Acme Health", client.toString());
        assertEquals("Manager #1 | John Doe | Client: Acme Health (ID: 1)", manager.toString());
        assertEquals("Patient #1 | Jane Smith | Manager: John Doe (ID: 1)", patient.toString());
        assertEquals("Clinic #1 | Manchester", clinic.toString());
        assertEquals("Clinician #1 | Alice Jones | Clinic: Manchester (ID: 1)", clinician.toString());
        assertEquals(
                "Appointment #1 | 2026-12-21 10:30 (45 mins) | Status: SCHEDULED | Clinician: Alice Jones (ID: 1) | Patient: Jane Smith (ID: 1)",
                appointment.toString()
        );
    }

    @AfterEach
    void tearDown() {
        Context.reset();
    }
}
