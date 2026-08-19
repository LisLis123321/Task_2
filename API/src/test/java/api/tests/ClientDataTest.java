package api.Test;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.junit.jupiter.api.*;

import api.Test.helper.FieldAssertions;
import api.Test.model.ClientInfoResponse;

import static api.Test.common.TestContext.cookies;
import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class ClientDataTest extends BaseTest {

    // ✅ ДОБАВЛЕН: Автоматическая авторизация перед каждым тестом
    @BeforeEach
    void setUp() throws Exception {
        super.loadAuthData();      // Загружаем данные
        ensureAuthenticated();     // Выполняем полную авторизацию
    }

    @Test
    @Order(1)
    @Step("1. Запрос детальной информации о клиенте")
    void getClientInfo() {

        Response response = given()
                .log().all()
                .contentType("application/json")
                .cookies(cookies)
                .get(HOST_DBO + "/b1/ib6/rest/v46/getClientInfo")
                .then()
                .log().all()
                .statusCode(200)
                .body("surname", not(emptyString()))
                .extract().response();

        ClientInfoResponse client = response.as(ClientInfoResponse.class);
        FieldAssertions.assertFieldsNotNull(client,
                "id", "name", "secondname", "surname", "birthday", "gender",
                "cdiId", "mobileTelephone", "authTelephone", "inn",
                "passportSeries", "passportNumber");

        assertThat(client.getBranch()).as("brunch не должен быть null").isNotNull();
        FieldAssertions.assertFieldsNotNull(client.getBranch(), "id", "name", "code");

        assertThat(client.getClientsSettings()).as("clientsSettings не должен быть null").isNotNull();
        FieldAssertions.assertFieldsNotNull(client.getClientsSettings(),
                "inn", "smsAuthentication", "greeting");
    }

    @Test
    @Order(2)
    @Step("2. Поиск цифрового кошелька клиента по deviceId и fingerprint")
    void getClientWalletSearch() {

        Response response = given()
                .log().all()
                .contentType("application/json")
                .cookies(cookies)

                .queryParam("deviceId", deviceId)
                .queryParam("fingerprint", fingerprint)
                .get(HOST_DBO + "api/digital-ruble/v1/client/wallet/search")
                .then()
                .log().all()
                .statusCode(200)
                .body("clientStatus", not(emptyString()))
                .body("clientStatus", equalTo("Active"))
                .extract().response();

        String errors = response.path("status.code");
        assertThat(errors).isEqualTo("ok");
    }
}
