package com.bankassure.api.tests;

import com.bankassure.api.models.Account;
import com.bankassure.api.models.Transaction;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.hamcrest.Matchers.*;

public class TransferApiTest extends BaseApiTest {

    private static final BigDecimal AMOUNT = new BigDecimal("10.00");

    private long fromId;
    private long toId;

    @BeforeClass(alwaysRun = true)   // runs after BaseApiTest.setUpApi (parent first)
    public void pickTwoAccounts() {
        List<Account> accounts = api.ensureAccounts(customer.getId(), 2);
        fromId = accounts.get(0).getId();
        toId = accounts.get(1).getId();
    }

    @Test(description = "TC_API_TRF_01: Transfer moves the exact amount between two accounts")
    public void transferMovesMoney() {
        BigDecimal fromBefore = api.account(fromId).getBalance();
        BigDecimal toBefore = api.account(toId).getBalance();

        api.transfer(fromId, toId, AMOUNT)
                .then().log().ifValidationFails()
                .statusCode(200)
                .body(containsString("Successfully transferred"));

        BigDecimal fromAfter = api.account(fromId).getBalance();
        BigDecimal toAfter = api.account(toId).getBalance();

        Assert.assertEquals(fromAfter.compareTo(fromBefore.subtract(AMOUNT)), 0,
                "Source balance: expected " + fromBefore.subtract(AMOUNT) + " but was " + fromAfter);
        Assert.assertEquals(toAfter.compareTo(toBefore.add(AMOUNT)), 0,
                "Target balance: expected " + toBefore.add(AMOUNT) + " but was " + toAfter);
    }

    @Test(description = "TC_API_TRF_02: Transfer creates a Debit transaction on the source account",
            dependsOnMethods = "transferMovesMoney")
    public void transferCreatesDebitTransaction() {
        List<Transaction> transactions = api.transactionsOf(fromId);

        boolean found = transactions.stream().anyMatch(t ->
                "Debit".equalsIgnoreCase(t.getType()) && t.getAmount().compareTo(AMOUNT) == 0);
        Assert.assertTrue(found, "A Debit of " + AMOUNT + " should be in the history of account " + fromId);
    }

    @DataProvider(name = "badAccounts")
    public Object[][] badAccounts() {
        return new Object[][]{
                {"unknown source account", 0L, -1L},
                {"unknown target account", -1L, 0L},
        };
    }

    /** -1 in the data means "use a real account id". */
    @Test(dataProvider = "badAccounts",
            description = "TC_API_TRF_03: Transfer with an unknown account is rejected")
    public void transferWithUnknownAccountIsRejected(String caseName, long from, long to) {
        long source = from == -1L ? fromId : from;
        long target = to == -1L ? toId : to;

        api.transfer(source, target, AMOUNT)
                .then().log().ifValidationFails()
                .statusCode(greaterThanOrEqualTo(400));
    }

    /*
     * The tests below describe what a real bank SHOULD do.
     * ParaBank is a deliberately buggy demo app, so they are in the "known-defect" group,
     * which testng-api.xml skips by default. Run them with:
     *     mvn test -DsuiteXmlFile=testng-known-defects.xml
     * If one fails, that is a real bug: log it in JIRA with the request and response.
     */

    @Test(groups = "known-defect",
            description = "TC_API_TRF_04: Negative transfer amount should be rejected")
    public void negativeAmountShouldBeRejected() {
        api.transfer(fromId, toId, new BigDecimal("-50.00"))
                .then().log().ifValidationFails()
                .statusCode(greaterThanOrEqualTo(400));
    }

    @Test(groups = "known-defect",
            description = "TC_API_TRF_05: Transfer larger than the balance should be rejected")
    public void overdraftShouldBeRejected() {
        BigDecimal balance = api.account(fromId).getBalance();
        BigDecimal tooMuch = balance.abs().add(new BigDecimal("1000000"));

        api.transfer(fromId, toId, tooMuch)
                .then().log().ifValidationFails()
                .statusCode(greaterThanOrEqualTo(400));
    }
}
