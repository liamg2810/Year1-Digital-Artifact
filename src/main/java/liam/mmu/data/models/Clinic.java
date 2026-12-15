package liam.mmu.data.models;

import liam.mmu.data.ValidationHelper;

/**
 * Represents a clinic location.
 */
public class Clinic {
    private int clinicId;
    private String location;

    public Clinic(String location) {
        setLocation(location);
    }

    public int getClinicId() {
        return clinicId;
    }

    public void setClinicId(int clinicId) {
        if (this.clinicId != 0) {
            throw new IllegalStateException("Clinic ID is already assigned");
        }
        if (clinicId <= 0) {
            throw new IllegalArgumentException("Clinic ID must be positive");
        }
        this.clinicId = clinicId;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = ValidationHelper.requireNonBlank(location, "Location");
    }

    @Override
    public String toString() {
        return "Clinic{id=%d, location='%s'}".formatted(clinicId, location);
    }
}
