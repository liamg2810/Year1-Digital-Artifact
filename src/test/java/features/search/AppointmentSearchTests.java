package features.search;

import liam.mmu.data.Context;
import liam.mmu.data.models.Appointment;
import liam.mmu.data.models.Client;
import liam.mmu.data.models.Clinic;
import liam.mmu.data.models.Clinician;
import liam.mmu.data.models.Manager;
import liam.mmu.data.models.Patient;
import liam.mmu.features.helpers.InputHelper;
import liam.mmu.features.search.AppointmentSearch;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

public class AppointmentSearchTests {

    private Clinician clinicianA;
    private Clinician clinicianB;
    private Patient patientA;
    private Patient patientB;
    private Appointment apptDay1;
    private Appointment apptDay2;

    @BeforeEach
    void setUp() {
        var client = new Client("Acme");
        Context.clients.add(client);
        var manager = new Manager(client.getClientId(), "John", "Doe");
        Context.managers.add(manager);
        patientA = new Patient(manager.getManagerId(), "Jane", "Smith");
        patientB = new Patient(manager.getManagerId(), "Sam", "Lee");
        Context.patients.add(patientA);
        Context.patients.add(patientB);

        var clinic = new Clinic("Manchester");
        Context.clinics.add(clinic);
        clinicianA = new Clinician(clinic.getClinicId(), "Alice", "Jones");
        clinicianB = new Clinician(clinic.getClinicId(), "Bob", "Brown");
        Context.clinicians.add(clinicianA);
        Context.clinicians.add(clinicianB);

        Date day1 = Date.from(LocalDate.of(2026, 12, 15).atTime(10, 0).atZone(ZoneId.systemDefault()).toInstant());
        Date day2 = Date.from(LocalDate.of(2026, 12, 16).atTime(14, 0).atZone(ZoneId.systemDefault()).toInstant());

        apptDay1 = new Appointment(clinicianA.getClinicianId(), day1, patientA.getPatientId(), Duration.ofMinutes(30));
        apptDay2 = new Appointment(clinicianB.getClinicianId(), day2, patientB.getPatientId(), Duration.ofMinutes(45));
        Context.appointments.add(apptDay1);
        Context.appointments.add(apptDay2);
    }

    @Test
    @DisplayName("findById returns matching appointment or null")
    public void findById() {
        assertSame(apptDay1, AppointmentSearch.findById(apptDay1.getAppointmentId()));
        assertNull(AppointmentSearch.findById(999));
    }

    @Test
    @DisplayName("findByClinicianId returns appointments for that clinician")
    public void findByClinicianId() {
        assertEquals(List.of(apptDay1), AppointmentSearch.findByClinicianId(clinicianA.getClinicianId()));
        assertTrue(AppointmentSearch.findByClinicianId(999).isEmpty());
    }

    @Test
    @DisplayName("findByPatientId returns appointments for that patient")
    public void findByPatientId() {
        assertEquals(List.of(apptDay2), AppointmentSearch.findByPatientId(patientB.getPatientId()));
        assertTrue(AppointmentSearch.findByPatientId(999).isEmpty());
    }

    @Test
    @DisplayName("findByDate returns appointments on the specified calendar date")
    public void findByDate() {
        assertEquals(List.of(apptDay1), AppointmentSearch.findByDate(LocalDate.of(2026, 12, 15)));
        assertTrue(AppointmentSearch.findByDate(LocalDate.of(2026, 12, 20)).isEmpty());
        assertTrue(AppointmentSearch.findByDate(null).isEmpty());
    }

    @Test
    @DisplayName("Interactive search supports searching by date")
    public void interactiveSearchByDate() {
        InputHelper.setScanner(new Scanner("4\n2026-12-16\n"));

        List<Appointment> results = AppointmentSearch.search();

        assertEquals(List.of(apptDay2), results);
    }

    @AfterEach
    void tearDown() {
        InputHelper.resetScanner();
        Context.reset();
    }
}
