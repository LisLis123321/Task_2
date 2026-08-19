import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.junit.Test;
import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

public class CreateOrderTest extends BaseTest {

    @Step("Получение id первого ингредиента")
    public String getFirstIngredientId() {
        Response response = given()
                .contentType("application/json")
                .get(GET_INGREDIENTS_API)
                .then()
                .statusCode(200)
                .extract().response();

        return response.path("data[0]._id");
    }

    @Test
    @Step("Создание заказа авторизованным пользователем")
    public void createOrderWhenAuthorized() {
        createUserAndGetToken();
        String ingredient = getFirstIngredientId();

        String body = String.format("{\"ingredients\": [\"%s\"]}", ingredient);

        Response response = given()
                .header("Authorization", token)
                .contentType("application/json")
                .body(body)
                .post(CREATE_ORDER_API)
                .then()
                .statusCode(200)
                .extract().response();

        Boolean success = response.path("success");
        String name = response.path("name");
        Integer orderNumber = response.path("order.number");

        assertThat(success).isTrue();
        assertThat(name).isNotEmpty();
        assertThat(orderNumber).isNotZero();
    }

    @Test
    @Step("Создание заказа без авторизации")
    public void createOrderWhenNotAuthorized() {
        String ingredient = getFirstIngredientId();
        String body = String.format("{\"ingredients\": [\"%s\"]}", ingredient);

        Response response = given()
                .contentType("application/json")
                .body(body)
                .post(CREATE_ORDER_API)
                .then()
                .statusCode(200)   // ✅ заказ создаётся и без авторизации
                .extract().response();

        Boolean success = response.path("success");
        Integer orderNumber = response.path("order.number");

        assertThat(success).isTrue();
        assertThat(orderNumber).isNotZero();
    }

    @Test
    @Step("Создание заказа без ингредиентов (с авторизацией)")
    public void createOrderWithoutIngredients() {
        createUserAndGetToken();

        Response response = given()
                .header("Authorization", token)
                .contentType("application/json")
                .body("{}")
                .post(CREATE_ORDER_API)
                .then()
                .statusCode(400)
                .extract().response();

        Boolean success = response.path("success");
        String message = response.path("message");

        assertThat(success).isFalse();
        assertThat(message).isEqualTo("Ingredient ids must be provided");
    }

    @Test
    @Step("Создание заказа с некорректным id ингредиента")
    public void createOrderWithIncorrectIngredientId() {
        createUserAndGetToken();

        String body = "{\"ingredients\": [\"60d3b41abdacab0026a733c6\",\"6096466e4dc916e00276b2870\"]}";

        given()
                .header("Authorization", token)
                .contentType("application/json")
                .body(body)
                .post(CREATE_ORDER_API)
                .then()
                .statusCode(500);
    }
}