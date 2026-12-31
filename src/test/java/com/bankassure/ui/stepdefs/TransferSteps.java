package com.bankassure.ui.stepdefs;

import com.bankassure.api.models.Account;
import com.bankassure.api.models.Customer;
import com.bankassure.config.ConfigReader;
import com.bankassure.ui.context.TestContext;
import com.bankassure.ui.pages.TransferFundsPage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;

import java.math.BigDecimal;
import java.util.List;

/**
 * Hybrid steps: the API prepares data and checks the backend,
 * the UI does the actual user action. This is the "UI + API cross-check".
 */
public class TransferSteps {

    private final TestContext context;

    public TransferSteps(TestContext context) {
        this.context = context;
    }

    @Given("the customer has at least two accounts")
    public void customerHasTwoAccounts() {
        Customer customer = context.api().loginAs(ConfigReader.get("username"), ConfigReader.get("password"));
        List<Account> accounts = context.api().ensureAccounts(customer.getId(), 2);
        context.put("fromAccount", accounts.get(0).getId());
        context.put("toAccount", accounts.get(1).getId());
    }

    @When("the user transfers {string} from the first account to the second account")
    public void transferBetweenAccounts(String amount) {
        long from = context.get("fromAccount");
        long to = context.get("toAccount");

        // Remember balances BEFORE the transfer, straight from the backend
        context.put("fromBalanceBefore", context.api().account(from).getBalance());
        context.put("toBalanceBefore", context.api().account(to).getBalance());
        context.put("amount", new BigDecimal(amount));

        context.transferFundsPage().openMenu("Transfer Funds");
        context.transferFundsPage().transfer(amount, String.valueOf(from), String.valueOf(to));
    }

    @Then("the transfer confirmation shows the amount {string}")
    public void confirmationShowsAmount(String expectedAmount) {
        long from = context.get("fromAccount");
        long to = context.get("toAccount");

        TransferFundsPage page = context.transferFundsPage();
        Assert.assertEquals(page.resultTitle(), "Transfer Complete!");
        Assert.assertEquals(page.resultAmount(), expectedAmount);
        Assert.assertEquals(page.resultFromAccount(), String.valueOf(from));
        Assert.assertEquals(page.resultToAccount(), String.valueOf(to));
    }

    @Then("the backend balances are updated by the transferred amount")
    public void backendBalancesUpdated() {
        BigDecimal amount = context.get("amount");
        BigDecimal fromBefore = context.get("fromBalanceBefore");
        BigDecimal toBefore = context.get("toBalanceBefore");

        long from = context.get("fromAccount");
        long to = context.get("toAccount");

        BigDecimal fromAfter = context.api().account(from).getBalance();
        BigDecimal toAfter = context.api().account(to).getBalance();

        Assert.assertEquals(fromAfter.compareTo(fromBefore.subtract(amount)), 0,
                "Source account: expected " + fromBefore.subtract(amount) + " but API says " + fromAfter);
        Assert.assertEquals(toAfter.compareTo(toBefore.add(amount)), 0,
                "Target account: expected " + toBefore.add(amount) + " but API says " + toAfter);
    }
}
