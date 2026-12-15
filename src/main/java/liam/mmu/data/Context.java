package liam.mmu.data;

import liam.mmu.data.models.*;
import liam.mmu.data.sets.*;

public class Context {
    public static DbSet<Client, Integer> Clients = new ClientSet();
    public static DbSet<Manager, Integer> Managers = new ManagerSet();
    public static DbSet<Clinic, Integer> Clinics = new ClinicSet();
    public static DbSet<Patient, Integer> Patients = new PatientSet();
    public static DbSet<Clinician, Integer> Clinicians = new ClinicianSet();
    public static DbSet<Appointment, Integer> Appointments = new AppointmentSet();
}
