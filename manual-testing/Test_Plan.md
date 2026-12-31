# Test Plan – BankAssure (ParaBank)

| Item | Detail |
|---|---|
| Project | BankAssure – End-to-End QA of the ParaBank online banking application |
| Application under test | https://parabank.parasoft.com/parabank |
| Prepared by | Kumaresan B |
| Version | 1.0 |

## 1. Objective
Check that ParaBank's core banking features work correctly through the user interface and the REST API, find and report defects, and build a regression suite that can run automatically.

## 2. Scope

**In scope**
- Registration, Login / Logout
- Accounts Overview, Open New Account
- Transfer Funds (UI and API, including a backend balance check)
- Bill Pay, Find Transactions, Update Contact Info, Request Loan (manual)
- REST API: login, customers, accounts, transfer, transactions

**Out of scope**
- Performance and load testing (only simple response-time checks)
- SOAP / ATM web services
- Mobile browsers and accessibility audit
- Admin page and database initialization

## 3. Test approach

| Level | Technique | Tool |
|---|---|---|
| Manual functional | Equivalence partitioning, boundary values, error guessing | Excel test cases, JIRA |
| API | Status code, body, schema, response time and negative checks | Postman / Newman, REST Assured |
| UI automation | BDD scenarios, Page Object Model | Selenium 4, Cucumber, TestNG |
| Hybrid | UI action, then API check of the backend | REST Assured inside Cucumber steps |
| Regression | Scheduled pipeline | GitHub Actions |

## 4. Test environment
- Windows 11 / Ubuntu (CI), Chrome and Edge latest, Java 17, Maven 3.9
- Test data: built-in demo user `john/demo` plus users created during the tests

## 5. Entry criteria
- Application is reachable
- Test cases have been reviewed
- Test user can log in

## 6. Exit criteria
- 100% of High-priority test cases executed
- No open Critical defects
- Pass rate of 90% or higher on executed cases, excluding known application defects
- Test Summary Report shared

## 7. Defect management
Defects are logged in JIRA (and in the *Bug Log* sheet) with steps, expected vs actual results, severity, priority, environment and a screenshot.

| Severity | Meaning |
|---|---|
| Critical | Money is wrong, or a core flow is blocked |
| Major | A feature works incorrectly and there is no workaround |
| Minor | Wrong behaviour with a workaround, or a validation gap |
| Trivial | Cosmetic or text issue |

## 8. Risks and mitigation

| Risk | Mitigation |
|---|---|
| The public demo database is shared and reset often | Use a fresh registered user; read balances right before asserting |
| The site is slow or down | Explicit waits, retries in CI, run again later |
| ParaBank contains deliberate bugs | Known-defect tests are kept in a separate suite and logged as bugs |

## 9. Deliverables
Test Plan, Test Cases + RTM (`BankAssure_Test_Cases.xlsx`), Bug Log / JIRA export, Postman collection, automation code, CI reports, Test Summary Report.
