package liam.mmu.data;

import liam.mmu.data.sets.ClientSet;
import liam.mmu.data.sets.ManagerSet;
import liam.mmu.data.models.Client;
import liam.mmu.data.models.Manager;

public class Context {
    public static DbSet<Client, Integer> Clients = new ClientSet();
    public static DbSet<Manager, String> Managers = new ManagerSet();
}
