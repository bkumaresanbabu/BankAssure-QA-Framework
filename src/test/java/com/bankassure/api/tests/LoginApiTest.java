package com.bankassure.api.tests;

import io.restassured.http.ContentType;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.*;

public class LoginApiTest extends BaseApiTest {

    @Test(description = "TC_API_LOGIN_01: Valid login returns the customer profile")
    public void validLoginReturnsCustomer() {
        api.login(username, password)
                .then().log().ifValidationFails()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("id", greaterThan(0))
                .body("firstName", not(emptyOrNullString()))
                .body("lastName", not(emptyOrNullString()));
    }

    @Test(description = "TC_API_LOGIN_02: Login response matches the customer JSON schema")
    public void loginResponseMatchesSchema() {
        api.login(username, password)
                .then().statusCode(200)
                .body(matchesJsonSchemaInClasspath("schemas/customer-schema.json"));
    }

    @Test(description = "TC_API_LOGIN_03: Login responds within the agreed time")
    public void loginRespondsQuickly() {
        api.login(username, password)
                .then().statusCode(200)
                .time(lessThan(maxResponseTimeMs));
    }

    @Test(description = "TC_API_LOGIN_04: GET /customers/{id} returns the same customer as login")
    public void customerLookupMatchesLogin() {
        api.getCustomer(customer.getId())
                .then().log().ifValidationFails()
                .statusCode(200)
                .body("id", equalTo((int) customer.getId()))
                .body("firstName", equalTo(customer.getFirstName()));
    }

    @DataProvider(name = "invalidCredentials")
    public Object[][] invalidCredentials() {
        return new Object[][]{
                {"wrong password", "john", "wrongPass123"},
                {"unknown user", "no_such_user_xyz_987", "demo"},
                {"SQL-injection style input", "' OR '1'='1", "' OR '1'='1"},
        };
    }

    @Test(dataProvider = "invalidCredentials",
            description = "TC_API_LOGIN_05: Invalid credentials are rejected")
    public void invalidLoginIsRejected(String caseName, String user, String pass) {
        api.login(user, pass)
                .then().log().ifValidationFails()
                .statusCode(greaterThanOrEqualTo(400));
    }
}
