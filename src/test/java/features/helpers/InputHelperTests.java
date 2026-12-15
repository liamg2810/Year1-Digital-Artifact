package features.helpers;

import liam.mmu.features.helpers.InputHelper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

public class InputHelperTests {

    @Test
    @DisplayName("readInt skips invalid input and returns the first valid integer")
    public void readIntRetriesUntilValid() {
        InputHelper.setScanner(new Scanner("abc\n12.5\n42\n"));

        int result = InputHelper.readInt();

        assertEquals(42, result);
    }

    @Test
    @DisplayName("readNonBlankString skips blank lines and returns trimmed non-blank string")
    public void readNonBlankStringRetriesUntilValid() {
        InputHelper.setScanner(new Scanner("\n   \n  Acme Corp  \n"));

        String result = InputHelper.readNonBlankString();

        assertEquals("Acme Corp", result);
    }

    @Test
    @DisplayName("readLocalDate skips invalid dates and parses YYYY-MM-DD")
    public void readLocalDateRetriesUntilValid() {
        InputHelper.setScanner(new Scanner("not-a-date\n15-12-2026\n2026-12-15\n"));

        LocalDate result = InputHelper.readLocalDate();

        assertEquals(LocalDate.of(2026, 12, 15), result);
    }

    @Test
    @DisplayName("readDateTime skips invalid date-times and parses YYYY-MM-DD HH:mm")
    public void readDateTimeRetriesUntilValid() {
        InputHelper.setScanner(new Scanner("bad\n2026-12-15\n2026-12-15 14:30\n"));

        LocalDateTime result = InputHelper.readDateTime();

        assertEquals(LocalDateTime.of(2026, 12, 15, 14, 30), result);
    }

    @Test
    @DisplayName("readPositiveInt skips zero, negative, and non-integer inputs")
    public void readPositiveIntRetriesUntilValid() {
        InputHelper.setScanner(new Scanner("0\n-5\nabc\n30\n"));

        int result = InputHelper.readPositiveInt();

        assertEquals(30, result);
    }

    @Test
    @DisplayName("readDateTimeOrCancel returns null on 0 and parses valid date-time")
    public void readDateTimeOrCancelWorks() {
        InputHelper.setScanner(new Scanner("0\n"));
        assertNull(InputHelper.readDateTimeOrCancel());

        InputHelper.setScanner(new Scanner("invalid\n2026-12-21 09:15\n"));
        assertEquals(LocalDateTime.of(2026, 12, 21, 9, 15), InputHelper.readDateTimeOrCancel());
    }

    @Test
    @DisplayName("readPositiveIntOrCancel returns 0 on cancel and rejects negatives")
    public void readPositiveIntOrCancelWorks() {
        InputHelper.setScanner(new Scanner("-3\nabc\n0\n"));
        assertEquals(0, InputHelper.readPositiveIntOrCancel());

        InputHelper.setScanner(new Scanner("-1\n25\n"));
        assertEquals(25, InputHelper.readPositiveIntOrCancel());
    }

    @AfterEach
    void tearDown() {
        InputHelper.resetScanner();
    }
}
