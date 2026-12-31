@ui @transfer
Feature: Transfer funds between own accounts
  As a logged-in customer
  I want to move money between my accounts
  So that I can manage my savings

  Background:
    Given the customer has at least two accounts
    And the user is logged in

  @smoke @hybrid
  Scenario: Transfer money and verify it in the backend
    When the user transfers "100" from the first account to the second account
    Then the transfer confirmation shows the amount "$100.00"
    And the backend balances are updated by the transferred amount

  @hybrid
  Scenario: Transfer a decimal amount
    When the user transfers "25.50" from the first account to the second account
    Then the transfer confirmation shows the amount "$25.50"
    And the backend balances are updated by the transferred amount
