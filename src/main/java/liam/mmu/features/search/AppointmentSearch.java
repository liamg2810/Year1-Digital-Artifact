package liam.mmu.features.search;

import liam.mmu.data.Context;
import liam.mmu.data.models.Appointment;
import liam.mmu.features.helpers.InputHelper;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

/**
 * Search operations for {@link Appointment} entities.
 */
public final class AppointmentSearch {

    private AppointmentSearch() {
    }

    public static Appointment findById(int id) {
        return Context.appointments.findById(id);
    }

    public static List<Appointment> findByClinicianId(int clinicianId) {
        return SearchHelper.filter(Context.appointments,
                appointment -> appointment.getClinicianId() == clinicianId);
    }

    public static List<Appointment> findByPatientId(int patientId) {
        return SearchHelper.filter(Context.appointments,
                appointment -> appointment.getPatientId() == patientId);
    }

    public static List<Appointment> findByDate(LocalDate date) {
        if (date == null) {
            return List.of();
        }
        ZoneId zone = ZoneId.systemDefault();
        return SearchHelper.filter(Context.appointments,
                appointment -> appointment.getDate().toInstant().atZone(zone).toLocalDate().equals(date));
    }

    /**
     * Runs an interactive console search menu for appointments.
     */
    public static List<Appointment> search() {
        System.out.println("Searching for an appointment.");
        System.out.println("1. ID");
        System.out.println("2. Clinician ID");
        System.out.println("3. Patient ID");
        System.out.println("4. Date (YYYY-MM-DD)");
        System.out.println("0. Back");

        while (true) {
            int option = InputHelper.readInt();
            switch (option) {
                case 0:
                    return List.of();
                case 1:
                    return SearchHelper.promptById(Context.appointments);
                case 2:
                    System.out.println("Please enter the clinician ID:");
                    return findByClinicianId(InputHelper.readInt());
                case 3:
                    System.out.println("Please enter the patient ID:");
                    return findByPatientId(InputHelper.readInt());
                case 4:
                    System.out.println("Please enter the date (YYYY-MM-DD):");
                    return findByDate(InputHelper.readLocalDate());
                default:
                    System.out.println("Please enter a valid option.");
            }
        }
    }
}
