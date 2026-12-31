package com.bankassure.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class OpenAccountPage extends BasePage {

    private static final By ACCOUNT_TYPE = By.id("type");
    private static final By FROM_ACCOUNT = By.id("fromAccountId");
    private static final By OPEN_BUTTON = By.cssSelector("input[value='Open New Account']");

    private static final By RESULT_TITLE = By.cssSelector("#openAccountResult h1.title");
    private static final By NEW_ACCOUNT_ID = By.id("newAccountId");

    public OpenAccountPage(WebDriver driver) {
        super(driver);
    }

    /** @param type "CHECKING" or "SAVINGS" */
    public void openAccount(String type) {
        dropdownWithOptions(ACCOUNT_TYPE).selectByVisibleText(type.toUpperCase());
        dropdownWithOptions(FROM_ACCOUNT).selectByIndex(0);
        click(OPEN_BUTTON);
    }

    public String resultTitle() {
        return text(RESULT_TITLE);
    }

    public String newAccountNumber() {
        return text(NEW_ACCOUNT_ID);
    }
}
