package restServicesTest.pojo;

public class EsiaCallback {

    private String code;
    private String state;

    public EsiaCallback(String code, String state) {
        this.code = code;
        this.state = state;
    }

    public String getCode() {
        return code;
    }

    public String getState() {
        return state;
    }
}
