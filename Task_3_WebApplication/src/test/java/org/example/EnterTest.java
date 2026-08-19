import org.example.CommonLocatorsPage;
import org.example.EnterPage;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


public class EnterTest extends BaseTest {

    EnterPage enterPage;
    CommonLocatorsPage commonLocatorsPage;


    @BeforeEach
    void initPage() {
        enterPage = new EnterPage(driver, wait);
        commonLocatorsPage = new CommonLocatorsPage(driver, wait);
    }

    @Test
    public void checkEnterUsedEnterAccountButton() {
        commonLocatorsPage.clickEnterAccount();
        enterPage.fillLoginFields();
        commonLocatorsPage.clickOnEnterLoginButton();
        commonLocatorsPage.waitPlaceAnOrderButtonWhenAuth();
        Assertions.assertTrue(commonLocatorsPage.getPlaceAnOrderButton().isEnabled());
    }

    @Test
    public void checkEnterUsedPersonalAccountButton() {
        enterPage.clickOnPersonalAccountButton();
        enterPage.fillLoginFields();
        commonLocatorsPage.clickOnEnterLoginButton();
        commonLocatorsPage.waitPlaceAnOrderButtonWhenAuth();
        Assertions.assertTrue(commonLocatorsPage.getPlaceAnOrderButton().isEnabled());
    }

    @Test
    public void checkEnterUsedRegisterButton() {
        commonLocatorsPage.clickEnterAccount();
        commonLocatorsPage.clickRegistrationButtonOnMainPage();
        enterPage.clickOnEnterButtonAfterClickRegisterOrRecovery();
        enterPage.fillLoginFields();
        commonLocatorsPage.clickOnEnterLoginButton();
        commonLocatorsPage.waitPlaceAnOrderButtonWhenAuth();
        Assertions.assertTrue(commonLocatorsPage.getPlaceAnOrderButton().isEnabled());
    }

    @Test
    public void checkEnterUsedRecoverThePasswordButton() {
        commonLocatorsPage.clickEnterAccount();
        enterPage.clickOnRecoverThePasswordButton();
        enterPage.clickOnEnterButtonAfterClickRegisterOrRecovery();
        enterPage.fillLoginFields();
        commonLocatorsPage.clickOnEnterLoginButton();
        commonLocatorsPage.waitPlaceAnOrderButtonWhenAuth();
        Assertions.assertTrue(commonLocatorsPage.getPlaceAnOrderButton().isEnabled());
    }
}
