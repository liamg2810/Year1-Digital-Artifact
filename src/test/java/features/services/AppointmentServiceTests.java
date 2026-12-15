package features.services;

import liam.mmu.data.Context;
import liam.mmu.data.models.Appointment;
import liam.mmu.data.models.AppointmentStatus;
import liam.mmu.data.models.Clinician;
import liam.mmu.data.models.Patient;
import liam.mmu.features.helpers.InputHelper;
import liam.mmu.features.services.AppointmentService;
import liam.mmu.features.services.ClientService;
import liam.mmu.features.services.ClinicService;
import liam.mmu.features.services.ClinicianService;
import liam.mmu.features.services.ManagerService;
import liam.mmu.features.services.PatientService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

public class AppointmentServiceTests {

    private Clinician clinicianA;
    private Clinician clinicianB;
    private Patient patientA;
    private Patient patientB;

    private static Date at(int year, int month, int day, int hour, int minute) {
        return Date.from(LocalDateTime.of(year, month, day, hour, minute)
                .atZone(ZoneId.systemDefault())
                .toInstant());
    }

    @BeforeEach
    void setUp() {
        var client = ClientService.create("Acme");
        var manager = ManagerService.create(client.getClientId(), "John", "Doe");
        patientA = PatientService.create(manager.getManagerId(), "Jane", "Smith");
        patientB = PatientService.create(manager.getManagerId(), "Sam", "Lee");

        var clinic = ClinicService.create("Manchester");
        clinicianA = ClinicianService.create(clinic.getClinicId(), "Alice", "Jones");
        clinicianB = ClinicianService.create(clinic.getClinicId(), "Bob", "Brown");
    }

    @Test
    @DisplayName("Books an appointment with SCHEDULED status")
    public void bookAppointment() {
        Date start = at(2026, 12, 15, 10, 0);
        Appointment booked = AppointmentService.book(
                clinicianA.getClinicianId(), start, patientA.getPatientId(), Duration.ofMinutes(30));

        assertEquals(1, booked.getAppointmentId());
        assertEquals(AppointmentStatus.SCHEDULED, booked.getStatus());
        assertSame(booked, Context.appointments.findById(1));
    }

    @Test
    @DisplayName("Cancelling an appointment marks it CANCELLED and frees the slot")
    public void cancelAppointmentFreesSlot() {
        Date start = at(2026, 12, 15, 10, 0);
        Appointment first = AppointmentService.book(
                clinicianA.getClinicianId(), start, patientA.getPatientId(), Duration.ofMinutes(30));

        AppointmentService.cancel(first.getAppointmentId());

        assertEquals(AppointmentStatus.CANCELLED, first.getStatus());
        assertThrows(IllegalStateException.class, () -> AppointmentService.cancel(first.getAppointmentId()));

        Appointment rebooked = AppointmentService.book(
                clinicianA.getClinicianId(), start, patientB.getPatientId(), Duration.ofMinutes(30));
        assertEquals(AppointmentStatus.SCHEDULED, rebooked.getStatus());
    }

    @Test
    @DisplayName("Rescheduling updates date, duration, and clinician atomically while checking overlaps")
    public void rescheduleAppointment() {
        Date slot1 = at(2026, 12, 15, 10, 0);
        Date slot2 = at(2026, 12, 15, 11, 0);
        Date slot3 = at(2026, 12, 15, 12, 0);

        Appointment a1 = AppointmentService.book(
                clinicianA.getClinicianId(), slot1, patientA.getPatientId(), Duration.ofMinutes(30));
        Appointment a2 = AppointmentService.book(
                clinicianA.getClinicianId(), slot2, patientB.getPatientId(), Duration.ofMinutes(30));

        // Overlapping reschedule must fail and leave a1 untouched
        assertThrows(IllegalArgumentException.class, () ->
                AppointmentService.reschedule(a1.getAppointmentId(), clinicianA.getClinicianId(),
                        at(2026, 12, 15, 11, 10), Duration.ofMinutes(45)));
        assertEquals(slot1, a1.getDate());
        assertEquals(Duration.ofMinutes(30), a1.getDuration());

        // Non-overlapping reschedule (even extending own slot or moving to slot3 with clinicianB) succeeds
        AppointmentService.reschedule(a1.getAppointmentId(), clinicianB.getClinicianId(), slot3, Duration.ofMinutes(45));
        assertEquals(clinicianB.getClinicianId(), a1.getClinicianId());
        assertEquals(slot3, a1.getDate());
        assertEquals(Duration.ofMinutes(45), a1.getDuration());

        // Cannot reschedule a cancelled appointment
        AppointmentService.cancel(a2.getAppointmentId());
        assertThrows(IllegalStateException.class, () ->
                AppointmentService.reschedule(a2.getAppointmentId(), clinicianA.getClinicianId(),
                        slot1, Duration.ofMinutes(30)));
    }

