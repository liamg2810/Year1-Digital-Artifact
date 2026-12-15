package liam.mmu.data.models;

import liam.mmu.data.ValidationHelper;

/**
 * Represents a corporate client organization.
 */
public class Client {
    private int clientId;
    private String companyName;

    public Client(String companyName) {
        setCompanyName(companyName);
    }

    public int getClientId() {
        return clientId;
    }

    public void setClientId(int clientId) {
        if (this.clientId != 0) {
            throw new IllegalStateException("Client ID is already assigned");
        }
        if (clientId <= 0) {
            throw new IllegalArgumentException("Client ID must be positive");
        }
        this.clientId = clientId;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = ValidationHelper.requireNonBlank(companyName, "Company name");
    }

    @Override
    public String toString() {
        return "Client{id=%d, companyName='%s'}".formatted(clientId, companyName);
    }
}
