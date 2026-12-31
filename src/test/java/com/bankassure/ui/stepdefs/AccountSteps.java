package com.bankassure.ui.stepdefs;

import com.bankassure.ui.context.TestContext;
import com.bankassure.ui.pages.OpenAccountPage;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;

public class AccountSteps {

    private final TestContext context;

    public AccountSteps(TestContext context) {
        this.context = context;
    }

    @When("the user opens a new {string} account")
    public void openNewAccount(String type) {
        OpenAccountPage page = context.openAccountPage();
        page.openMenu("Open New Account");
        page.openAccount(type);
        context.put("accountType", type.toUpperCase());
    }

    @Then("the account is opened with a new account number")
    public void accountIsOpened() {
        OpenAccountPage page = context.openAccountPage();
        Assert.assertEquals(page.resultTitle(), "Account Opened!");

        String number = page.newAccountNumber();
        Assert.assertTrue(number.matches("\\d+"), "Account number should be numeric but was: " + number);
        context.put("newAccount", number);
    }

    @Then("the new account is listed in Accounts Overview")
    public void newAccountIsListed() {
        String number = context.get("newAccount");
        context.accountsOverviewPage().openMenu("Accounts Overview");
        Assert.assertTrue(context.accountsOverviewPage().accountNumbers().contains(number),
                "Account " + number + " should appear in Accounts Overview");
    }

    @Then("the backend shows the new account with the correct type")
    public void backendShowsNewAccount() {
        String number = context.get("newAccount");
        long id = Long.parseLong(number);
        String expectedType = context.get("accountType");
        Assert.assertEquals(context.api().account(id).getType(), expectedType);
    }
}
