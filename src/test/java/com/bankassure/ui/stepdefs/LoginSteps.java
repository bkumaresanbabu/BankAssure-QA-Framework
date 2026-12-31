package com.bankassure.ui.stepdefs;

import com.bankassure.config.ConfigReader;
import com.bankassure.ui.context.TestContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;

public class LoginSteps {

    private final TestContext context;

    public LoginSteps(TestContext context) {
        this.context = context;
    }

    @Given("the user is on the ParaBank home page")
    public void openHomePage() {
        context.loginPage().open();
    }

    @When("the user logs in with valid credentials")
    public void loginWithValidCredentials() {
        context.loginPage().login(ConfigReader.get("username"), ConfigReader.get("password"));
    }

    @When("the user logs in with username {string} and password {string}")
    public void loginWith(String username, String password) {
        context.loginPage().login(username, password);
    }

    @Given("the user is logged in")
    public void userIsLoggedIn() {
        openHomePage();
        loginWithValidCredentials();
        Assert.assertEquals(context.accountsOverviewPage().pageTitle(), "Accounts Overview",
                "Login failed - check username/password in config.properties");
    }

    @Then("the Accounts Overview page is displayed")
    public void accountsOverviewIsDisplayed() {
        Assert.assertEquals(context.accountsOverviewPage().pageTitle(), "Accounts Overview");
        Assert.assertTrue(context.loginPage().isLoggedIn(), "Log Out link should be visible");
        Assert.assertFalse(context.accountsOverviewPage().accountNumbers().isEmpty(),
                "At least one account should be listed");
    }

    @Then("the login error message {string} is displayed")
    public void loginErrorIsDisplayed(String expected) {
        Assert.assertEquals(context.loginPage().errorMessage(), expected);
        Assert.assertFalse(context.loginPage().isLoggedIn(), "User must not be logged in");
    }

    @When("the user logs out")
    public void logout() {
        context.loginPage().logout();
    }

    @Then("the login form is displayed again")
    public void loginFormDisplayed() {
        Assert.assertFalse(context.loginPage().isLoggedIn(), "Log Out link should be gone");
    }
}
