package liam.mmu.features.search;

import liam.mmu.data.Context;
import liam.mmu.data.models.Patient;
import liam.mmu.features.helpers.InputHelper;

import java.util.List;

/**
 * Search operations for {@link Patient} entities.
 */
public final class PatientSearch {

    private PatientSearch() {
    }

    public static Patient findById(int id) {
        return Context.patients.findById(id);
    }

    public static List<Patient> findByName(String query) {
        return SearchHelper.filter(Context.patients,
                patient -> SearchHelper.containsIgnoreCase(patient.getFullName(), query));
    }

    public static List<Patient> findByManagerId(int managerId) {
        return SearchHelper.filter(Context.patients,
                patient -> patient.getManagerId() == managerId);
    }

    /**
     * Runs an interactive console search menu for patients.
     */
    public static List<Patient> search() {
        System.out.println("Searching for a patient.");
        System.out.println("1. ID");
        System.out.println("2. Name");
        System.out.println("3. Manager ID");
        System.out.println("0. Back");

        while (true) {
            int option = InputHelper.readInt();
            switch (option) {
                case 0:
                    return List.of();
                case 1:
                    return SearchHelper.promptById(Context.patients);
                case 2:
                    System.out.println("Please enter the patient name:");
                    return findByName(InputHelper.readNonBlankString());
                case 3:
                    System.out.println("Please enter the manager ID:");
                    return findByManagerId(InputHelper.readInt());
                default:
                    System.out.println("Please enter a valid option.");
            }
        }
    }
}
