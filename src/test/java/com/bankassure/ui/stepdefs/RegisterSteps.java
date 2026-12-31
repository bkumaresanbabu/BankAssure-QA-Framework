package com.bankassure.ui.stepdefs;

import com.bankassure.ui.context.TestContext;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;

import java.util.LinkedHashMap;
import java.util.Map;

public class RegisterSteps {

    private final TestContext context;

    public RegisterSteps(TestContext context) {
        this.context = context;
    }

    @When("the user registers with a unique username")
    public void registerUniqueUser() {
        String username = "qa_" + System.currentTimeMillis();   // unique every run
        context.put("newUsername", username);

        Map<String, String> form = new LinkedHashMap<>();
        form.put("customer.firstName", "Kumar");
        form.put("customer.lastName", "Tester");
        form.put("customer.address.street", "12 Gandhi Road");
        form.put("customer.address.city", "Villupuram");
        form.put("customer.address.state", "Tamil Nadu");
        form.put("customer.address.zipCode", "605602");
        form.put("customer.phoneNumber", "9876543210");
        form.put("customer.ssn", "123-45-6789");
        form.put("customer.username", username);
        form.put("customer.password", "Test@1234");
        form.put("repeatedPassword", "Test@1234");

        context.loginPage().goToRegister();
        context.registerPage().register(form);
    }

    @When("the user submits the registration form empty")
    public void submitEmptyForm() {
        context.loginPage().goToRegister();
        context.registerPage().register(Map.of());
    }

    @Then("the welcome message for the new user is displayed")
    public void welcomeMessageDisplayed() {
        String username = context.get("newUsername");
        Assert.assertEquals(context.registerPage().pageTitle(), "Welcome " + username);
        Assert.assertTrue(context.registerPage().welcomeText().contains("created successfully"),
                "Success text missing: " + context.registerPage().welcomeText());
    }

    @Then("{int} required-field errors are displayed")
    public void requiredFieldErrors(int expected) {
        Assert.assertEquals(context.registerPage().fieldErrorCount(), expected);
    }
}
