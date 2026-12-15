package features.cli;

import liam.mmu.data.Context;
import liam.mmu.data.models.AppointmentStatus;
import liam.mmu.features.cli.ConsoleMenu;
import liam.mmu.features.helpers.InputHelper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

public class ConsoleMenuTests {

    @Test
    @DisplayName("Main menu exits immediately when 0 is selected with empty Context")
    public void exitImmediately() {
        InputHelper.setScanner(new Scanner("0\n"));

        ConsoleMenu.run();

        assertTrue(Context.clients.getAll().isEmpty());
        assertTrue(Context.appointments.getAll().isEmpty());
    }

    @Test
    @DisplayName("Main menu handles invalid option and routes through Clients create, update, search, and list")
    public void clientsMenuEndToEnd() {
        String input = String.join("\n",
                "99",          // invalid main option
                "1",           // Clients
                "1",           // Create
                "Acme Corp",   // company name
                "2",           // Update
                "1",           // client ID
                "Acme Health", // new company name
                "3",           // Search
                "2",           // by Company Name
                "Health",      // query
                "4",           // List All
                "0",           // Back
                "0"            // Exit
        ) + "\n";

        InputHelper.setScanner(new Scanner(input));
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(out));

        try {
            ConsoleMenu.run();
        } finally {
            System.setOut(originalOut);
        }

        assertEquals(1, Context.clients.getAll().size());
        assertEquals("Acme Health", Context.clients.findById(1).getCompanyName());
        assertTrue(out.toString().contains("Acme Health"));
    }

    @Test
    @DisplayName("Full workflow through Managers, Patients, Clinics, Clinicians, and Appointments menus")
    public void fullWorkflowThroughMenus() {
        String input = String.join("\n",
                "1", "1", "Acme", "0",                         // Client 1
                "2", "1", "1", "John", "Doe", "0",             // Manager 1
                "3", "1", "1", "Jane", "Smith", "0",           // Patient 1
                "4", "1", "Manchester", "0",                   // Clinic 1
                "5", "1", "1", "Alice", "Jones", "0",          // Clinician 1
                "6",                                           // Appointments
                "1", "1", "1", "2026-12-21 10:00", "30",       // Book Appointment 1
                "4", "1", "1",                                 // View Schedule for Clinician 1
                "5", "1", "1",                                 // Search Appointment by ID 1
                "2", "1", "1", "2026-12-21 11:00", "45",       // Reschedule Appointment 1
                "3", "1",                                      // Cancel Appointment 1
                "6",                                           // List All Appointments
                "0",                                           // Back
                "0"                                            // Exit
        ) + "\n";

        InputHelper.setScanner(new Scanner(input));
        ConsoleMenu.run();

        assertEquals(1, Context.clients.getAll().size());
        assertEquals(1, Context.managers.getAll().size());
        assertEquals(1, Context.patients.getAll().size());
        assertEquals(1, Context.clinics.getAll().size());
        assertEquals(1, Context.clinicians.getAll().size());
        assertEquals(1, Context.appointments.getAll().size());
        assertEquals(AppointmentStatus.CANCELLED, Context.appointments.findById(1).getStatus());
    }

    @AfterEach
    void tearDown() {
        InputHelper.resetScanner();
        Context.reset();
    }
}
