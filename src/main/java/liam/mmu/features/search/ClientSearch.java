package liam.mmu.features.search;

import liam.mmu.data.Context;
import liam.mmu.data.models.Client;
import liam.mmu.features.helpers.InputHelper;

import java.util.List;

/**
 * Search operations for {@link Client} entities.
 */
public final class ClientSearch {

    private ClientSearch() {
    }

    public static Client findById(int id) {
        return Context.clients.findById(id);
    }

    public static List<Client> findByCompanyName(String query) {
        return SearchHelper.filter(Context.clients,
                client -> SearchHelper.containsIgnoreCase(client.getCompanyName(), query));
    }

    /**
     * Runs an interactive console search menu for clients.
     */
    public static List<Client> search() {
        System.out.println("Searching for a client.");
        System.out.println("1. ID");
        System.out.println("2. Company Name");
        System.out.println("0. Back");

        while (true) {
            int option = InputHelper.readInt();
            switch (option) {
                case 0:
                    return List.of();
                case 1:
                    return SearchHelper.promptById(Context.clients);
                case 2:
                    System.out.println("Please enter the company name:");
                    return findByCompanyName(InputHelper.readNonBlankString());
                default:
                    System.out.println("Please enter a valid option.");
            }
        }
    }
}
