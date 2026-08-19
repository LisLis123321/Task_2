package api.Test;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.example.AuthReq;
import org.example.ConfirmCheck;
import org.example.ConfirmInit;
import org.junit.jupiter.api.BeforeEach;
import api.Test.common.TestContext;
import api.Test.model.AuthData;

import java.io.InputStream;

public class BaseTest {

    protected String HOST_DBO = "https://test04.rshb.ru/";
    protected String deviceId = "ibrs-b76a4d62-85c0-4c21-8165-9b1ca60eceb9";
    protected String fingerprint =
            "PERldmljZU1vZGVsPlRFQ05PIEJHNjwvRGV2aWNlTW9kZWw+PERldmljZUlEPjdkNDJmZTMzZjA3MjYxZjwvRGV2aWNlSUQ+PE9TTm" +
                    "FtZT5BbmRyb2lkPC9PU05hbWU+PFNlcmlhbE51bWJlcj48L1NlcmlhbE51bWJlcj48QnVpbGQuRklOR0VSUFJJTlQ+VEVDT" +
                    "k8vQkc2LVJVL1RFQ05PLUJHNjoxMy9UUDFBLjIyMDYyNC4wMTQvMjQxMjA5VjIxNTp1c2VyL3JlbGVhc2Uta2V5czwvQnVp" +
                    "bGQuRklOR0VSUFJJTlQ+PEJ1aWxkLk1BTlVGQUNUVVJFUj5URUNOTzwvQnVpbGQuTUFOVUZBQ1RVUkVSPjxCdWlsZC5CT09" +
                    "UTE9BREVSPjwvQnVpbGQuQk9PVExPQURFUj4=";

    protected final String postEsiaUrl = "https://esia-portal1.test.gosuslugi.ru/aas/oauth2/api/login";


    protected AuthData authData;


    // УПРОЩЕННЫЙ ВАРИАНТ ЧТЕНИЯ ФАЙЛА
    @BeforeEach
    protected void loadAuthData() throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        InputStream inputStream = getClass().getClassLoader().getResourceAsStream("Auth_Data_Recunov.json");
        if (inputStream == null) {
            inputStream = getClass().getClassLoader().getResourceAsStream("Auth_Data_Recunov");
        }
        if (inputStream == null) {
            throw new IllegalStateException("Файл Auth_Data_Recunov не найден в classpath!");
        }
        authData = mapper.readValue(inputStream, AuthData.class);
        if (authData == null || authData.getLogin() == null) {
            throw new IllegalStateException("Не удалось прочитать данные из файла");
        }
        System.out.println("AuthData загружен: " + authData.getLogin());
    }

    protected void ensureAuthenticated() {
        if (TestContext.cookies == null || TestContext.cookies.isEmpty()) {
            System.out.println("Сессия отсутствует. Выполняю ПОЛНУЮ автоматическую авторизацию (включая SMS)...");
            performFullLogin();
        }
    }


    private void performFullLogin() {
        // ШАГ 1: Первичный логин
        var authReq = createAuthReq();
        Response loginResponse = RestAssured.given()
                .log().all()
                .contentType("application/json")
                .body(authReq)
                .when()
                .post(HOST_DBO + "/b1/ib6/rest/v46/pwa/login");

        TestContext.cookies = loginResponse.getCookies();

        // ШАГ 2: Инициализация отправки SMS
        ConfirmInit init = new ConfirmInit("otp-meth-notice-sms");
        RestAssured.given()
                .contentType("application/json")
                .cookies(TestContext.cookies)
                .body(init)
                .post(HOST_DBO + "/b1/ib6/rest/v46/login/confirm/init");

        // ШАГ 3: Подтверждение SMS (используем тестовый код "12345")
        ConfirmCheck check = new ConfirmCheck("12345");
        Response checkResponse = RestAssured.given()
                .log().all()
                .contentType("application/json")
                .cookies(TestContext.cookies)
                .body(check)
                .post(HOST_DBO + "/b1/ib6/rest/v46/login/confirm/check");

        // Обновляем куки, если сервер прислал новые после успешного 2FA
        if (!checkResponse.getCookies().isEmpty()) {
            TestContext.cookies = checkResponse.getCookies();
        }

        System.out.println("Полная авторизация выполнена. Cookies сохранены в TestContext");
    }

    protected AuthReq createAuthReq() {
        return new AuthReq(authData.getApplicationUuid(),
                authData.getLanguageCode(),
                authData.getUniqueness(),
                authData.getClientSessionId(),
                authData.getLogin(),
                authData.getPassword()
        );
    }
}
//mvn allure:serve