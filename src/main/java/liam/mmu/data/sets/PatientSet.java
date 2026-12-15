package liam.mmu.data.sets;

import liam.mmu.data.Context;
import liam.mmu.data.models.Appointment;
import liam.mmu.data.models.Patient;

/**
 * In-memory set of {@link Patient} entities.
 */
public class PatientSet extends AutoIncrementDbSet<Patient> {

    public PatientSet() {
        super("Patient", Patient::getPatientId, Patient::setPatientId);
    }

    @Override
    protected void validateBeforeAdd(Patient entity) {
        if (Context.managers.findById(entity.getManagerId()) == null) {
            throw new IllegalArgumentException("Manager ID does not exist");
        }
    }

    @Override
    protected void validateBeforeRemove(int id) {
        for (Appointment appointment : Context.appointments.getAll()) {
            if (appointment.getPatientId() == id) {
                throw new IllegalStateException("Cannot remove patient with existing appointments");
            }
        }
    }
}
