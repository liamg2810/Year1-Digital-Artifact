package liam.mmu.features.services;

import liam.mmu.data.Context;
import liam.mmu.data.ValidationHelper;
import liam.mmu.data.models.Clinician;
import liam.mmu.features.helpers.InputHelper;

/**
 * Create and update operations for {@link Clinician} entities.
 */
public final class ClinicianService {

    private ClinicianService() {
    }

    public static Clinician create(int clinicId, String firstName, String lastName) {
        Clinician clinician = new Clinician(clinicId, firstName, lastName);
        Context.clinicians.add(clinician);
        return clinician;
    }

    public static Clinician update(int clinicianId, int clinicId, String firstName, String lastName) {
        Clinician clinician = ServiceHelper.requireFound(Context.clinicians, clinicianId, "Clinician");
        ServiceHelper.requireFound(Context.clinics, clinicId, "Clinic");
        String validFirst = ValidationHelper.requireNonBlank(firstName, "First name");
        String validLast = ValidationHelper.requireNonBlank(lastName, "Last name");

        clinician.setClinicId(clinicId);
        clinician.setFirstName(validFirst);
        clinician.setLastName(validLast);
        return clinician;
    }

    public static Clinician createInteractive() {
        return ServiceHelper.executeInteractive(() -> {
            System.out.println("Enter clinic ID:");
            int clinicId = InputHelper.readInt();
            System.out.println("Enter first name:");
            String firstName = InputHelper.readNonBlankString();
            System.out.println("Enter last name:");
            String lastName = InputHelper.readNonBlankString();
            return create(clinicId, firstName, lastName);
        });
    }

    public static Clinician updateInteractive() {
        return ServiceHelper.executeInteractive(() -> {
            System.out.println("Enter clinician ID to update:");
            int clinicianId = InputHelper.readInt();
            System.out.println("Enter new clinic ID:");
            int clinicId = InputHelper.readInt();
            System.out.println("Enter new first name:");
            String firstName = InputHelper.readNonBlankString();
            System.out.println("Enter new last name:");
            String lastName = InputHelper.readNonBlankString();
            return update(clinicianId, clinicId, firstName, lastName);
        });
    }
}
