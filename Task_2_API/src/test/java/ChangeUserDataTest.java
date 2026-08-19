import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.junit.Test;
import static org.assertj.core.api.Assertions.assertThat;
import static io.restassured.RestAssured.given;

public class ChangeUserDataTest extends BaseTest {


    @Test
    @Step("Изменение данных у авторизованного пользователя")
    public void changeClientDataWhenAuthorized() {
        String newEmail = randomEmail();
        String newName = randomName();

        String body = String.format("{\"email\":\"%s\",\"name\":\"%s\"}", newEmail, newName);

        createUserAndGetToken();

        Response response = given()
                .header("Authorization", token)
                .contentType("application/json")
                .body(body)
                .patch(CHANGE_CLIENT_DATA_API)
                .then()
                .statusCode(200)
                .extract().response();

        Boolean success = response.path("success");
        String email = response.path("user.email");
        String name = response.path("user.name");

        assertThat(email).isEqualTo(newEmail);
        assertThat(name).isEqualTo(newName);
        assertThat(success).isTrue();

    }

    @Test
    @Step("Изменение данных у неавторизованного пользователя")
    public void changeClientDataWhenNotAuthorized() {
        String newEmail = randomEmail();
        String newName = randomName();

        String body = String.format("{\"email\":\"%s\",\"name\":\"%s\"}", newEmail, newName);

        Response response = given()
                .contentType("application/json")
                .body(body)
                .patch(CHANGE_CLIENT_DATA_API)
                .then()
                .statusCode(401)
                .extract().response();

        Boolean success = response.path("success");
        String message = response.path("message");

        assertThat(message).isEqualTo("You should be authorised");
        assertThat(success).isFalse();
    }
}
