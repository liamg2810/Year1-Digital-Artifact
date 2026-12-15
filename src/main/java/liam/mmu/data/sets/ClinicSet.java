package liam.mmu.data.sets;

import liam.mmu.data.DbSet;
import liam.mmu.data.models.Clinic;

import java.util.List;

public class ClinicSet extends DbSet<Clinic, Integer> {

    @Override
    public List<Clinic> getAll() {
        return objects;
    }

    @Override
    public void add(Clinic entity) {
        if (findById(entity.get_clinicId()) != null)
            throw new IllegalArgumentException("Clinic ID already exists");

        objects.add(entity);
    }

    @Override
    public Clinic findById(Integer id) {
        for (Clinic clinic : objects) {
            if (clinic.get_clinicId() == id)
                return clinic;
        }

        return null;
    }

    @Override
    public void remove(Integer id) {
        objects.removeIf(c -> c.get_clinicId() == id);
    }
}
