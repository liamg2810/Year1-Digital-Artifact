package liam.mmu.data.models;

import java.time.Duration;
import java.util.Date;

public class Appointment {
    private int _appointmentId;
    private int _clinicianId;
    private Date _date;
    private int _patientId;
    private Duration _duration;

    public Appointment(int _appointmentId, int _clinicianId, Date _date, int _patientId, Duration _duration) {
        this._appointmentId = _appointmentId;
        this._clinicianId = _clinicianId;
        this._date = _date;
        this._patientId = _patientId;
        this._duration = _duration;
    }

    public int get_appointmentId() {
        return _appointmentId;
    }

    public Date get_date() {
        return _date;
    }

    public int get_clinicianId() {
        return _clinicianId;
    }

    public int get_patientId() {
        return _patientId;
    }

    public Duration get_duration() {
        return _duration;
    }
}
