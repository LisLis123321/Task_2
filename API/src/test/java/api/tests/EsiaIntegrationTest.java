package api.Test;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.example.EsiaAuth;
import org.example.EsiaCallback;
import org.junit.jupiter.api.*;
import api.Test.model.EsiaLogin;
import java.io.UnsupportedEncodingException;
import java.util.Map;

import static api.Test.common.TestContext.esiaUrl;
import static org.hamcrest.Matchers.*;
import static io.restassured.RestAssured.given;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class EsiaIntegrationTest extends BaseTest {

    // ✅ ГЛАВНОЕ ДОБАВЛЕНИЕ: Автоматическая авторизация перед тестами ЕСИА
    @BeforeEach
    void setUp() throws Exception {
        super.loadAuthData();      // Загружаем данные
        ensureAuthenticated();     // Выполняем полную авторизацию
    }

    @Test
    @Order(1)
    @Step("1. Запрос URL для перенаправления на портал ЕСИА")
    void esiaAuth() {

        EsiaAuth esiaAuth = new EsiaAuth("DR_REGISTRATION");

        Response response = given()
                .log().all()
                .contentType("application/json")
                .cookies(cookies)
                .body(esiaAuth)
                .post(HOST_DBO + "api/digital-ruble/v1/client/esia/auth")
                .then()
                .log().all()
                .statusCode(200)
                .body("esiaUrl", not(emptyString()))
                .extract().response();

        esiaUrl = response.path("esiaUrl");
        System.out.println("Получен esiaUrl" + esiaUrl);


        state = EsiaAuth.extractQueryParam(esiaUrl, "state");
        System.out.println("Извлечен state: " + state);

        Map<String, String> newCookies = response.getCookies();
        if (!newCookies.isEmpty()) {
            cookies = newCookies;
            System.out.println("confirmInit: cookies = " + cookies);
        } else {
            System.out.println("confirmInit: no new cookies, keeping existing");

        }
    }

    @Test
    @Order(2)
    @Step("2. Отправка учетных данных в ЕСИА и попытка получения authorization code")
    void esiaLoginIfNeed() throws UnsupportedEncodingException {
        if (esiaUrl == null || esiaUrl.isEmpty()) {
            throw new IllegalStateException("esiaAuth must be run first to get esiaUrl");
        }
        String decodedEsiaUrl = java.net.URLDecoder.decode(esiaUrl, "UTF-8");
        System.out.println("Декодированный esiaUrl: " + decodedEsiaUrl);

        // Извлекаем параметры из URL
        String clientId = EsiaAuth.extractQueryParam(esiaUrl, "client_id");
        String redirectUri = EsiaAuth.extractQueryParam(esiaUrl, "redirect_uri");
        String responseType = EsiaAuth.extractQueryParam(esiaUrl, "response_type");
        state = EsiaAuth.extractQueryParam(esiaUrl, "state");

        System.out.println("client_id: " + clientId);
        System.out.println("redirect_uri: " + redirectUri);
        System.out.println("response_type: " + responseType);
        System.out.println("state: " + state);


        EsiaLogin esiaLogin = new EsiaLogin("+79780744993", "4HQAWIN1_10f");

        Response response = given()
                .log().all()
                .contentType("application/json")
                .cookies(cookies)
                .body(esiaLogin)
                .post(postEsiaUrl.trim())
                .then()
                .log().all()
                .statusCode(200)
                .extract().response();

        esiaCookies = response.getCookies();
        if (!esiaCookies.isEmpty()) {
            System.out.println("esiaLoginIfNeed: получены esiaCookies = " + esiaCookies);
        }

        // Проверяем, есть ли редирект с кодом
        String location = response.getHeader("Location");
        if (location != null && !location.isEmpty()) {
            System.out.println("Получен редирект после логина: " + location);

            // Извлекаем код и стейт из редиректа
            code = EsiaAuth.extractQueryParam(location, "code");
            state = EsiaAuth.extractQueryParam(location, "state");

            System.out.println("Код авторизации: " + code);
            System.out.println("State: " + state);
        }

    }

    @Test
    @Order(3)
    @Step("3. Обработка редиректа и финальное извлечение authorization code и state")
    void esiaGetCode() throws UnsupportedEncodingException {
        if (esiaUrl == null || esiaUrl.isEmpty()) {
            throw new IllegalStateException("esiaAuth must be run first to get esiaUrl");
        }

        // Если код уже получен — пропускаем
        if (code != null && !code.isEmpty()) {
            System.out.println("Код уже получен в esiaLoginIfNeed");
            return;
        }

        // Декодируем URL
        String decodedEsiaUrl = java.net.URLDecoder.decode(esiaUrl, "UTF-8");

        // Отправляем запрос с куками после логина
        Response response = given()
                .log().all()
                .redirects().follow(false)
                .cookies(esiaCookies)
                .get(decodedEsiaUrl)
                .then()
                .log().all()
                .extract().response();

        String location = response.getHeader("Location");
        if (location == null || location.isEmpty()) {
            throw new IllegalStateException("Location header not found");
        }

        System.out.println("Получен редирект: " + location);
        code = EsiaAuth.extractQueryParam(location, "code");
        state = EsiaAuth.extractQueryParam(location, "state");

        if (code == null || code.isEmpty()) {
            throw new IllegalStateException("Code not found in Location header!");
        }


        System.out.println("Получен код авторизации: " + code);
        System.out.println("Получен state: " + state);
    }

    @Test
    @Order(4)
    @Step("4. Отправка callback с code и state в банк для завершения авторизации")
    void esiaCallback() {

        EsiaCallback esiaCallback = new EsiaCallback(code, state);

        Response response = given()
                .log().all()
                .contentType("application/json")
                .cookies(cookies)
                .body(esiaCallback)
                .post(HOST_DBO + "api/digital-ruble/v1/client/esia/callback")
                .then()
                .log().all()
                .statusCode(200)
                .body("status.code", equalTo("ok"))
                .extract().response();

        Map<String, String> newCookies = response.getCookies();
        if (!newCookies.isEmpty()) {
            cookies = newCookies;
            System.out.println("esiaCallback: cookies обновлены = " + cookies);
        } else {
            System.out.println("esiaCallback: no new cookies, keeping existing");
        }
    }
}
