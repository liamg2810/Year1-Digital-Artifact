package liam.mmu.features.services;

import liam.mmu.data.Context;
import liam.mmu.data.ValidationHelper;
import liam.mmu.data.models.Client;
import liam.mmu.data.models.Manager;
import liam.mmu.features.helpers.InputHelper;

/**
 * Create and update operations for {@link Manager} entities.
 */
public final class ManagerService {

    private ManagerService() {
    }

    public static Manager create(int clientId, String firstName, String lastName) {
        Manager manager = new Manager(clientId, firstName, lastName);
        Context.managers.add(manager);
        return manager;
    }

    public static Manager update(int managerId, int clientId, String firstName, String lastName) {
        Manager manager = ServiceHelper.requireFound(Context.managers, managerId, "Manager");
        ServiceHelper.requireFound(Context.clients, clientId, "Client");
        String validFirst = ValidationHelper.requireNonBlank(firstName, "First name");
        String validLast = ValidationHelper.requireNonBlank(lastName, "Last name");

        manager.setClientId(clientId);
        manager.setFirstName(validFirst);
        manager.setLastName(validLast);
        return manager;
    }

    public static Manager createInteractive() {
        return ServiceHelper.executeInteractive(() -> {
            Client client = ServiceHelper.promptExistingEntity(Context.clients, "client ID");
            if (client == null) {
                return null;
            }
            System.out.println("Enter first name:");
            String firstName = InputHelper.readNonBlankString();
            System.out.println("Enter last name:");
            String lastName = InputHelper.readNonBlankString();
            return create(client.getClientId(), firstName, lastName);
        });
    }

    public static Manager updateInteractive() {
        return ServiceHelper.executeInteractive(() -> {
            Manager existing = ServiceHelper.promptExistingEntity(Context.managers, "manager ID to update");
            if (existing == null) {
                return null;
            }
            Client client = ServiceHelper.promptExistingEntity(Context.clients, "new client ID");
            if (client == null) {
                return null;
            }
            System.out.println("Enter new first name:");
            String firstName = InputHelper.readNonBlankString();
            System.out.println("Enter new last name:");
            String lastName = InputHelper.readNonBlankString();
            return update(existing.getManagerId(), client.getClientId(), firstName, lastName);
        });
    }
}
