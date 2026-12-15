package liam.mmu.features.search;

import liam.mmu.data.Context;
import liam.mmu.data.models.Manager;
import liam.mmu.features.helpers.InputHelper;

import java.util.List;

/**
 * Search operations for {@link Manager} entities.
 */
public final class ManagerSearch {

    private ManagerSearch() {
    }

    public static Manager findById(int id) {
        return Context.managers.findById(id);
    }

    public static List<Manager> findByName(String query) {
        return SearchHelper.filter(Context.managers,
                manager -> SearchHelper.containsIgnoreCase(manager.getFullName(), query));
    }

    public static List<Manager> findByClientId(int clientId) {
        return SearchHelper.filter(Context.managers,
                manager -> manager.getClientId() == clientId);
    }

    /**
     * Runs an interactive console search menu for managers.
     */
    public static List<Manager> search() {
        System.out.println("Searching for a manager.");
        System.out.println("1. ID");
        System.out.println("2. Name");
        System.out.println("3. Client ID");
        System.out.println("0. Back");

        while (true) {
            int option = InputHelper.readInt();
            switch (option) {
                case 0:
                    return List.of();
                case 1:
                    return SearchHelper.promptById(Context.managers);
                case 2:
                    System.out.println("Please enter the manager name:");
                    return findByName(InputHelper.readNonBlankString());
                case 3:
                    System.out.println("Please enter the client ID:");
                    return findByClientId(InputHelper.readInt());
                default:
                    System.out.println("Please enter a valid option.");
            }
        }
    }
}
