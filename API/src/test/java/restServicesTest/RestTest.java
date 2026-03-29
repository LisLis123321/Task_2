package restServicesTest;

import io.restassured.response.Response;
import org.junit.jupiter.api.*;
import restServicesTest.helper.FieldAssertions;
import restServicesTest.model.ClientInfoResponse;
import restServicesTest.pojo.*;
import org.junit.jupiter.api.TestMethodOrder;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.UnsupportedEncodingException;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.MethodOrderer;

import static org.assertj.core.api.Assertions.assertThat;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class RestTest {

    private String HOST_DBO = "https://test04.rshb.ru/";
    private String deviceId = "ibrs-b76a4d62-85c0-4c21-8165-9b1ca60eceb9";
    private String esiaUrl;
    private String code;
    private String state;
    private Map<String, String> esiaCookies;
    private Map<String, String> cookies;
    private String postEsiaUrl = "https://esia-portal1.test.gosuslugi.ru/aas/oauth2/api/login";
    private String fingerprint =
            "PERldmljZU1vZGVsPlRFQ05PIEJHNjwvRGV2aWNlTW9kZWw+PERldmljZUlEPjdkNDJmZTMzZjA3MjYxZjwvRGV2aWNlSUQ+PE9TTm" +
                    "FtZT5BbmRyb2lkPC9PU05hbWU+PFNlcmlhbE51bWJlcj48L1NlcmlhbE51bWJlcj48QnVpbGQuRklOR0VSUFJJTlQ+VEVDT" +
                    "k8vQkc2LVJVL1RFQ05PLUJHNjoxMy9UUDFBLjIyMDYyNC4wMTQvMjQxMjA5VjIxNTp1c2VyL3JlbGVhc2Uta2V5czwvQnVp" +
                    "bGQuRklOR0VSUFJJTlQ+PEJ1aWxkLk1BTlVGQUNUVVJFUj5URUNOTzwvQnVpbGQuTUFOVUZBQ1RVUkVSPjxCdWlsZC5CT09" +
                    "UTE9BREVSPjwvQnVpbGQuQk9PVExPQURFUj4=";


    @Test
    @Order(1)
    void loginTest() {

        AuthReq authReq = new AuthReq(
                "201109051146483120000-f38a8bfa5fcffe28",
                "ru",
                "",
                "571B0327A3ADFE1D3031DF9A4C0373B91003E3B6804CB3263FFD071992D16302",
                "SwBSAFkANwA1ADMAMgAwADYANAA=",
                "UQBXADMANABlAHIAJQBeAA=="
        );

        Response response = given()
                .log().all()
                .contentType("application/json")
                .body(authReq)
                .when()
                .post(HOST_DBO + "/b1/ib6/rest/v46/pwa/login");

        cookies = response.getCookies();

        System.out.println("Login successful! Cookies: " + cookies);

        assertThat(cookies).as("Куки не должны быть пустыми").isNotEmpty();
        assertThat(cookies).as("Куки должен содержать token").containsKey("token");
        assertThat(cookies).as("Куки должен содержать JSESSIONID").containsKey("JSESSIONID");
    }

    @Test
    @Order(2)
    void confirmInit() {

        if (cookies == null || cookies.isEmpty()) {
            throw new IllegalStateException("loginTest must be run first");
        }
        ConfirmInit init = new ConfirmInit("otp-meth-notice-sms");

        Response response = given()
                .log().all()
                .when()
                .contentType("application/json")
                .cookies(cookies)
                .body(init)
                .post(HOST_DBO + "b1/ib6/rest/v46/login/confirm/init")
                .then()
                .log().all()
                .statusCode(200)
                .extract().response();

        String errorCode = response.path("errorCode");
        assertThat(errorCode)
                .as("ErrorCode должен быть пустым при успешном запросе")
                .isIn(null, "null");

        String errors = response.path("status.code");
        assertThat(errors)
                .as("Статус код должен быть ок")
                .isEqualTo("ok");


        Map<String, String> newCookies = response.getCookies();
        if (!newCookies.isEmpty()) {
            cookies = newCookies;
            System.out.println("confirmInit: cookies = " + cookies);
        } else {
            System.out.println("confirmInit: no new cookies, keeping existing");
        }
    }


    @Test
    @Order(3)
    void confirmCheck() {
        if (cookies == null || cookies.isEmpty()) {
            throw new IllegalStateException("loginTest must be run first");
        }
        ConfirmCheck confirmCheck = new ConfirmCheck("12345");
        Response response = given()
                .log().all()
                .contentType("application/json")
                .cookies(cookies)
                .body(confirmCheck)
                .post(HOST_DBO + "b1/ib6/rest/v46/login/confirm/check")
                .then()
                .log().all()
                .statusCode(200)
                .body("errorCode", not(emptyString()))
                .extract().response();
        Map<String, String> newCookies = response.getCookies();
        if (!newCookies.isEmpty()) {
            cookies = newCookies;
            System.out.println("confirmInit: cookies = " + cookies);
        } else {
            System.out.println("confirmInit: no new cookies, keeping existing");
        }
    }

    @Test
    @Order(4)
    void getClientInfo() {

        if (cookies == null || cookies.isEmpty()) {
            throw new IllegalStateException("loginTest must be run first");
        }
        Response response = given()
                .log().all()
                .contentType("application/json")
                .cookies(cookies)
                .get(HOST_DBO + "b1/ib6/rest/v46/getClientInfo")
                .then()
                .log().all()
                .statusCode(200)
                .body("surname", not(emptyString()))
                .extract().response();

        ClientInfoResponse client = response.as(ClientInfoResponse.class);
        FieldAssertions.assertFieldsNotNull(client,
                "id", "name", "secondname", "surname", "birthday", "gender",
                "cdiId", "email", "mobileTelephone", "authTelephone", "inn",
                "passportSeries", "passportNumber");

        assertThat(client.getBranch()).as("brunch не должен быть null").isNotNull();
        FieldAssertions.assertFieldsNotNull(client.getBranch(), "id", "name", "code");

        assertThat(client.getClientsSettings()).as("clientsSettings не должен быть null").isNotNull();
        FieldAssertions.assertFieldsNotNull(client.getClientsSettings(),
                "inn", "smsAuthentication", "greeting");
    }

    @Test
    @Order(5)
    void getClientWalletSearch() {

        if (cookies == null || cookies.isEmpty()) {
            throw new IllegalStateException("loginTest must be run first");
        }
       Response response =  given()
                .log().all()
                .contentType("application/json")
                .cookies(cookies)
                .get(HOST_DBO + "api/digital-ruble/v1/client/wallet/search?deviceId=" + deviceId + "&" + fingerprint)
                .then()
                .log().all()
                .statusCode(200)
                .body("clientStatus", not(emptyString()))
                .extract().response();

        String errors = response.path("status.code");
        assertThat(errors).isEqualTo("ok");
    }


    @Test
    @Order(6)
    void esiaAuth() {
        if (cookies == null || cookies.isEmpty()) {
            throw new IllegalStateException("loginTest must be run first");
        }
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
    @Order(7)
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


        EsiaLogin esiaLogin = new EsiaLogin("aksenovaeo@tutamail.com", "4HQAWIN1_10f");

        Response response = given()
                .log().all()
                .contentType("application/json")
                .cookies(cookies)
                .body(esiaLogin)
                .post(postEsiaUrl.trim())
                .then()
                .log().all()
                .statusCode(200)
                .body("redirect_url", not(emptyString()))
                .extract().response();

        esiaCookies = response.getCookies();
        if (!esiaCookies.isEmpty()) {
            System.out.println("esiaLoginIfNeed: esiaCookies = " + esiaCookies);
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
    @Order(8)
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
    @Order(10)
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
                .body("code", not(emptyString()))
                .extract().response();

        Map<String, String> newCookies = response.getCookies();
        if (!newCookies.isEmpty()) {
            cookies = newCookies;
            System.out.println("confirmInit: cookies = " + cookies);
        } else {
            System.out.println("confirmInit: no new cookies, keeping existing");
        }
    }
}

