package liam.mmu.data.sets;

import liam.mmu.data.Context;
import liam.mmu.data.models.Client;
import liam.mmu.data.models.Manager;

/**
 * In-memory set of {@link Client} entities.
 */
public class ClientSet extends AutoIncrementDbSet<Client> {

    public ClientSet() {
        super("Client", Client::getClientId, Client::setClientId);
    }

    @Override
    protected void validateBeforeRemove(int id) {
        for (Manager manager : Context.managers.getAll()) {
            if (manager.getClientId() == id) {
                throw new IllegalStateException("Cannot remove client with existing managers");
            }
        }
    }
}
