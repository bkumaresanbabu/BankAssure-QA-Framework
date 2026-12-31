@ui @accounts
Feature: Open a new bank account
  As a logged-in customer
  I want to open a new account online
  So that I can keep my money separate

  Background:
    Given the user is logged in

  @smoke @hybrid
  Scenario Outline: Open a new <type> account
    When the user opens a new "<type>" account
    Then the account is opened with a new account number
    And the new account is listed in Accounts Overview
    And the backend shows the new account with the correct type

    Examples:
      | type     |
      | SAVINGS  |
      | CHECKING |
