package liam.mmu.data.models;

import liam.mmu.data.Context;
import liam.mmu.data.FormatHelper;
import liam.mmu.data.ValidationHelper;

/**
 * Represents a clinician assigned to a {@link Clinic}.
 */
public class Clinician {
    private int clinicianId;
    private int clinicId;
    private String firstName;
    private String lastName;

    public Clinician(int clinicId, String firstName, String lastName) {
        this.clinicId = clinicId;
        setFirstName(firstName);
        setLastName(lastName);
    }

    public int getClinicianId() {
        return clinicianId;
    }

    public void setClinicianId(int clinicianId) {
        if (this.clinicianId != 0) {
            throw new IllegalStateException("Clinician ID is already assigned");
        }
        if (clinicianId <= 0) {
            throw new IllegalArgumentException("Clinician ID must be positive");
        }
        this.clinicianId = clinicianId;
    }

    public int getClinicId() {
        return clinicId;
    }

    public void setClinicId(int clinicId) {
        this.clinicId = clinicId;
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
        String clinicRef = FormatHelper.formatReference(
                "Clinic", clinicId, Context.clinics, Clinic::getLocation);
        return "Clinician #%d | %s | %s".formatted(clinicianId, getFullName(), clinicRef);
    }
}
