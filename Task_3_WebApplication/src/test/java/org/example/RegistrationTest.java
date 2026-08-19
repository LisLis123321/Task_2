import org.example.CommonLocatorsPage;
import org.junit.jupiter.api.Assertions;
import org.example.RegistrationPage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

import java.util.UUID;


public class RegistrationTest extends BaseTest {

    RegistrationPage registration;
    CommonLocatorsPage commonLocatorsPage;


    @BeforeEach
    void initPage() {
        registration = new RegistrationPage(driver, wait);
        commonLocatorsPage = new CommonLocatorsPage(driver, wait);
    }

    @Test
    public void checkRegistration() {
        String uniqueId = UUID.randomUUID().toString().substring(0, 8);
        String name = "User" + uniqueId;
        String email = "user" + uniqueId + "@test.com";
        String password = "Password" + uniqueId;

        registration.clickOnEnterAccountButton();
        registration.clickOnRegisterButtonOnMainPage();
        registration.fillFieldsNameEmailPasswordOnRegisterPage(name, email, password);
        registration.clickOnRegisterButtonOnRegisterPage();

        Assertions.assertTrue(commonLocatorsPage.waitHeadingEnterOnLoginPage().isEnabled());

    }

    @ParameterizedTest
    @CsvFileSource(
            resources = "/PasswordDoc.csv",
            numLinesToSkip = 1,
            delimiter = ','
    )
    void fillFieldsOfOrderForm(String password, String expectedResult) {

        String uniqueId = UUID.randomUUID().toString().substring(0, 8);
        String email = "user" + uniqueId + "@test.com";
        String name = "User" + uniqueId;

        registration.clickOnEnterAccountButton();
        registration.clickOnRegisterButtonOnMainPage();
        registration.fillFieldsNameEmailPasswordOnRegisterPage(name, email, password);
        registration.clickOnRegisterButtonOnRegisterPage();


        if ("success".equals(expectedResult)) {
            Assertions.assertTrue(commonLocatorsPage.waitHeadingEnterOnLoginPage().isDisplayed(),
                    "При валидных данных ошибок быть не должно");

        } else
            Assertions.assertTrue(registration.waitSpecificValidatorMessage().isEnabled(),
                    "Некорректный пароль");
    }
}


