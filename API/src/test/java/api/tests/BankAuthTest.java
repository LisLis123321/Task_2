package api.Test;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.example.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.TestMethodOrder;
import java.util.Map;
import org.junit.jupiter.api.MethodOrderer;

import static api.Test.common.TestContext.cookies;
import static org.assertj.core.api.Assertions.assertThat;
import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;


@Epic("Авторизация")
@Feature("Вход в мобильное приложение")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class BankAuthTest extends BaseTest {


    @Test
    @Order(1)
    @Step("1. Первичная авторизация пользователя по логину и паролю")
    void loginTest() {
        var authReq = createAuthReq();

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
    @Step("2. Инициализация отправки SMS-кода подтверждения")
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
                .post(HOST_DBO + "/b1/ib6/rest/v46/login/confirm/init")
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
    @Step("3. Подтверждение входа с помощью SMS-кода (завершение авторизации)")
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
            System.out.println("confirmCheck: cookies = " + cookies);
        } else {
            System.out.println("confirmInit: no new cookies, keeping existing");
        }
    }
}

