package liam.mmu.data.sets;

import liam.mmu.data.Context;
import liam.mmu.data.DbSet;
import liam.mmu.data.models.Appointment;

import java.time.LocalDateTime;
import java.util.List;

public class AppointmentSet extends DbSet<Appointment, Integer> {

    @Override
    public void add(Appointment entity) {
        if (findById(entity.get_appointmentId()) != null)
            throw new IllegalArgumentException("Appointment ID already exists");

        if (isOverlappingDateForClinician(entity))
            throw new IllegalArgumentException("Appointment overlaps other appointment");

        if (Context.Clinicians.findById(entity.get_clinicianId()) == null)
            throw new IllegalArgumentException("Clinician ID not found");

        if (Context.Patients.findById(entity.get_patientId()) == null)
            throw new IllegalArgumentException("Patient ID not found");

        objects.add(entity);
    }

    @Override
    public List<Appointment> getAll() {
        return objects;
    }

    @Override
    public Appointment findById(Integer id) {
        for (Appointment appointment : objects) {
            if (appointment.get_appointmentId() == id)
                return appointment;
        }

        return null;
    }

    @Override
    public void remove(Integer id) {
        objects.removeIf(a -> a.get_appointmentId() == id);
    }

    private boolean isOverlappingDateForClinician(Appointment entity) {
        var instant = entity.get_date().toInstant();
        // Convert to instant then add duration to get end time
        var newEndDate = entity.get_date().toInstant().plus(entity.get_duration());

        for (Appointment appointment : objects) {
            // Skip appointments not assigned to our clinician
            if (appointment.get_clinicianId() != entity.get_clinicianId())
                continue;

            // Convert to instant then add duration to get end time
            var endDate = appointment.get_date().toInstant().plus(appointment.get_duration());

            if (instant.equals(appointment.get_date().toInstant()))
                return true;

            if (newEndDate.equals(endDate))
                return true;

            if (instant.isBefore(endDate) && instant.isAfter(appointment.get_date().toInstant()))
                return true;

            if (newEndDate.isBefore(endDate) && newEndDate.isAfter(appointment.get_date().toInstant()))
                return true;
        }

        return false;
    }
}
