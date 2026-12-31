package com.bankassure.ui.pages;

import com.bankassure.config.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/** Common actions every page uses. All waits are explicit (no Thread.sleep). */
public abstract class BasePage {

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    private static final By PAGE_TITLE = By.cssSelector("#rightPanel h1.title");

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.getInt("explicit.wait")));
    }

    protected WebElement visible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected void click(By locator) {
        wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
    }

    protected void type(By locator, String text) {
        WebElement field = visible(locator);
        field.clear();
        field.sendKeys(text);
    }

    protected String text(By locator) {
        return visible(locator).getText().trim();
    }

    protected boolean isDisplayed(By locator) {
        return !driver.findElements(locator).isEmpty() && driver.findElement(locator).isDisplayed();
    }

    /** ParaBank fills its account drop-downs with JavaScript, so wait until options arrive. */
    protected Select dropdownWithOptions(By locator) {
        wait.until(d -> new Select(d.findElement(locator)).getOptions().size() > 0);
        return new Select(driver.findElement(locator));
    }

    /** Uses the left-hand "Account Services" menu, e.g. "Transfer Funds". */
    public void openMenu(String linkText) {
        click(By.linkText(linkText));
    }

    public String pageTitle() {
        return text(PAGE_TITLE);
    }
}
