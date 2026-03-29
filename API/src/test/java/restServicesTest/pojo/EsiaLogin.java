package restServicesTest.pojo;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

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
