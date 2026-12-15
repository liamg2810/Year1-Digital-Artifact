package liam.mmu.data;

import liam.mmu.data.models.Appointment;
import liam.mmu.data.models.Client;
import liam.mmu.data.models.Clinic;
import liam.mmu.data.models.Clinician;
import liam.mmu.data.models.Manager;
import liam.mmu.data.models.Patient;
import liam.mmu.data.sets.AppointmentSet;
import liam.mmu.data.sets.ClientSet;
import liam.mmu.data.sets.ClinicSet;
import liam.mmu.data.sets.ClinicianSet;
import liam.mmu.data.sets.ManagerSet;
import liam.mmu.data.sets.PatientSet;

/**
 * In-memory data context holding all entity sets for the application.
 */
public final class Context {
    public static final DbSet<Client, Integer> clients = new ClientSet();
    public static final DbSet<Manager, Integer> managers = new ManagerSet();
    public static final DbSet<Clinic, Integer> clinics = new ClinicSet();
    public static final DbSet<Patient, Integer> patients = new PatientSet();
    public static final DbSet<Clinician, Integer> clinicians = new ClinicianSet();
    public static final DbSet<Appointment, Integer> appointments = new AppointmentSet();

    private Context() {
    }

    /**
     * Clears all entity sets and resets their auto-increment ID counters.
     */
    public static void reset() {
        appointments.clear();
        clinicians.clear();
        clinics.clear();
        patients.clear();
        managers.clear();
        clients.clear();
    }
}
