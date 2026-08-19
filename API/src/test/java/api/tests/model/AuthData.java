package api.Test.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public class AuthData {

    @JsonProperty("applicationUuid")
    private String applicationUuid;

    @JsonProperty("languageCode")
    private String languageCode;

    @JsonProperty("uniqueness")
    private String uniqueness;

    @JsonProperty("clientSessionId")
    private String clientSessionId;

    @JsonProperty("login")
    private String login;

    @JsonProperty("password")
    private String password;

    // Геттеры (обязательно нужны, чтобы Jackson мог прочитать данные)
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

