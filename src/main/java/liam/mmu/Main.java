package liam.mmu;

import liam.mmu.features.search.ClientSearch;

public class Main {
    public static void main(String[] args) {
        var client = ClientSearch.search();

        if (client == null)
            System.out.println("No client was found");
    }
}
