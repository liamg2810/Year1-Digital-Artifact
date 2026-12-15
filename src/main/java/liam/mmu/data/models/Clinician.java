package liam.mmu.data.models;

public class Clinician {
    private final int _clinicianId;
    private final int _clinicId;
    private final String _firstName;
    private final String _lastName;

    public Clinician(int _clinicianId, int _clinicId, String _firstName, String _lastName) {
        this._clinicianId = _clinicianId;
        this._clinicId = _clinicId;
        this._firstName = _firstName;
        this._lastName = _lastName;
    }

    public String getFullName() {
        return "%s %s".formatted(_firstName, _lastName);
    }

    public int get_clinicianId() {
        return _clinicianId;
    }

    public int get_clinicId() {
        return _clinicId;
    }
}
