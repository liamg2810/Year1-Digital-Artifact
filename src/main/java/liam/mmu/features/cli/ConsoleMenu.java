package liam.mmu.features.cli;

import liam.mmu.data.Context;
import liam.mmu.features.helpers.InputHelper;
import liam.mmu.features.search.AppointmentSearch;
import liam.mmu.features.search.ClientSearch;
import liam.mmu.features.search.ClinicSearch;
import liam.mmu.features.search.ClinicianSearch;
import liam.mmu.features.search.ManagerSearch;
import liam.mmu.features.search.PatientSearch;
import liam.mmu.features.services.AppointmentService;
import liam.mmu.features.services.ClientService;
import liam.mmu.features.services.ClinicService;
import liam.mmu.features.services.ClinicianService;
import liam.mmu.features.services.ManagerService;
import liam.mmu.features.services.PatientService;

import java.util.List;
import java.util.function.Supplier;

/**
 * Interactive entity-grouped console menu for managing clinic operations.
 */
public final class ConsoleMenu {

    private ConsoleMenu() {
    }

    /**
     * Runs the main interactive menu loop until the user chooses Exit.
     */
    public static void run() {
        while (true) {
            System.out.println("\n=== Clinic Management System ===");
            System.out.println("1. Clients");
            System.out.println("2. Managers");
            System.out.println("3. Patients");
            System.out.println("4. Clinics");
            System.out.println("5. Clinicians");
            System.out.println("6. Appointments");
            System.out.println("0. Exit");

            int choice = InputHelper.readInt();
            switch (choice) {
                case 0:
                    System.out.println("Goodbye.");
                    return;
                case 1:
                    runEntityMenu("Clients",
                            ClientService::createInteractive,
                            ClientService::updateInteractive,
                            ClientSearch::search,
                            Context.clients::getAll);
                    break;
                case 2:
                    runEntityMenu("Managers",
                            ManagerService::createInteractive,
                            ManagerService::updateInteractive,
                            ManagerSearch::search,
                            Context.managers::getAll);
                    break;
                case 3:
                    runEntityMenu("Patients",
                            PatientService::createInteractive,
                            PatientService::updateInteractive,
                            PatientSearch::search,
                            Context.patients::getAll);
                    break;
                case 4:
                    runEntityMenu("Clinics",
                            ClinicService::createInteractive,
                            ClinicService::updateInteractive,
                            ClinicSearch::search,
                            Context.clinics::getAll);
                    break;
                case 5:
                    runEntityMenu("Clinicians",
                            ClinicianService::createInteractive,
                            ClinicianService::updateInteractive,
                            ClinicianSearch::search,
                            Context.clinicians::getAll);
                    break;
                case 6:
                    runAppointmentsMenu();
                    break;
                default:
                    System.out.println("Please enter a valid option.");
            }
        }
    }

    private static void runEntityMenu(
            String title,
            Runnable createAction,
            Runnable updateAction,
            Supplier<List<?>> searchAction,
            Supplier<List<?>> listAllAction) {
        while (true) {
            System.out.println("\n--- " + title + " ---");
            System.out.println("1. Create");
            System.out.println("2. Update");
            System.out.println("3. Search");
            System.out.println("4. List All");
            System.out.println("0. Back");

            int choice = InputHelper.readInt();
            switch (choice) {
                case 0:
                    return;
                case 1:
                    createAction.run();
                    break;
                case 2:
                    updateAction.run();
                    break;
                case 3:
                    printResults(searchAction.get());
                    break;
                case 4:
                    printResults(listAllAction.get());
                    break;
                default:
                    System.out.println("Please enter a valid option.");
            }
        }
    }

    private static void runAppointmentsMenu() {
        while (true) {
            System.out.println("\n--- Appointments ---");
            System.out.println("1. Book");
            System.out.println("2. Reschedule");
            System.out.println("3. Cancel");
            System.out.println("4. View Schedule");
            System.out.println("5. Search");
            System.out.println("6. List All");
            System.out.println("0. Back");

            int choice = InputHelper.readInt();
            switch (choice) {
                case 0:
                    return;
                case 1:
                    AppointmentService.bookInteractive();
                    break;
                case 2:
                    AppointmentService.rescheduleInteractive();
                    break;
                case 3:
                    AppointmentService.cancelInteractive();
                    break;
                case 4:
                    printResults(AppointmentService.viewScheduleInteractive());
                    break;
                case 5:
                    printResults(AppointmentSearch.search());
                    break;
                case 6:
                    printResults(Context.appointments.getAll());
                    break;
                default:
                    System.out.println("Please enter a valid option.");
            }
        }
    }

    private static void printResults(List<?> items) {
        if (items.isEmpty()) {
            System.out.println("No results found.");
            return;
        }
        items.forEach(System.out::println);
    }
}
