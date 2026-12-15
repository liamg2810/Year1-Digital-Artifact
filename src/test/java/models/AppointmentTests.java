package models;

import liam.mmu.data.Context;
import liam.mmu.data.models.Appointment;
import liam.mmu.data.models.AppointmentStatus;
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

public class AppointmentTests {
    private static final Date START = new Date(1_700_000_000_000L);
    private int clinicId;
    private int clinicianId;
    private int managerId;
    private int patientId;

    @BeforeEach
    void setUp() {
        var client = new Client("Test Client");
        Context.clients.add(client);
        var manager = new Manager(client.getClientId(), "John", "Doe");
        Context.managers.add(manager);
        managerId = manager.getManagerId();

        var patient = new Patient(managerId, "Jane", "Smith");
        Context.patients.add(patient);
        patientId = patient.getPatientId();

        var clinic = new Clinic("Manchester");
        Context.clinics.add(clinic);
        clinicId = clinic.getClinicId();

        var clinician = new Clinician(clinicId, "Alice", "Jones");
        Context.clinicians.add(clinician);
        clinicianId = clinician.getClinicianId();
    }

    @Test
    @DisplayName("Can add and find an appointment with auto-incremented ID")
    public void canAddAndFindAppointment() {
        var appointment = new Appointment(clinicianId, START, patientId, Duration.ofMinutes(30));

        Context.appointments.add(appointment);

        assertEquals(1, appointment.getAppointmentId());
        assertEquals(AppointmentStatus.SCHEDULED, appointment.getStatus());
        assertSame(appointment, Context.appointments.findById(1));
    }

    @Test
    @DisplayName("Rejects null appointment status")
    public void nullStatusRejected() {
        var appointment = new Appointment(clinicianId, START, patientId, Duration.ofMinutes(30));

        assertThrows(IllegalArgumentException.class, () -> appointment.setStatus(null));
    }

    @Test
    @DisplayName("Cancelled appointment frees the time slot for another booking")
    public void cancelledAppointmentFreesSlot() {
        var secondPatient = new Patient(managerId, "Sam", "Lee");
        Context.patients.add(secondPatient);

        var first = new Appointment(clinicianId, START, patientId, Duration.ofMinutes(30));
        Context.appointments.add(first);
        first.setStatus(AppointmentStatus.CANCELLED);

        var replacement = new Appointment(clinicianId, START, secondPatient.getPatientId(), Duration.ofMinutes(30));

        assertDoesNotThrow(() -> Context.appointments.add(replacement));
    }

