package com.bankassure.api.tests;

import com.bankassure.api.client.BankApiClient;
import com.bankassure.api.models.Customer;
import com.bankassure.config.ConfigReader;
import org.testng.annotations.BeforeClass;

/** Every API test class extends this: it gets a ready client and a logged-in customer. */
public abstract class BaseApiTest {

    protected BankApiClient api;
    protected Customer customer;
    protected String username;
    protected String password;
    protected long maxResponseTimeMs;

    @BeforeClass(alwaysRun = true)
    public void setUpApi() {
        api = new BankApiClient();
        username = ConfigReader.get("username");
        password = ConfigReader.get("password");
        maxResponseTimeMs = ConfigReader.getLong("api.max.response.time");
        customer = api.loginAs(username, password);
    }
}
