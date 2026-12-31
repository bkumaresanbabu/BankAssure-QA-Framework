package com.bankassure.api.tests;

import com.bankassure.api.models.Account;
import com.bankassure.api.models.AccountType;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.*;

public class AccountsApiTest extends BaseApiTest {

    @Test(description = "TC_API_ACC_01: Customer has at least one account")
    public void customerHasAccounts() {
        api.getAccounts(customer.getId())
                .then().log().ifValidationFails()
                .statusCode(200)
                .body("size()", greaterThan(0))
                .body("customerId", everyItem(equalTo((int) customer.getId())));
    }

    @Test(description = "TC_API_ACC_02: Account list matches the account JSON schema")
    public void accountListMatchesSchema() {
        api.getAccounts(customer.getId())
                .then().statusCode(200)
                .body(matchesJsonSchemaInClasspath("schemas/accounts-schema.json"));
    }

    @Test(description = "TC_API_ACC_03: Single-account lookup matches the list entry")
    public void accountDetailsMatchList() {
        Account fromList = api.accountsOf(customer.getId()).get(0);
        Account details = api.account(fromList.getId());

        Assert.assertEquals(details.getId(), fromList.getId(), "Account id");
        Assert.assertEquals(details.getCustomerId(), customer.getId(), "Owner");
        Assert.assertEquals(details.getType(), fromList.getType(), "Account type");
        Assert.assertEquals(details.getBalance().compareTo(fromList.getBalance()), 0, "Balance");
    }

    @Test(description = "TC_API_ACC_04: Opening a SAVINGS account adds it to the customer's list")
    public void openNewSavingsAccount() {
        List<Account> before = api.accountsOf(customer.getId());
        long fundingAccount = before.get(0).getId();

        Account created = api.openAccount(customer.getId(), AccountType.SAVINGS, fundingAccount);

        Assert.assertTrue(created.getId() > 0, "New account should get an id");
        Assert.assertEquals(created.getType(), "SAVINGS");
        Assert.assertEquals(created.getCustomerId(), customer.getId());

        List<Account> after = api.accountsOf(customer.getId());
        Assert.assertEquals(after.size(), before.size() + 1, "Account count should grow by one");
        Assert.assertTrue(after.stream().anyMatch(a -> a.getId() == created.getId()),
                "New account " + created.getId() + " should appear in the list");
    }

    @Test(description = "TC_API_ACC_05: Unknown account id returns an error, not data")
    public void unknownAccountReturnsError() {
        api.getAccount(0)
                .then().log().ifValidationFails()
                .statusCode(greaterThanOrEqualTo(400));
    }

    @Test(description = "TC_API_ACC_06: Accounts endpoint responds within the agreed time")
    public void accountsRespondQuickly() {
        api.getAccounts(customer.getId())
                .then().statusCode(200)
                .time(lessThan(maxResponseTimeMs));
    }
}
