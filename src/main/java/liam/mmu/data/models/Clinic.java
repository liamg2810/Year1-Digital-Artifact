package liam.mmu.data.models;

public class Clinic {
    private int _clinicId;
    private String _location;

    public Clinic(int _clinicId, String _location) {
        this._clinicId = _clinicId;
        this._location = _location;
    }

    public int get_clinicId() {
        return _clinicId;
    }
}