    @Test
    @DisplayName("Rejects null date and non-positive or null duration")
    public void invalidDateOrDurationRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new Appointment(clinicianId, null, patientId, Duration.ofMinutes(30)));
        assertThrows(IllegalArgumentException.class,
                () -> new Appointment(clinicianId, START, patientId, null));
        assertThrows(IllegalArgumentException.class,
                () -> new Appointment(clinicianId, START, patientId, Duration.ZERO));
        assertThrows(IllegalArgumentException.class,
                () -> new Appointment(clinicianId, START, patientId, Duration.ofMinutes(-15)));

        var appointment = new Appointment(clinicianId, START, patientId, Duration.ofMinutes(30));
        assertThrows(IllegalArgumentException.class, () -> appointment.setDate(null));
        assertThrows(IllegalArgumentException.class, () -> appointment.setDuration(null));
        assertThrows(IllegalArgumentException.class, () -> appointment.setDuration(Duration.ZERO));
        assertThrows(IllegalArgumentException.class, () -> appointment.setDuration(Duration.ofMinutes(-5)));
    }

    @Test
    @DisplayName("Cannot add the same already-persisted appointment twice")
    public void duplicateInstanceRejected() {
        var appointment = new Appointment(clinicianId, START, patientId, Duration.ofMinutes(30));
        Context.appointments.add(appointment);

        assertThrows(IllegalArgumentException.class, () -> Context.appointments.add(appointment));
    }

    @Test
    @DisplayName("Appointment cannot be added for a clinician that does not exist")
    public void inexistentClinician() {
        var appointment = new Appointment(99, START, patientId, Duration.ofMinutes(30));

        assertThrows(IllegalArgumentException.class, () -> Context.appointments.add(appointment));
    }

    @Test
    @DisplayName("Appointment cannot be added for a patient that does not exist")
    public void inexistentPatient() {
        var appointment = new Appointment(clinicianId, START, 99, Duration.ofMinutes(30));

        assertThrows(IllegalArgumentException.class, () -> Context.appointments.add(appointment));
    }

    @Test
    @DisplayName("Overlapping appointments for the same clinician are rejected")
    public void overlappingAppointmentRejected() {
        var secondPatient = new Patient(managerId, "Sam", "Lee");
        Context.patients.add(secondPatient);

        Context.appointments.add(new Appointment(clinicianId, START, patientId, Duration.ofMinutes(30)));

        var overlapping = new Appointment(
                clinicianId,
                new Date(START.getTime() + Duration.ofMinutes(10).toMillis()),
                secondPatient.getPatientId(),
                Duration.ofMinutes(30)
        );

        assertThrows(IllegalArgumentException.class, () -> Context.appointments.add(overlapping));
    }

    @Test
    @DisplayName("Longer appointment completely enclosing an existing clinician appointment is rejected")
    public void enclosingAppointmentForClinicianRejected() {
        var secondPatient = new Patient(managerId, "Sam", "Lee");
        Context.patients.add(secondPatient);

        // Existing: [START + 10m, START + 20m)
        Context.appointments.add(new Appointment(
                clinicianId,
                new Date(START.getTime() + Duration.ofMinutes(10).toMillis()),
                patientId,
                Duration.ofMinutes(10)
        ));

        // Enclosing: [START, START + 60m)
        var enclosing = new Appointment(
                clinicianId,
                START,
                secondPatient.getPatientId(),
                Duration.ofMinutes(60)
        );

        assertThrows(IllegalArgumentException.class, () -> Context.appointments.add(enclosing));
    }

    @Test
    @DisplayName("Shorter appointment completely inside an existing clinician appointment is rejected")
    public void enclosedAppointmentForClinicianRejected() {
        var secondPatient = new Patient(managerId, "Sam", "Lee");
        Context.patients.add(secondPatient);

        // Existing: [START, START + 60m)
        Context.appointments.add(new Appointment(clinicianId, START, patientId, Duration.ofMinutes(60)));

        // Enclosed: [START + 10m, START + 20m)
        var enclosed = new Appointment(
                clinicianId,
                new Date(START.getTime() + Duration.ofMinutes(10).toMillis()),
                secondPatient.getPatientId(),
                Duration.ofMinutes(10)
        );

        assertThrows(IllegalArgumentException.class, () -> Context.appointments.add(enclosed));
    }

    @Test
    @DisplayName("Appointment starting at the same time as an existing one is rejected")
    public void sameStartTimeRejected() {
        var secondPatient = new Patient(managerId, "Sam", "Lee");
        Context.patients.add(secondPatient);

        Context.appointments.add(new Appointment(clinicianId, START, patientId, Duration.ofMinutes(30)));

        var sameStart = new Appointment(clinicianId, START, secondPatient.getPatientId(), Duration.ofMinutes(30));

        assertThrows(IllegalArgumentException.class, () -> Context.appointments.add(sameStart));
    }

    @Test
    @DisplayName("Appointment starting before an existing one but running into it is rejected")
    public void runningIntoExistingAppointmentRejected() {
        var secondPatient = new Patient(managerId, "Sam", "Lee");
        Context.patients.add(secondPatient);

        Context.appointments.add(new Appointment(clinicianId, START, patientId, Duration.ofMinutes(30)));

        var earlier = new Appointment(
                clinicianId,
                new Date(START.getTime() - Duration.ofMinutes(10).toMillis()),
                secondPatient.getPatientId(),
                Duration.ofMinutes(30)
        );

        assertThrows(IllegalArgumentException.class, () -> Context.appointments.add(earlier));
    }

    @Test
    @DisplayName("Back-to-back appointments for the same clinician and patient are allowed")
    public void backToBackAppointmentAllowed() {
        Context.appointments.add(new Appointment(clinicianId, START, patientId, Duration.ofMinutes(30)));

        var next = new Appointment(
                clinicianId,
                new Date(START.getTime() + Duration.ofMinutes(30).toMillis()),
                patientId,
                Duration.ofMinutes(30)
        );

        assertDoesNotThrow(() -> Context.appointments.add(next));
    }

    @Test
    @DisplayName("Appointments at the same time for different clinicians and different patients are allowed")
    public void differentCliniciansAndPatientsAllowed() {
        var secondClinician = new Clinician(clinicId, "Bob", "Brown");
        Context.clinicians.add(secondClinician);
        var secondPatient = new Patient(managerId, "Sam", "Lee");
        Context.patients.add(secondPatient);

        Context.appointments.add(new Appointment(clinicianId, START, patientId, Duration.ofMinutes(30)));

        var other = new Appointment(secondClinician.getClinicianId(), START, secondPatient.getPatientId(), Duration.ofMinutes(30));

        assertDoesNotThrow(() -> Context.appointments.add(other));
    }

    @Test
    @DisplayName("Overlapping appointments for the same patient with different clinicians are rejected")
    public void doubleBookingSamePatientRejected() {
        var secondClinician = new Clinician(clinicId, "Bob", "Brown");
        Context.clinicians.add(secondClinician);

        Context.appointments.add(new Appointment(clinicianId, START, patientId, Duration.ofMinutes(30)));

        var doubleBookedPatient = new Appointment(
                secondClinician.getClinicianId(),
                new Date(START.getTime() + Duration.ofMinutes(15).toMillis()),
                patientId,
                Duration.ofMinutes(30)
        );

        assertThrows(IllegalArgumentException.class, () -> Context.appointments.add(doubleBookedPatient));
    }

    @AfterEach
    void cleanUp() {
        Context.reset();
    }
}
