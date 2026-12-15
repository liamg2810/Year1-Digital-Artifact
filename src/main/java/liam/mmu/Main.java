package liam.mmu;

import liam.mmu.features.search.ClientSearch;

public class Main {
    public static void main(String[] args) {
        var clients = ClientSearch.search();

        if (clients.isEmpty()) {
            System.out.println("No client was found");
        } else {
            clients.forEach(System.out::println);
        }
    }
}
