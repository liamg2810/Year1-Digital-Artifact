package liam.mmu.data.models;

public class Patient {
    private int _patientId;
    private int _managerId;
    private String _firstName;
    private String _lastName;

    public Patient(int _patientId, int _managerId, String _firstName, String _lastName) {
        this._patientId = _patientId;
        this._managerId = _managerId;
        this._firstName = _firstName;
        this._lastName = _lastName;
    }

    public int get_patientId() {
        return _patientId;
    }

    public String getFullName() {
        return "%s %s".formatted(_firstName, _lastName);
    }
}
