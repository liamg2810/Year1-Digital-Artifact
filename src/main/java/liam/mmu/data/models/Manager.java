package liam.mmu.data.models;

import java.util.UUID;

public class Manager {
    private String _managerId;
    private int _clientId;
    private String _firstName;
    private String _lastName;

    public Manager(int _clientId, String _firstName, String _lastName) {
        this._managerId = UUID.randomUUID().toString();
        this._clientId = _clientId;
        this._firstName = _firstName;
        this._lastName = _lastName;
    }

    public String getFullName() {
        return "%s %s".formatted(_firstName, _lastName);
    }

    public String get_managerId() {
        return _managerId;
    }

    public int get_clientId() {
        return _clientId;
    }
}
