package liam.mmu.data.sets;

import liam.mmu.data.DbSet;
import liam.mmu.data.models.Client;

import java.util.List;

public class ClientSet extends DbSet<Client, Integer> {

    @Override
    public Client findById(Integer id) {
        for (Client client : objects) {
            if (client.get_clientId() == id)
                return client;
        }

        return null;
    }

    @Override
    public List<Client> getAll() {
        return objects;
    }

    @Override
    public void add(Client entity) {
        if (findById(entity.get_clientId()) != null)
            throw new IllegalArgumentException("Duplicate entity ID");

        objects.add(entity);
    }

    @Override
    public void remove(Integer id) {
        objects.removeIf(c -> c.get_clientId() == id);
    }
}
