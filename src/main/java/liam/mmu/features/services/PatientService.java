package liam.mmu.features.services;

import liam.mmu.data.Context;
import liam.mmu.data.ValidationHelper;
import liam.mmu.data.models.Patient;
import liam.mmu.features.helpers.InputHelper;

/**
 * Create and update operations for {@link Patient} entities.
 */
public final class PatientService {

    private PatientService() {
    }

    public static Patient create(int managerId, String firstName, String lastName) {
        Patient patient = new Patient(managerId, firstName, lastName);
        Context.patients.add(patient);
        return patient;
    }

    public static Patient update(int patientId, int managerId, String firstName, String lastName) {
        Patient patient = ServiceHelper.requireFound(Context.patients, patientId, "Patient");
        ServiceHelper.requireFound(Context.managers, managerId, "Manager");
        String validFirst = ValidationHelper.requireNonBlank(firstName, "First name");
        String validLast = ValidationHelper.requireNonBlank(lastName, "Last name");

        patient.setManagerId(managerId);
        patient.setFirstName(validFirst);
        patient.setLastName(validLast);
        return patient;
    }

    public static Patient createInteractive() {
        return ServiceHelper.executeInteractive(() -> {
            System.out.println("Enter manager ID:");
            int managerId = InputHelper.readInt();
            System.out.println("Enter first name:");
            String firstName = InputHelper.readNonBlankString();
            System.out.println("Enter last name:");
            String lastName = InputHelper.readNonBlankString();
            return create(managerId, firstName, lastName);
        });
    }

    public static Patient updateInteractive() {
        return ServiceHelper.executeInteractive(() -> {
            System.out.println("Enter patient ID to update:");
            int patientId = InputHelper.readInt();
            System.out.println("Enter new manager ID:");
            int managerId = InputHelper.readInt();
            System.out.println("Enter new first name:");
            String firstName = InputHelper.readNonBlankString();
            System.out.println("Enter new last name:");
            String lastName = InputHelper.readNonBlankString();
            return update(patientId, managerId, firstName, lastName);
        });
    }
}
