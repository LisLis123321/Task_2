package org.example;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class CommonLocators {

    private final WebDriverWait wait;

    @FindBy(xpath = ".//button[text() = 'Войти в аккаунт']")
    private WebElement enterAccountButton;

    public CommonLocators(WebDriver driver, WebDriverWait wait) {
        PageFactory.initElements(driver, this);
        this.wait = wait;
    }

    public void clickEnterAccount() {
        wait.until(ExpectedConditions.visibilityOf(enterAccountButton));
        enterAccountButton.click();
    }

    public WebElement getEnterAccountButton() {
        return enterAccountButton;
    }
}
