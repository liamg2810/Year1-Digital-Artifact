package liam.mmu.features.search;

import liam.mmu.data.Context;
import liam.mmu.data.models.Clinic;
import liam.mmu.features.helpers.InputHelper;

import java.util.List;

/**
 * Search operations for {@link Clinic} entities.
 */
public final class ClinicSearch {

    private ClinicSearch() {
    }

    public static Clinic findById(int id) {
        return Context.clinics.findById(id);
    }

    public static List<Clinic> findByLocation(String query) {
        return SearchHelper.filter(Context.clinics,
                clinic -> SearchHelper.containsIgnoreCase(clinic.getLocation(), query));
    }

    /**
     * Runs an interactive console search menu for clinics.
     */
    public static List<Clinic> search() {
        System.out.println("Searching for a clinic.");
        System.out.println("1. ID");
        System.out.println("2. Location");
        System.out.println("0. Back");

        while (true) {
            int option = InputHelper.readInt();
            switch (option) {
                case 0:
                    return List.of();
                case 1:
                    return SearchHelper.promptById(Context.clinics);
                case 2:
                    System.out.println("Please enter the location:");
                    return findByLocation(InputHelper.readNonBlankString());
                default:
                    System.out.println("Please enter a valid option.");
            }
        }
    }
}
