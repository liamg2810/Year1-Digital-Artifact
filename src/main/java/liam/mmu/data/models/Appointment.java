package liam.mmu.data.models;

import liam.mmu.data.Context;
import liam.mmu.data.FormatHelper;

import java.time.Duration;
import java.util.Date;

/**
 * Represents a scheduled appointment between a {@link Clinician} and a {@link Patient}.
 */
public class Appointment {
    private int appointmentId;
    private int clinicianId;
    private Date date;
    private int patientId;
    private Duration duration;
    private AppointmentStatus status;

    public Appointment(int clinicianId, Date date, int patientId, Duration duration) {
        this.clinicianId = clinicianId;
        setDate(date);
        this.patientId = patientId;
        setDuration(duration);
        this.status = AppointmentStatus.SCHEDULED;
    }

    public int getAppointmentId() {
        return appointmentId;
    }

    public void setAppointmentId(int appointmentId) {
        if (this.appointmentId != 0) {
            throw new IllegalStateException("Appointment ID is already assigned");
        }
        if (appointmentId <= 0) {
            throw new IllegalArgumentException("Appointment ID must be positive");
        }
        this.appointmentId = appointmentId;
    }

    public int getClinicianId() {
        return clinicianId;
    }

    public void setClinicianId(int clinicianId) {
        this.clinicianId = clinicianId;
    }

    public Date getDate() {
        return new Date(date.getTime());
    }

    public void setDate(Date date) {
        if (date == null) {
            throw new IllegalArgumentException("Appointment date must not be null");
        }
        this.date = new Date(date.getTime());
    }

    public int getPatientId() {
        return patientId;
    }

    public void setPatientId(int patientId) {
        this.patientId = patientId;
    }

    public Duration getDuration() {
        return duration;
    }

    public void setDuration(Duration duration) {
        if (duration == null || duration.compareTo(Duration.ZERO) <= 0) {
            throw new IllegalArgumentException("Appointment duration must be positive");
        }
        this.duration = duration;
    }

    public AppointmentStatus getStatus() {
        return status;
    }

    public void setStatus(AppointmentStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Appointment status must not be null");
        }
        this.status = status;
    }

    @Override
    public String toString() {
        String clinicianRef = FormatHelper.formatReference(
                "Clinician", clinicianId, Context.clinicians, Clinician::getFullName);
        String patientRef = FormatHelper.formatReference(
                "Patient", patientId, Context.patients, Patient::getFullName);
        return "Appointment #%d | %s (%s) | Status: %s | %s | %s".formatted(
                appointmentId,
                FormatHelper.formatDateTime(date),
                FormatHelper.formatDuration(duration),
                status,
                clinicianRef,
                patientRef);
    }
}
