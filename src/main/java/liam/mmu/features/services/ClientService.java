package liam.mmu.features.services;

import liam.mmu.data.Context;
import liam.mmu.data.ValidationHelper;
import liam.mmu.data.models.Client;
import liam.mmu.features.helpers.InputHelper;

/**
 * Create and update operations for {@link Client} entities.
 */
public final class ClientService {

    private ClientService() {
    }

    public static Client create(String companyName) {
        Client client = new Client(companyName);
        Context.clients.add(client);
        return client;
    }

    public static Client update(int clientId, String companyName) {
        Client client = ServiceHelper.requireFound(Context.clients, clientId, "Client");
        String validatedName = ValidationHelper.requireNonBlank(companyName, "Company name");
        client.setCompanyName(validatedName);
        return client;
    }

    public static Client createInteractive() {
        return ServiceHelper.executeInteractive(() -> {
            System.out.println("Enter company name:");
            return create(InputHelper.readNonBlankString());
        });
    }

    public static Client updateInteractive() {
        return ServiceHelper.executeInteractive(() -> {
            Client existing = ServiceHelper.promptExistingEntity(Context.clients, "client ID to update");
            if (existing == null) {
                return null;
            }
            System.out.println("Enter new company name:");
            return update(existing.getClientId(), InputHelper.readNonBlankString());
        });
    }
}
