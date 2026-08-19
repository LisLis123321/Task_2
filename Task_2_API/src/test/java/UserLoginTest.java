import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class UserLoginTest extends BaseTest {

    @Test
    @Step("Логин по зарегистрированным пользователем")

    public void loginOnCreateUser() {
        String email = randomEmail();
        String password = randomPassword();
        String name = randomName();

        Response register = registerUser(email, password, name);
        this.token = register.path("accessToken"); // для очистки в @After
        register.then().statusCode(200);

        loginUser(email, password)
                .then()
                .statusCode(200)
                .body("success", is(true))
                .body("user.email", equalTo(email))
                .body("user.name", equalTo(name));
    }
    @Test
    @Step("Логин с некорректными логин/паролем пользователя")
    public void loginWithIncorrectLoginOrPassword() {
        String email = randomEmail();
        String password = randomPassword();

        Response register = registerUser(email, password, randomName());
        this.token = register.path("accessToken");
        register.then().statusCode(200);

        String[][] incorrectData = {
                {"{\"email\":\"" + email + "\",\"password\":\"wrong-password-123\"}"},
                {"{\"email\":\"" + randomEmail() + "\",\"password\":\"" + password + "\"}"}
        };

        for (String[] row : incorrectData) {
            given()
                    .contentType("application/json")
                    .body(row[0])
                    .post(LOGIN_USER_API)
                    .then()
                    .statusCode(401)
                    .body("success", is(false))
                    .body("message", is("email or password are incorrect"));
        }
    }
}
