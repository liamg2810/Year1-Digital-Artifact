package liam.mmu.data.models;

public class Client {
    private int _clientId;
    private String _companyName;

    public Client(int _clientId, String _companyName) {
        this._clientId = _clientId;
        this._companyName = _companyName;
    }

    public int get_clientId() {
        return _clientId;
    }


}
