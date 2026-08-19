package api.Test.model;

public class EsiaLogin {

    public String getLogin() {
        return login;
    }

    public String getPassword() {
        return password;
    }

    public EsiaLogin(String login, String password) {
        this.login = login;
        this.password = password;
    }

    private String login;
    private String password;


}
