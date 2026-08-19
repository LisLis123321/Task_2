import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.junit.Test;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.is;
import static io.restassured.RestAssured.given;

public class CreateUserTest extends BaseTest {

    private String requestBody;
    private String expectedMessage;

    @Test
    @Step("Создание пользователя")
    public void createUniqueUser() {
        String email = randomEmail();
        String password = randomPassword();
        String name = randomName();

        Response response = registerUser(email, password, name);

        this.token = response.path("accessToken");
        response.then().statusCode(200);

        Boolean success = response.path("success");
        String responseName = response.path("user.name");
        String responseEmail = response.path("user.email");

        assertThat(success).isTrue();
        assertThat(responseName).isNotEmpty();
        assertThat(responseEmail).isNotEmpty();
    }


    @Test
    @Step("Попытка создания уже зарегистрированного пользователя")
    public void createUserWhoIsAlreadyRegistered() {
        String email = randomEmail();
        String password = randomPassword();
        String name = randomName();

        Response firstUser = registerUser(email, password, name);
        this.token = firstUser.path("accessToken"); // теперь @After его удалит
        firstUser.then().statusCode(200);

        given()
                .contentType("application/json")
                .body(String.format("{\"email\":\"%s\",\"password\":\"%s\",\"name\":\"%s\"}",
                        email, password, name))
                .post(CREATE_USER_API)
                .then()
                .statusCode(403)
                .body("success", is(false))
                .body("message", is("User already exists"));
    }

    @Test
    @Step("Создание пользователя без одного из обязательных полей")
    public void createUserWithoutOneRequiredField() {
        String[][] missingFieldsData = {
                {"{\"password\":\"" + randomPassword() + "\",\"name\":\"" + randomName() + "\"}"},
                {"{\"email\":\"" + randomEmail() + "\",\"name\":\"" + randomName() + "\"}"},
                {"{\"email\":\"" + randomEmail() + "\",\"password\":\"" + randomPassword() + "\"}"}
        };

        for (String[] row : missingFieldsData) {
            given()
                    .contentType("application/json")
                    .body(row[0])
                    .post(CREATE_USER_API)
                    .then()
                    .statusCode(403)
                    .body("success", is(false))
                    .body("message", is("Email, password and name are required fields"));
        }
    }
}
