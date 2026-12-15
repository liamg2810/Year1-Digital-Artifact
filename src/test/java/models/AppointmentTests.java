package models;

import liam.mmu.data.Context;
import liam.mmu.data.models.Appointment;
import liam.mmu.data.models.Clinic;
import liam.mmu.data.models.Clinician;
import liam.mmu.data.models.Patient;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

public class AppointmentTests {
    private static final Date START = new Date(1_700_000_000_000L);

    @BeforeEach
    void setUp() {
        Context.Clinics.add(new Clinic(1, "Manchester"));
        Context.Clinicians.add(new Clinician(1, 1, "Alice", "Jones"));
        Context.Patients.add(new Patient(1, 1, "Jane", "Smith"));
    }

    @Test
    @DisplayName("Can add and find an appointment by ID")
    public void canAddAndFindAppointment() {
        var appointment = new Appointment(1, 1, START, 1, Duration.ofMinutes(30));

        Context.Appointments.add(appointment);

        assertSame(appointment, Context.Appointments.findById(1));
    }

    @Test
    @DisplayName("Can not add duplicate appointment IDs")
    public void duplicateIdTest() {
        var appointment = new Appointment(1, 1, START, 1, Duration.ofMinutes(30));

        Context.Appointments.add(appointment);

        assertThrows(IllegalArgumentException.class, () -> Context.Appointments.add(appointment));
    }

    @Test
    @DisplayName("Appointment can not be added for a clinician that does not exist")
    public void inexistentClinician() {
        var appointment = new Appointment(1, 99, START, 1, Duration.ofMinutes(30));

        assertThrows(IllegalArgumentException.class, () -> Context.Appointments.add(appointment));
    }

    @Test
    @DisplayName("Appointment can not be added for a patient that does not exist")
    public void inexistentPatient() {
        var appointment = new Appointment(1, 1, START, 99, Duration.ofMinutes(30));

        assertThrows(IllegalArgumentException.class, () -> Context.Appointments.add(appointment));
    }

    @Test
    @DisplayName("Overlapping appointments for the same clinician are rejected")
    public void overlappingAppointmentRejected() {
        Context.Appointments.add(new Appointment(1, 1, START, 1, Duration.ofMinutes(30)));

        var overlapping = new Appointment(2, 1, new Date(START.getTime() + Duration.ofMinutes(10).toMillis()),
                1, Duration.ofMinutes(30));

        assertThrows(IllegalArgumentException.class, () -> Context.Appointments.add(overlapping));
    }

    @Test
    @DisplayName("Appointment starting at the same time as an existing one is rejected")
    public void sameStartTimeRejected() {
        Context.Appointments.add(new Appointment(1, 1, START, 1, Duration.ofMinutes(30)));

        var sameStart = new Appointment(2, 1, START, 1, Duration.ofMinutes(30));

        assertThrows(IllegalArgumentException.class, () -> Context.Appointments.add(sameStart));
    }

    @Test
    @DisplayName("Appointment starting before an existing one but running into it is rejected")
    public void runningIntoExistingAppointmentRejected() {
        Context.Appointments.add(new Appointment(1, 1, START, 1, Duration.ofMinutes(30)));

        var earlier = new Appointment(2, 1, new Date(START.getTime() - Duration.ofMinutes(10).toMillis()),
                1, Duration.ofMinutes(30));

        assertThrows(IllegalArgumentException.class, () -> Context.Appointments.add(earlier));
    }

    @Test
    @DisplayName("Back-to-back appointments for the same clinician are allowed")
    public void backToBackAppointmentAllowed() {
        Context.Appointments.add(new Appointment(1, 1, START, 1, Duration.ofMinutes(30)));

        var next = new Appointment(2, 1, new Date(START.getTime() + Duration.ofMinutes(30).toMillis()),
                1, Duration.ofMinutes(30));

        assertDoesNotThrow(() -> Context.Appointments.add(next));
    }

    @Test
    @DisplayName("Appointments at the same time for different clinicians are allowed")
    public void differentCliniciansAllowed() {
        Context.Clinicians.add(new Clinician(2, 1, "Bob", "Brown"));
        Context.Appointments.add(new Appointment(1, 1, START, 1, Duration.ofMinutes(30)));

        var other = new Appointment(2, 2, START, 1, Duration.ofMinutes(30));

        assertDoesNotThrow(() -> Context.Appointments.add(other));
    }

    @AfterEach
    void cleanUp() {
        for (Appointment a : new ArrayList<>(Context.Appointments.getAll())) {
            Context.Appointments.remove(a.get_appointmentId());
        }
        for (Clinician c : new ArrayList<>(Context.Clinicians.getAll())) {
            Context.Clinicians.remove(c.get_clinicianId());
        }
        for (Clinic c : new ArrayList<>(Context.Clinics.getAll())) {
            Context.Clinics.remove(c.get_clinicId());
        }
        for (Patient p : new ArrayList<>(Context.Patients.getAll())) {
            Context.Patients.remove(p.get_patientId());
        }
    }
}
