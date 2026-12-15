package liam.mmu.data.sets;

import liam.mmu.data.DbSet;
import liam.mmu.data.models.Patient;

import java.util.List;

public class PatientSet extends DbSet<Patient, Integer> {

    @Override
    public List<Patient> getAll() {
        return objects;
    }

    @Override
    public Patient findById(Integer id) {
        for (Patient patient : objects) {
            if (patient.get_patientId() == id)
                return patient;
        }

        return null;
    }

    @Override
    public void add(Patient entity) {
        if (findById(entity.get_patientId()) != null)
            throw new IllegalArgumentException("Patient ID already exists.");

        objects.add(entity);
    }

    @Override
    public void remove(Integer id) {
        objects.removeIf(p -> p.get_patientId() == id);
    }
}
