import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.junit.Test;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.is;

public class GetUserOrdersTest extends BaseTest {

    private String token;

    public String getIngredients() {
        Response response = given()
                .contentType("application/json")
                .get(GET_INGREDIENTS_API)
                .then()
                .extract().response();

        String ingredient = response.path("data[0]._id");
        return ingredient;
    }

    private Integer createOrder() {
        String body = "{\n" +
                "  \"ingredients\": [\"" + getIngredients() + "\"]\n" +
                "}";

        Response response = given()
                .header("Authorization", token)
                .contentType("application/json")
                .body(body)
                .post(CREATE_ORDER_API)
                .then()
                .statusCode(200)
                .extract()
                .response();

        return response.path("order.number");
    }

    @Test
    @Step("Получение списка заказов у авторизованного пользователя")
    public void getUserOrdersWhenAuthorized() {
        token = createUserAndGetToken();
        Integer first = createOrder();
        Integer second = createOrder();

        Response response = given()
                .header("Authorization", token)
                .get(GET_USER_ORDERS_API)   // константа с эндпоинтом из документации
                .then()
                .statusCode(200)
                .body("success", is(true))
                .extract()
                .response();

        List<Integer> numbers = response.jsonPath().getList("orders.number");
        assertThat(numbers).contains(first, second);
    }

    @Test
    @Step("Получение списка заказов у неавторизованного пользователя")
    public void getUserOrdersWhenNotAuthorized() {
        Response response = given()
                .get(GET_USER_ORDERS_API)
                .then()
                .statusCode(401)
                .extract().response();

        Boolean success = response.path("success");
        String message = response.path("message");

        assertThat(success).isFalse();
        assertThat(message).isEqualTo("You should be authorised");


    }
}
