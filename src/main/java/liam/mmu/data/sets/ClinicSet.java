package liam.mmu.data.sets;

import liam.mmu.data.Context;
import liam.mmu.data.models.Clinic;
import liam.mmu.data.models.Clinician;

/**
 * In-memory set of {@link Clinic} entities.
 */
public class ClinicSet extends AutoIncrementDbSet<Clinic> {

    public ClinicSet() {
        super("Clinic", Clinic::getClinicId, Clinic::setClinicId);
    }

    @Override
    protected void validateBeforeRemove(int id) {
        for (Clinician clinician : Context.clinicians.getAll()) {
            if (clinician.getClinicId() == id) {
                throw new IllegalStateException("Cannot remove clinic with existing clinicians");
            }
        }
    }
}
