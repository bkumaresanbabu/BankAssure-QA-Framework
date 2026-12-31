package com.bankassure.ui.hooks;

import com.bankassure.ui.context.TestContext;
import com.bankassure.ui.driver.DriverFactory;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

public class Hooks {

    private final TestContext context;

    public Hooks(TestContext context) {
        this.context = context;
    }

    @Before
    public void startBrowser() {
        context.setDriver(DriverFactory.create());
    }

    @After
    public void closeBrowser(Scenario scenario) {
        if (context.driver() == null) {
            return;
        }
        try {
            if (scenario.isFailed()) {
                byte[] png = ((TakesScreenshot) context.driver()).getScreenshotAs(OutputType.BYTES);
                scenario.attach(png, "image/png", "Failure - " + scenario.getName());
            }
        } finally {
            context.driver().quit();
        }
    }
}
