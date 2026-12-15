package liam.mmu.data.models;

import liam.mmu.data.Context;
import liam.mmu.data.FormatHelper;
import liam.mmu.data.ValidationHelper;

/**
 * Represents a patient managed by a {@link Manager}.
 */
public class Patient {
    private int patientId;
    private int managerId;
    private String firstName;
    private String lastName;

    public Patient(int managerId, String firstName, String lastName) {
        this.managerId = managerId;
        setFirstName(firstName);
        setLastName(lastName);
    }

    public int getPatientId() {
        return patientId;
    }

    public void setPatientId(int patientId) {
        if (this.patientId != 0) {
            throw new IllegalStateException("Patient ID is already assigned");
        }
        if (patientId <= 0) {
            throw new IllegalArgumentException("Patient ID must be positive");
        }
        this.patientId = patientId;
    }

    public int getManagerId() {
        return managerId;
    }

    public void setManagerId(int managerId) {
        this.managerId = managerId;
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
        String managerRef = FormatHelper.formatReference(
                "Manager", managerId, Context.managers, Manager::getFullName);
        return "Patient #%d | %s | %s".formatted(patientId, getFullName(), managerRef);
    }
}
