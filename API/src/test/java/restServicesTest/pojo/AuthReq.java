package restServicesTest.pojo;

public class AuthReq {

    private String applicationUuid;
    private String languageCode;
    private String uniqueness;
    private String clientSessionId;
    private String login;
    private String password;


    public AuthReq(String applicationUuid, String languageCode, String uniqueness, String clientSessionId, String login, String password) {
        this.applicationUuid = applicationUuid;
        this.languageCode = languageCode;
        this.uniqueness = uniqueness;
        this.clientSessionId = clientSessionId;
        this.login = login;
        this.password = password;
    }


    public String getApplicationUuid() {
        return applicationUuid;
    }

    public String getLanguageCode() {
        return languageCode;
    }

    public String getUniqueness() {
        return uniqueness;
    }

    public String getClientSessionId() {
        return clientSessionId;
    }

    public String getLogin() {
        return login;
    }

    public String getPassword() {
        return password;
    }


}
