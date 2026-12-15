package liam.mmu.features.search;

import liam.mmu.data.Context;
import liam.mmu.data.models.Client;
import liam.mmu.features.helpers.InputHelper;

public class ClientSearch {

    public static Client search() {
        System.out.println("Searching for a client.");

        System.out.println("1. ID");

        while (true) {
            var option = InputHelper.safeInteger();

            if (option == 1)
                return searchById();

            System.out.println("Please enter a valid option.");
        }
    }

    private static Client searchById() {
        System.out.println("Please enter the ID:");

        return Context.clients.findById(InputHelper.safeInteger());
    }

}
