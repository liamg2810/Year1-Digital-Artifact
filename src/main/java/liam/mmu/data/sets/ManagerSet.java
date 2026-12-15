package liam.mmu.data.sets;

import liam.mmu.data.Context;
import liam.mmu.data.models.Manager;
import liam.mmu.data.models.Patient;

/**
 * In-memory set of {@link Manager} entities.
 */
public class ManagerSet extends AutoIncrementDbSet<Manager> {

    public ManagerSet() {
        super("Manager", Manager::getManagerId, Manager::setManagerId);
    }

    @Override
    protected void validateBeforeAdd(Manager entity) {
        if (Context.clients.findById(entity.getClientId()) == null) {
            throw new IllegalArgumentException("Client ID does not exist");
        }
    }

    @Override
    protected void validateBeforeRemove(int id) {
        for (Patient patient : Context.patients.getAll()) {
            if (patient.getManagerId() == id) {
                throw new IllegalStateException("Cannot remove manager with existing patients");
            }
        }
    }
}
