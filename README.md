# Appointment Management System

This system is an in-memory appointment management system where users can manage clients, managers, patients, clinics, clinicians, and book, reschedule, cancel, or search appointments.

Patients are assigned a manager who belongs to a client.

Appointments are carried out by clinicians who work in a clinic.

## Tests

- **Automated unit tests:** 101 out of 101 tests pass (across 17 JUnit test suites).
- **Manual tests:** 10 manual test cases were carried out in `TestPlan.xlsx` — in Run 1, 6 passed and 4 failed; in Run 2, all 4 failed cases were retested and passed.

## Running the Project

### Run the application

On Windows (PowerShell / CMD):

```powershell
.\gradlew.bat run --console=plain
```

On macOS / Linux:

```bash
./gradlew run --console=plain
```

### Run the unit tests

On Windows (PowerShell / CMD):

```powershell
.\gradlew.bat test
```

On macOS / Linux:

```bash
./gradlew test
```
