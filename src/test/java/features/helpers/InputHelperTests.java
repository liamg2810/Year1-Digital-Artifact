package features.helpers;

import liam.mmu.features.helpers.InputHelper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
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

    @AfterEach
    void tearDown() {
        InputHelper.resetScanner();
    }
}
