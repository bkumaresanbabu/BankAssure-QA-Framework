@ui @login
Feature: Customer login
  As a ParaBank customer
  I want to log in securely
  So that I can manage my bank accounts

  Background:
    Given the user is on the ParaBank home page

  @smoke
  Scenario: Successful login with valid credentials
    When the user logs in with valid credentials
    Then the Accounts Overview page is displayed

  @negative
  Scenario Outline: Login is refused for invalid input - <case>
    When the user logs in with username "<username>" and password "<password>"
    Then the login error message "<message>" is displayed

    Examples:
      | case           | username | password | message                                          |
      | empty fields   |          |          | Please enter a username and password.            |
      | empty password | john     |          | Please enter a username and password.            |
      | wrong password | john     | wrong999 | The username and password could not be verified. |

  Scenario: User can log out
    When the user logs in with valid credentials
    And the user logs out
    Then the login form is displayed again
