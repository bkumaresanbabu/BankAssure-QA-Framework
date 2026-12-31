package com.bankassure.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.util.Map;

public class RegisterPage extends BasePage {

    private static final By REGISTER_BUTTON = By.cssSelector("input[value='Register']");
    private static final By WELCOME_TEXT = By.cssSelector("#rightPanel p");
    private static final By FIELD_ERRORS = By.cssSelector("#customerForm span.error");

    public RegisterPage(WebDriver driver) {
        super(driver);
    }

    /**
     * Fills the form. Keys are the field ids on the page, for example
     * "customer.firstName", "customer.username", "repeatedPassword".
     */
    public void register(Map<String, String> fields) {
        fields.forEach((id, value) -> type(By.id(id), value));
        click(REGISTER_BUTTON);
    }

    public String welcomeText() {
        return text(WELCOME_TEXT);
    }

    public int fieldErrorCount() {
        return (int) driver.findElements(FIELD_ERRORS).stream()
                .filter(e -> !e.getText().isBlank())
                .count();
    }
}
