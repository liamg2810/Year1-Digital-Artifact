package liam.mmu.features.search;

import liam.mmu.data.Context;
import liam.mmu.data.models.Clinician;
import liam.mmu.features.helpers.InputHelper;

import java.util.List;

/**
 * Search operations for {@link Clinician} entities.
 */
public final class ClinicianSearch {

    private ClinicianSearch() {
    }

    public static Clinician findById(int id) {
        return Context.clinicians.findById(id);
    }

    public static List<Clinician> findByName(String query) {
        return SearchHelper.filter(Context.clinicians,
                clinician -> SearchHelper.containsIgnoreCase(clinician.getFullName(), query));
    }

    public static List<Clinician> findByClinicId(int clinicId) {
        return SearchHelper.filter(Context.clinicians,
                clinician -> clinician.getClinicId() == clinicId);
    }

    /**
     * Runs an interactive console search menu for clinicians.
     */
    public static List<Clinician> search() {
        System.out.println("Searching for a clinician.");
        System.out.println("1. ID");
        System.out.println("2. Name");
        System.out.println("3. Clinic ID");
        System.out.println("0. Back");

        while (true) {
            int option = InputHelper.readInt();
            switch (option) {
                case 0:
                    return List.of();
                case 1:
                    return SearchHelper.promptById(Context.clinicians);
                case 2:
                    System.out.println("Please enter the clinician name:");
                    return findByName(InputHelper.readNonBlankString());
                case 3:
                    System.out.println("Please enter the clinic ID:");
                    return findByClinicId(InputHelper.readInt());
                default:
                    System.out.println("Please enter a valid option.");
            }
        }
    }
}
