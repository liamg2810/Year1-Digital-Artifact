package liam.mmu.features.helpers;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/**
 * Console input helper with validation and injectable {@link Scanner} for testing.
 */
public final class InputHelper {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static Scanner scanner = new Scanner(System.in);

    private InputHelper() {
    }

    /**
     * Replaces the input scanner (primarily for unit testing).
     */
    public static void setScanner(Scanner customScanner) {
        if (customScanner == null) {
            throw new IllegalArgumentException("Scanner must not be null");
        }
        scanner = customScanner;
    }

    /**
     * Restores the default {@code System.in} scanner.
     */
    public static void resetScanner() {
        scanner = new Scanner(System.in);
    }

    /**
     * Reads a valid integer from input, re-prompting on invalid lines.
     */
    public static int readInt() {
        while (true) {
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException ex) {
                System.out.println("Please enter a valid integer.");
            }
        }
    }

    /**
     * Reads a positive integer (&gt; 0) from input, re-prompting on invalid values.
     */
    public static int readPositiveInt() {
        while (true) {
            int value = readInt();
            if (value > 0) {
                return value;
            }
            System.out.println("Please enter a positive integer.");
        }
    }

    /**
     * Reads a non-blank string from input, trimming surrounding whitespace.
     */
    public static String readNonBlankString() {
        while (true) {
            String line = scanner.nextLine().trim();
            if (!line.isEmpty()) {
                return line;
            }
            System.out.println("Please enter a non-empty value.");
        }
    }

    /**
     * Reads a {@link LocalDate} in {@code YYYY-MM-DD} format, re-prompting on invalid input.
     */
    public static LocalDate readLocalDate() {
        while (true) {
            String line = scanner.nextLine().trim();
            try {
                return LocalDate.parse(line);
            } catch (DateTimeParseException ex) {
                System.out.println("Please enter a valid date (YYYY-MM-DD).");
            }
        }
    }

    /**
     * Reads a {@link LocalDateTime} in {@code YYYY-MM-DD HH:mm} format, re-prompting on invalid input.
     */
    public static LocalDateTime readDateTime() {
        while (true) {
            String line = scanner.nextLine().trim();
            try {
                return LocalDateTime.parse(line, DATE_TIME_FORMATTER);
            } catch (DateTimeParseException ex) {
                System.out.println("Please enter a valid date and time (YYYY-MM-DD HH:mm).");
            }
        }
    }

    /**
     * Reads a {@link LocalDateTime} in {@code YYYY-MM-DD HH:mm} format, or returns {@code null} if {@code 0} is entered.
     */
    public static LocalDateTime readDateTimeOrCancel() {
        while (true) {
            String line = scanner.nextLine().trim();
            if ("0".equals(line)) {
                return null;
            }
            try {
                return LocalDateTime.parse(line, DATE_TIME_FORMATTER);
            } catch (DateTimeParseException ex) {
                System.out.println("Please enter a valid date and time (YYYY-MM-DD HH:mm), or 0 to cancel.");
            }
        }
    }

    /**
     * Reads a positive integer or {@code 0} to cancel, re-prompting on negative or non-integer input.
     */
    public static int readPositiveIntOrCancel() {
        while (true) {
            int value = readInt();
            if (value >= 0) {
                return value;
            }
            System.out.println("Please enter a positive integer, or 0 to cancel.");
        }
    }
}
