package liam.mmu.data.sets;

import liam.mmu.data.Context;
import liam.mmu.data.DbSet;
import liam.mmu.data.models.Manager;

import java.util.List;

public class ManagerSet extends DbSet<Manager, Integer> {
    @Override
    public void add(Manager entity) {
        if (findById(entity.get_managerId()) != null)
            throw new IllegalArgumentException("Duplicate entity ID");

        if (Context.Clients.findById(entity.get_clientId()) == null)
            throw new IllegalArgumentException("Client does not exist");

        objects.add(entity);
    }

    @Override
    public List<Manager> getAll() {
        return objects;
    }

    @Override
    public Manager findById(Integer id) {
        for (Manager manager : objects) {
            if (manager.get_managerId() == id)
                return manager;
        }

        return null;
    }

    @Override
    public void remove(Integer id) {
        objects.removeIf(m -> m.get_managerId() == id);
    }
}
