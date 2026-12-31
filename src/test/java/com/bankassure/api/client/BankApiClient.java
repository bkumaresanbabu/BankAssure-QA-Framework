package com.bankassure.api.client;

import com.bankassure.api.models.Account;
import com.bankassure.api.models.AccountType;
import com.bankassure.api.models.Customer;
import com.bankassure.api.models.Transaction;
import com.bankassure.config.ConfigReader;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static io.restassured.RestAssured.given;

/**
 * One place for every ParaBank REST call.
 * Tests call these methods instead of building requests themselves,
 * so if an endpoint changes we fix it here only.
 *
 * Methods returning {@link Response} are for tests that want to check status codes.
 * Methods returning models (Customer, Account...) expect success and fail fast otherwise.
 */
public class BankApiClient {

    private final RequestSpecification spec;

    public BankApiClient() {
        this.spec = new RequestSpecBuilder()
                .setBaseUri(ConfigReader.get("api.base.uri"))
                .setAccept(ContentType.JSON)          // ParaBank returns XML unless we ask for JSON
                .log(LogDetail.URI)
                .build();
    }

    private RequestSpecification request() {
        return given().spec(spec);
    }

    // ---------- Customer ----------

    public Response login(String username, String password) {
        return request()
                .pathParam("username", username)
                .pathParam("password", password)
                .get("/login/{username}/{password}");
    }

    public Customer loginAs(String username, String password) {
        return login(username, password)
                .then().log().ifValidationFails().statusCode(200)
                .extract().as(Customer.class);
    }

    public Response getCustomer(long customerId) {
        return request().pathParam("customerId", customerId).get("/customers/{customerId}");
    }

    // ---------- Accounts ----------

    public Response getAccounts(long customerId) {
        return request().pathParam("customerId", customerId).get("/customers/{customerId}/accounts");
    }

    public List<Account> accountsOf(long customerId) {
        Account[] accounts = getAccounts(customerId)
                .then().log().ifValidationFails().statusCode(200)
                .extract().as(Account[].class);
        return Arrays.asList(accounts);
    }

    public Response getAccount(long accountId) {
        return request().pathParam("accountId", accountId).get("/accounts/{accountId}");
    }

    public Account account(long accountId) {
        return getAccount(accountId)
                .then().log().ifValidationFails().statusCode(200)
                .extract().as(Account.class);
    }

    public Response createAccount(long customerId, AccountType type, long fromAccountId) {
        return request()
                .queryParam("customerId", customerId)
                .queryParam("newAccountType", type.code())
                .queryParam("fromAccountId", fromAccountId)
                .post("/createAccount");
    }

    public Account openAccount(long customerId, AccountType type, long fromAccountId) {
        return createAccount(customerId, type, fromAccountId)
                .then().log().ifValidationFails().statusCode(200)
                .extract().as(Account.class);
    }

    /** Opens extra accounts until the customer has at least {@code count}. Returns the up-to-date list. */
    public List<Account> ensureAccounts(long customerId, int count) {
        List<Account> accounts = accountsOf(customerId);
        if (accounts.isEmpty()) {
            throw new IllegalStateException("Customer " + customerId + " has no accounts at all - register a new user.");
        }
        for (int i = accounts.size(); i < count; i++) {
            openAccount(customerId, AccountType.SAVINGS, accounts.get(0).getId());
        }
        return accountsOf(customerId);
    }

    // ---------- Money movement ----------

    public Response transfer(long fromAccountId, long toAccountId, BigDecimal amount) {
        return request()
                .queryParam("fromAccountId", fromAccountId)
                .queryParam("toAccountId", toAccountId)
                .queryParam("amount", amount)
                .post("/transfer");
    }

    public Response deposit(long accountId, BigDecimal amount) {
        return request()
                .queryParam("accountId", accountId)
                .queryParam("amount", amount)
                .post("/deposit");
    }

    public Response withdraw(long accountId, BigDecimal amount) {
        return request()
                .queryParam("accountId", accountId)
                .queryParam("amount", amount)
                .post("/withdraw");
    }

    // ---------- Transactions ----------

    public Response getTransactions(long accountId) {
        return request().pathParam("accountId", accountId).get("/accounts/{accountId}/transactions");
    }

    public List<Transaction> transactionsOf(long accountId) {
        Transaction[] transactions = getTransactions(accountId)
                .then().log().ifValidationFails().statusCode(200)
                .extract().as(Transaction[].class);
        return Arrays.asList(transactions);
    }
}
