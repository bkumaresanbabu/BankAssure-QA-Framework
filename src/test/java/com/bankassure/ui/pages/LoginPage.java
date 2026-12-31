package com.bankassure.ui.pages;

import com.bankassure.config.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {

    private static final By USERNAME = By.name("username");
    private static final By PASSWORD = By.name("password");
    private static final By LOGIN_BUTTON = By.cssSelector("input[value='Log In']");
    private static final By ERROR = By.cssSelector("#rightPanel p.error");
    private static final By REGISTER_LINK = By.linkText("Register");
    private static final By LOGOUT_LINK = By.linkText("Log Out");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage open() {
        driver.get(ConfigReader.get("ui.base.url") + "/index.htm");
        return this;
    }

    public void login(String username, String password) {
        type(USERNAME, username);
        type(PASSWORD, password);
        click(LOGIN_BUTTON);
    }

    public String errorMessage() {
        return text(ERROR);
    }

    public boolean isLoggedIn() {
        return isDisplayed(LOGOUT_LINK);
    }

    public void logout() {
        click(LOGOUT_LINK);
    }

    public void goToRegister() {
        click(REGISTER_LINK);
    }
}
