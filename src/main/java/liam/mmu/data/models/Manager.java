package liam.mmu.data.models;

import liam.mmu.data.Context;
import liam.mmu.data.FormatHelper;
import liam.mmu.data.ValidationHelper;
import liam.mmu.data.models.Client;

/**
 * Represents a manager belonging to a {@link Client}.
 */
public class Manager {
    private int managerId;
    private int clientId;
    private String firstName;
    private String lastName;

    public Manager(int clientId, String firstName, String lastName) {
        this.clientId = clientId;
        setFirstName(firstName);
        setLastName(lastName);
    }

    public int getManagerId() {
        return managerId;
    }

    public void setManagerId(int managerId) {
        if (this.managerId != 0) {
            throw new IllegalStateException("Manager ID is already assigned");
        }
        if (managerId <= 0) {
            throw new IllegalArgumentException("Manager ID must be positive");
        }
        this.managerId = managerId;
    }

    public int getClientId() {
        return clientId;
    }

    public void setClientId(int clientId) {
        this.clientId = clientId;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = ValidationHelper.requireNonBlank(firstName, "First name");
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = ValidationHelper.requireNonBlank(lastName, "Last name");
    }

    public String getFullName() {
        return "%s %s".formatted(firstName, lastName);
    }

    @Override
    public String toString() {
        String clientRef = FormatHelper.formatReference(
                "Client", clientId, Context.clients, Client::getCompanyName);
        return "Manager #%d | %s | %s".formatted(managerId, getFullName(), clientRef);
    }
}