    @Test
    @DisplayName("Schedule views exclude cancelled appointments and sort chronologically")
    public void scheduleViewsSortedAndExcludeCancelled() {
        Date late = at(2026, 12, 15, 15, 0);
        Date early = at(2026, 12, 15, 9, 0);
        Date cancelledSlot = at(2026, 12, 15, 12, 0);
        Date nextDay = at(2026, 12, 16, 9, 0);

        Appointment apptLate = AppointmentService.book(
                clinicianA.getClinicianId(), late, patientA.getPatientId(), Duration.ofMinutes(30));
        Appointment apptEarly = AppointmentService.book(
                clinicianA.getClinicianId(), early, patientA.getPatientId(), Duration.ofMinutes(30));
        Appointment apptCancelled = AppointmentService.book(
                clinicianA.getClinicianId(), cancelledSlot, patientA.getPatientId(), Duration.ofMinutes(30));
        Appointment apptNextDay = AppointmentService.book(
                clinicianB.getClinicianId(), nextDay, patientA.getPatientId(), Duration.ofMinutes(30));

        AppointmentService.cancel(apptCancelled.getAppointmentId());

        assertEquals(List.of(apptEarly, apptLate),
                AppointmentService.getScheduleForClinician(clinicianA.getClinicianId()));
        assertEquals(List.of(apptEarly, apptLate, apptNextDay),
                AppointmentService.getScheduleForPatient(patientA.getPatientId()));
        assertEquals(List.of(apptEarly, apptLate),
                AppointmentService.getScheduleForDate(LocalDate.of(2026, 12, 15)));
    }

    @Test
    @DisplayName("Interactive booking and cancellation work with YYYY-MM-DD HH:mm and minutes")
    public void interactiveBookAndCancel() {
        InputHelper.setScanner(new Scanner(
                clinicianA.getClinicianId() + "\n" +
                patientA.getPatientId() + "\n" +
                "2026-12-20 09:30\n" +
                "45\n"));

        Appointment booked = AppointmentService.bookInteractive();
        assertNotNull(booked);
        assertEquals(Duration.ofMinutes(45), booked.getDuration());
        assertEquals(AppointmentStatus.SCHEDULED, booked.getStatus());

        InputHelper.setScanner(new Scanner(booked.getAppointmentId() + "\n"));
        Appointment cancelled = AppointmentService.cancelInteractive();
        assertNotNull(cancelled);
        assertEquals(AppointmentStatus.CANCELLED, cancelled.getStatus());
    }

    @Test
    @DisplayName("TC-004: bookInteractive handles overlapping slot and prompts re-entry until non-conflicting or 0")
    public void interactiveBookRetriesOnOverlapConflict() {
        AppointmentService.book(
                clinicianA.getClinicianId(),
                at(2026, 12, 20, 10, 0),
                patientA.getPatientId(),
                Duration.ofMinutes(30));

        // First attempts overlapping 10:15 (clinician conflict), then valid 11:00
        InputHelper.setScanner(new Scanner(
                clinicianA.getClinicianId() + "\n" +
                patientB.getPatientId() + "\n" +
                "2026-12-20 10:15\n" +
                "30\n" +
                "2026-12-20 11:00\n" +
                "30\n"));

        Appointment booked = AppointmentService.bookInteractive();

        assertNotNull(booked);
        assertEquals(at(2026, 12, 20, 11, 0), booked.getDate());
        assertEquals(2, Context.appointments.getAll().size());
    }

    @Test
    @DisplayName("TC-004: bookInteractive can cancel with 0 after an overlap conflict")
    public void interactiveBookCanCancelAfterConflict() {
        AppointmentService.book(
                clinicianA.getClinicianId(),
                at(2026, 12, 20, 10, 0),
                patientA.getPatientId(),
                Duration.ofMinutes(30));

        InputHelper.setScanner(new Scanner(
                clinicianA.getClinicianId() + "\n" +
                patientB.getPatientId() + "\n" +
                "2026-12-20 10:10\n" +
                "30\n" +
                "0\n"));

        Appointment booked = AppointmentService.bookInteractive();

        assertNull(booked);
        assertEquals(1, Context.appointments.getAll().size());
    }

    @Test
    @DisplayName("TC-008: rescheduleInteractive handles conflicting time and prompts re-entry until valid")
    public void interactiveRescheduleRetriesOnConflict() {
        Appointment a1 = AppointmentService.book(
                clinicianA.getClinicianId(),
                at(2026, 12, 20, 9, 0),
                patientA.getPatientId(),
                Duration.ofMinutes(30));
        AppointmentService.book(
                clinicianA.getClinicianId(),
                at(2026, 12, 20, 10, 0),
                patientB.getPatientId(),
                Duration.ofMinutes(30));

        // First tries conflicting 10:15, then valid 11:30
        InputHelper.setScanner(new Scanner(
                a1.getAppointmentId() + "\n" +
                clinicianA.getClinicianId() + "\n" +
                "2026-12-20 10:15\n" +
                "30\n" +
                "2026-12-20 11:30\n" +
                "45\n"));

        Appointment rescheduled = AppointmentService.rescheduleInteractive();

        assertNotNull(rescheduled);
        assertEquals(at(2026, 12, 20, 11, 30), rescheduled.getDate());
        assertEquals(Duration.ofMinutes(45), rescheduled.getDuration());
    }

    @AfterEach
    void tearDown() {
        InputHelper.resetScanner();
        Context.reset();
    }
}
