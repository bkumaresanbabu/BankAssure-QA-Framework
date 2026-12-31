package com.bankassure.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

public class AccountsOverviewPage extends BasePage {

    private static final By ACCOUNT_LINKS = By.cssSelector("#accountTable tbody tr td a");

    public AccountsOverviewPage(WebDriver driver) {
        super(driver);
    }

    /** Account numbers shown in the table (loaded by JavaScript, so we wait). */
    public List<String> accountNumbers() {
        wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(ACCOUNT_LINKS, 0));
        return driver.findElements(ACCOUNT_LINKS).stream()
                .map(WebElement::getText)
                .map(String::trim)
                .toList();
    }
}
