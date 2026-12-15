package liam.mmu.data.sets;

import liam.mmu.data.Context;
import liam.mmu.data.models.Appointment;
import liam.mmu.data.models.AppointmentStatus;

import java.time.Instant;

/**
 * In-memory set of {@link Appointment} entities with clinician and patient overlap prevention.
 */
public class AppointmentSet extends AutoIncrementDbSet<Appointment> {

    public AppointmentSet() {
        super("Appointment", Appointment::getAppointmentId, Appointment::setAppointmentId);
    }

    @Override
    protected void validateBeforeAdd(Appointment entity) {
        validateReferencesAndSchedule(entity);
    }

    /**
     * Validates that the clinician and patient exist and that the appointment does not overlap
     * any other appointment for either the clinician or the patient.
     *
     * @param candidate appointment to validate
     */
    public void validateReferencesAndSchedule(Appointment candidate) {
        if (Context.clinicians.findById(candidate.getClinicianId()) == null) {
            throw new IllegalArgumentException("Clinician ID not found");
        }
        if (Context.patients.findById(candidate.getPatientId()) == null) {
            throw new IllegalArgumentException("Patient ID not found");
        }

        if (candidate.getStatus() == AppointmentStatus.CANCELLED) {
            return;
        }

        Instant newStart = candidate.getDate().toInstant();
        Instant newEnd = newStart.plus(candidate.getDuration());

        for (Appointment existing : objects) {
            if (existing.getStatus() == AppointmentStatus.CANCELLED) {
                continue;
            }
            if (candidate.getAppointmentId() != 0 && existing.getAppointmentId() == candidate.getAppointmentId()) {
                continue;
            }
            Instant existingStart = existing.getDate().toInstant();
            Instant existingEnd = existingStart.plus(existing.getDuration());

            if (!intervalsOverlap(newStart, newEnd, existingStart, existingEnd)) {
                continue;
            }
            if (existing.getClinicianId() == candidate.getClinicianId()) {
                throw new IllegalArgumentException("Appointment overlaps another appointment for this clinician");
            }
            if (existing.getPatientId() == candidate.getPatientId()) {
                throw new IllegalArgumentException("Appointment overlaps another appointment for this patient");
            }
        }
    }

    private boolean intervalsOverlap(Instant startA, Instant endA, Instant startB, Instant endB) {
        return startA.isBefore(endB) && startB.isBefore(endA);
    }
}
