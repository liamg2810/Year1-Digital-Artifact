package liam.mmu.features.services;

import liam.mmu.data.Context;
import liam.mmu.data.models.Appointment;
import liam.mmu.data.models.AppointmentStatus;
import liam.mmu.data.models.Clinician;
import liam.mmu.data.models.Patient;
import liam.mmu.data.sets.AppointmentSet;
import liam.mmu.features.helpers.InputHelper;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Predicate;

/**
 * Booking, rescheduling, cancellation, and schedule viewing operations for {@link Appointment} entities.
 */
public final class AppointmentService {

    private AppointmentService() {
    }

    public static Appointment book(int clinicianId, Date date, int patientId, Duration duration) {
        Appointment appointment = new Appointment(clinicianId, date, patientId, duration);
        Context.appointments.add(appointment);
        return appointment;
    }

    public static Appointment reschedule(int appointmentId, Date newDate, Duration newDuration) {
        Appointment existing = ServiceHelper.requireFound(Context.appointments, appointmentId, "Appointment");
        return reschedule(appointmentId, existing.getClinicianId(), newDate, newDuration);
    }

    public static Appointment reschedule(int appointmentId, int newClinicianId, Date newDate, Duration newDuration) {
        Appointment existing = ServiceHelper.requireFound(Context.appointments, appointmentId, "Appointment");
        if (existing.getStatus() == AppointmentStatus.CANCELLED) {
            throw new IllegalStateException("Cannot reschedule a cancelled appointment");
        }

        // Validate against a candidate copy first so failed checks never leave partial edits
        Appointment candidate = new Appointment(newClinicianId, newDate, existing.getPatientId(), newDuration);
        candidate.setAppointmentId(existing.getAppointmentId());
        candidate.setStatus(existing.getStatus());

        ((AppointmentSet) Context.appointments).validateReferencesAndSchedule(candidate);

        existing.setClinicianId(newClinicianId);
        existing.setDate(newDate);
        existing.setDuration(newDuration);
        return existing;
    }

    public static Appointment cancel(int appointmentId) {
        Appointment appointment = ServiceHelper.requireFound(Context.appointments, appointmentId, "Appointment");
        if (appointment.getStatus() == AppointmentStatus.CANCELLED) {
            throw new IllegalStateException("Appointment is already cancelled");
        }
        appointment.setStatus(AppointmentStatus.CANCELLED);
        return appointment;
    }

    public static List<Appointment> getScheduleForClinician(int clinicianId) {
        return scheduledMatching(appointment -> appointment.getClinicianId() == clinicianId);
    }

    public static List<Appointment> getScheduleForPatient(int patientId) {
        return scheduledMatching(appointment -> appointment.getPatientId() == patientId);
    }

    public static List<Appointment> getScheduleForDate(LocalDate date) {
        if (date == null) {
            return List.of();
        }
        ZoneId zone = ZoneId.systemDefault();
        return scheduledMatching(appointment ->
                appointment.getDate().toInstant().atZone(zone).toLocalDate().equals(date));
    }

    public static Appointment bookInteractive() {
        return ServiceHelper.executeInteractive(() -> {
            Clinician clinician = ServiceHelper.promptExistingEntity(Context.clinicians, "clinician ID");
            if (clinician == null) {
                return null;
            }
            Patient patient = ServiceHelper.promptExistingEntity(Context.patients, "patient ID");
            if (patient == null) {
                return null;
            }
            return promptSlotAndExecute("book", (date, duration) ->
                    book(clinician.getClinicianId(), date, patient.getPatientId(), duration));
        });
    }

    public static Appointment rescheduleInteractive() {
        return ServiceHelper.executeInteractive(() -> {
            Appointment existing = ServiceHelper.promptExistingEntity(Context.appointments, "appointment ID to reschedule");
            if (existing == null) {
                return null;
            }
            if (existing.getStatus() == AppointmentStatus.CANCELLED) {
                System.out.println("Appointment #" + existing.getAppointmentId()
                        + " is already cancelled and cannot be rescheduled.");
                return null;
            }
            Clinician clinician = ServiceHelper.promptExistingEntity(Context.clinicians, "clinician ID");
            if (clinician == null) {
                return null;
            }
            return promptSlotAndExecute("reschedule", (date, duration) ->
                    reschedule(existing.getAppointmentId(), clinician.getClinicianId(), date, duration));
        });
    }

    public static Appointment cancelInteractive() {
        return ServiceHelper.executeInteractive(() -> {
            Appointment existing = ServiceHelper.promptExistingEntity(Context.appointments, "appointment ID to cancel");
            if (existing == null) {
                return null;
            }
            if (existing.getStatus() == AppointmentStatus.CANCELLED) {
                System.out.println("Appointment #" + existing.getAppointmentId() + " is already cancelled.");
                return null;
            }
            return cancel(existing.getAppointmentId());
        });
    }

    public static List<Appointment> viewScheduleInteractive() {
        System.out.println("View schedule by:");
        System.out.println("1. Clinician ID");
        System.out.println("2. Patient ID");
        System.out.println("3. Date (YYYY-MM-DD)");
        System.out.println("0. Back");

        while (true) {
            int option = InputHelper.readInt();
            switch (option) {
                case 0:
                    return List.of();
                case 1:
                    System.out.println("Please enter the clinician ID:");
                    return getScheduleForClinician(InputHelper.readInt());
                case 2:
                    System.out.println("Please enter the patient ID:");
                    return getScheduleForPatient(InputHelper.readInt());
                case 3:
                    System.out.println("Please enter the date (YYYY-MM-DD):");
                    return getScheduleForDate(InputHelper.readLocalDate());
                default:
                    System.out.println("Please enter a valid option.");
            }
        }
    }

    private static Appointment promptSlotAndExecute(
            String actionLabel,
            BiFunction<Date, Duration, Appointment> action) {
        while (true) {
            System.out.println("Enter appointment date and time (YYYY-MM-DD HH:mm) or 0 to cancel:");
            LocalDateTime dateTime = InputHelper.readDateTimeOrCancel();
            if (dateTime == null) {
                System.out.println("Cancelled.");
                return null;
            }
            System.out.println("Enter duration in minutes (or 0 to cancel):");
            int minutes = InputHelper.readPositiveIntOrCancel();
            if (minutes == 0) {
                System.out.println("Cancelled.");
                return null;
            }
            try {
                return action.apply(toDate(dateTime), Duration.ofMinutes(minutes));
            } catch (IllegalArgumentException ex) {
                System.out.println("Could not " + actionLabel + " appointment: " + ex.getMessage());
                System.out.println("Please enter a non-conflicting time and duration, or 0 to cancel.");
            }
        }
    }

    private static List<Appointment> scheduledMatching(Predicate<Appointment> filter) {
        return Context.appointments.getAll().stream()
                .filter(appointment -> appointment.getStatus() == AppointmentStatus.SCHEDULED)
                .filter(filter)
                .sorted(Comparator.comparing(Appointment::getDate))
                .toList();
    }

    private static Date toDate(LocalDateTime dateTime) {
        return Date.from(dateTime.atZone(ZoneId.systemDefault()).toInstant());
    }
}
