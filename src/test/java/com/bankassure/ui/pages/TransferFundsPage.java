package com.bankassure.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class TransferFundsPage extends BasePage {

    private static final By AMOUNT = By.id("amount");
    private static final By FROM_ACCOUNT = By.id("fromAccountId");
    private static final By TO_ACCOUNT = By.id("toAccountId");
    private static final By TRANSFER_BUTTON = By.cssSelector("input[value='Transfer']");

    private static final By RESULT_TITLE = By.cssSelector("#showResult h1.title");
    private static final By RESULT_AMOUNT = By.id("amountResult");
    private static final By RESULT_FROM = By.id("fromAccountIdResult");
    private static final By RESULT_TO = By.id("toAccountIdResult");
    private static final By ERROR_TITLE = By.cssSelector("#showError h1.title");

    public TransferFundsPage(WebDriver driver) {
        super(driver);
    }

    public void transfer(String amount, String fromAccount, String toAccount) {
        dropdownWithOptions(FROM_ACCOUNT).selectByVisibleText(fromAccount);
        dropdownWithOptions(TO_ACCOUNT).selectByVisibleText(toAccount);
        type(AMOUNT, amount);
        click(TRANSFER_BUTTON);
    }

    public String resultTitle() {
        return text(RESULT_TITLE);
    }

    public String resultAmount() {
        return text(RESULT_AMOUNT);
    }

    public String resultFromAccount() {
        return text(RESULT_FROM);
    }

    public String resultToAccount() {
        return text(RESULT_TO);
    }

    public boolean isErrorShown() {
        return isDisplayed(ERROR_TITLE);
    }
}
