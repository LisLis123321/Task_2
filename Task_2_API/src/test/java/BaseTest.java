import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import java.util.UUID;
import static io.restassured.RestAssured.given;

public class BaseTest {

    protected static String CREATE_USER_API = "/api/auth/register";
    protected static String DELETE_USER_API = "/api/auth/user";
    protected static String LOGIN_USER_API = "/api/auth/login";
    protected static String CHANGE_CLIENT_DATA_API = "/api/auth/user";
    protected static String CREATE_ORDER_API = "/api/orders";
    protected static String GET_INGREDIENTS_API = "/api/ingredients";
    protected static String GET_USER_ORDERS_API = "/api/orders";


    protected String token;

    @Before
    public void setUp() {
        RestAssured.baseURI = "https://qa-stellarburgers.education-services.ru";
    }

    protected String randomEmail() {
        return "autotest-" + UUID.randomUUID().toString().substring(0, 8) + "@yandex.ru";
    }

    protected String randomName() {
        return "User_" + UUID.randomUUID().toString().substring(0, 5);
    }

    protected String randomPassword() {
        return "pass_" + UUID.randomUUID().toString().substring(0, 8);
    }

    @Step("Регистрация пользователя")
    protected Response registerUser(String email, String password, String name) {
        String body = String.format("{\"email\":\"%s\",\"password\":\"%s\",\"name\":\"%s\"}",
                email, password, name);

        return given()
                .contentType(ContentType.JSON)
                .body(body)
                .post(CREATE_USER_API)
                .then()
                .extract()
                .response();
    }

    @Step("Создание уникального пользователя и получение токена")
    protected String createUserAndGetToken() {
        String requestBody = String.format(
                "{\"email\":\"%s\",\"password\":\"%s\",\"name\":\"%s\"}",
                randomEmail(), randomPassword(), randomName()
        );

        Response response = given()
                .contentType(ContentType.JSON)
                .body(requestBody)
                .post(CREATE_USER_API);

        this.token = response.path("accessToken");
        response.then().statusCode(200);

        return this.token;
    }

    @Step("Логин пользователя")
    protected Response loginUser(String email, String password) {
        String body = String.format("{\"email\":\"%s\",\"password\":\"%s\"}", email, password);

        return given()
                .contentType(ContentType.JSON)
                .body(body)
                .post(LOGIN_USER_API)
                .then()
                .extract()
                .response();
    }

    @After
    @Step("Удаление пользователя после теста")
    public void cleanupUser() {
        if (token != null) {
            given()
                    .header("Authorization", token)
                    .delete(DELETE_USER_API)
                    .then()
                    .statusCode(202);
        }
    }
}



