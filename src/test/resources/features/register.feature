@ui @register
Feature: New customer registration
  As a new visitor
  I want to open an online banking profile
  So that I can start using ParaBank

  Background:
    Given the user is on the ParaBank home page

  @smoke
  Scenario: Register a new customer successfully
    When the user registers with a unique username
    Then the welcome message for the new user is displayed

  @negative
  Scenario: Empty registration form shows required-field errors
    When the user submits the registration form empty
    Then 10 required-field errors are displayed
