package liam.mmu.data.sets;

import liam.mmu.data.Context;
import liam.mmu.data.DbSet;
import liam.mmu.data.models.Clinician;

import java.util.List;

public class ClinicianSet extends DbSet<Clinician, Integer> {
    @Override
    public void remove(Integer id) {
        objects.removeIf(c -> c.get_clinicianId() == id);
    }

    @Override
    public Clinician findById(Integer id) {
        for (Clinician clinician : objects) {
            if (clinician.get_clinicianId() == id)
                return clinician;
        }

        return null;
    }

    @Override
    public void add(Clinician entity) {
        if (findById(entity.get_clinicianId()) != null)
            throw new IllegalArgumentException("Clinician ID already exists");

        if (Context.Clinics.findById(entity.get_clinicId()) == null)
            throw new IllegalArgumentException("Clinic ID does not exist");

        objects.add(entity);
    }

    @Override
    public List<Clinician> getAll() {
        return objects;
    }
}
