package com.bankassure.ui.context;

import com.bankassure.api.client.BankApiClient;
import com.bankassure.ui.pages.AccountsOverviewPage;
import com.bankassure.ui.pages.LoginPage;
import com.bankassure.ui.pages.OpenAccountPage;
import com.bankassure.ui.pages.RegisterPage;
import com.bankassure.ui.pages.TransferFundsPage;
import org.openqa.selenium.WebDriver;

import java.util.HashMap;
import java.util.Map;

/**
 * Shared state for ONE scenario. Cucumber (PicoContainer) creates a fresh
 * instance per scenario and injects the same object into Hooks and every step class.
 */
public class TestContext {

    private WebDriver driver;
    private final BankApiClient api = new BankApiClient();
    private final Map<String, Object> data = new HashMap<>();

    public WebDriver driver() {
        return driver;
    }

    public void setDriver(WebDriver driver) {
        this.driver = driver;
    }

    public BankApiClient api() {
        return api;
    }

    // Page objects are cheap, so we create them on demand
    public LoginPage loginPage() { return new LoginPage(driver); }
    public AccountsOverviewPage accountsOverviewPage() { return new AccountsOverviewPage(driver); }
    public TransferFundsPage transferFundsPage() { return new TransferFundsPage(driver); }
    public OpenAccountPage openAccountPage() { return new OpenAccountPage(driver); }
    public RegisterPage registerPage() { return new RegisterPage(driver); }

    /** Save a value in one step and read it in a later step of the same scenario. */
    public void put(String key, Object value) {
        data.put(key, value);
    }

    @SuppressWarnings("unchecked")
    public <T> T get(String key) {
        if (!data.containsKey(key)) {
            throw new IllegalStateException("No scenario data saved under '" + key + "'");
        }
        return (T) data.get(key);
    }
}
