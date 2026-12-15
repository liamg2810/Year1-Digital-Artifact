package liam.mmu.features.helpers;

import java.util.Scanner;

public class InputHelper {
    public static int safeInteger() {
        var scanner = new Scanner(System.in);

        while (!scanner.hasNextInt()) {
            System.out.println("Please enter a valid integer");
            scanner.nextLine();
        }


        return scanner.nextInt();
    }
}
