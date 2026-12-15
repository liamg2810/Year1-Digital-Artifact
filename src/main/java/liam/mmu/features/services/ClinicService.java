package liam.mmu.features.services;

import liam.mmu.data.Context;
import liam.mmu.data.ValidationHelper;
import liam.mmu.data.models.Clinic;
import liam.mmu.features.helpers.InputHelper;

/**
 * Create and update operations for {@link Clinic} entities.
 */
public final class ClinicService {

    private ClinicService() {
    }

    public static Clinic create(String location) {
        Clinic clinic = new Clinic(location);
        Context.clinics.add(clinic);
        return clinic;
    }

    public static Clinic update(int clinicId, String location) {
        Clinic clinic = ServiceHelper.requireFound(Context.clinics, clinicId, "Clinic");
        String validLocation = ValidationHelper.requireNonBlank(location, "Location");
        clinic.setLocation(validLocation);
        return clinic;
    }

    public static Clinic createInteractive() {
        return ServiceHelper.executeInteractive(() -> {
            System.out.println("Enter clinic location:");
            return create(InputHelper.readNonBlankString());
        });
    }

    public static Clinic updateInteractive() {
        return ServiceHelper.executeInteractive(() -> {
            Clinic existing = ServiceHelper.promptExistingEntity(Context.clinics, "clinic ID to update");
            if (existing == null) {
                return null;
            }
            System.out.println("Enter new clinic location:");
            return update(existing.getClinicId(), InputHelper.readNonBlankString());
        });
    }
}
