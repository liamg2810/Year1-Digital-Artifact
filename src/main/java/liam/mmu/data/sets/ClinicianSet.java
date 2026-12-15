package liam.mmu.data.sets;

import liam.mmu.data.Context;
import liam.mmu.data.models.Appointment;
import liam.mmu.data.models.Clinician;

/**
 * In-memory set of {@link Clinician} entities.
 */
public class ClinicianSet extends AutoIncrementDbSet<Clinician> {

    public ClinicianSet() {
        super("Clinician", Clinician::getClinicianId, Clinician::setClinicianId);
    }

    @Override
    protected void validateBeforeAdd(Clinician entity) {
        if (Context.clinics.findById(entity.getClinicId()) == null) {
            throw new IllegalArgumentException("Clinic ID does not exist");
        }
    }

    @Override
    protected void validateBeforeRemove(int id) {
        for (Appointment appointment : Context.appointments.getAll()) {
            if (appointment.getClinicianId() == id) {
                throw new IllegalStateException("Cannot remove clinician with existing appointments");
            }
        }
    }
}
