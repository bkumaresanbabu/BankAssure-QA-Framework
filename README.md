# BankAssure – End-to-End QA Automation Framework

End-to-end testing of **ParaBank**, a demo online banking application. The project covers manual testing, API testing and UI automation, and they all run in a CI pipeline.

![Java](https://img.shields.io/badge/Java-17-orange) ![Selenium](https://img.shields.io/badge/Selenium-4-green) ![REST Assured](https://img.shields.io/badge/REST%20Assured-5-blue) ![Cucumber](https://img.shields.io/badge/Cucumber-BDD-brightgreen) ![TestNG](https://img.shields.io/badge/TestNG-7-red)

## What this project shows

| Area | What is done | Where |
|---|---|---|
| Manual testing | Test plan, 41 test cases, RTM, bug log, summary dashboard | `manual-testing/` |
| API (manual) | Postman collection with chained requests and test scripts | `postman/` |
| API automation | REST Assured + TestNG, POJOs, JSON schema validation, data providers | `src/test/java/com/bankassure/api` |
| UI automation | Selenium 4 + Cucumber BDD, Page Object Model, screenshot on failure | `src/test/java/com/bankassure/ui` |
| Hybrid testing | Transfer done in the UI, balances verified through the API | `transfer_funds.feature` |
| CI/CD | GitHub Actions runs API, UI and Newman on push and every Monday | `.github/workflows/ci.yml` |

## Architecture

```
        Feature files (Gherkin)                 TestNG API tests
                 |                                     |
          Step definitions  -----uses----->     BankApiClient (REST Assured)
                 |                                     |
           Page Objects                          ParaBank REST API
                 |                                     |
          Selenium WebDriver  ---------->  ParaBank web app  <----------
                                                 (same backend)
```

## Project structure

```
BankAssure/
├── manual-testing/
│   ├── Test_Plan.md
│   └── BankAssure_Test_Cases.xlsx      # Test Cases, RTM, Bug Log, Summary
├── postman/
│   ├── BankAssure.postman_collection.json
│   └── ParaBank.postman_environment.json
├── src/test/java/com/bankassure/
│   ├── config/ConfigReader.java        # reads config.properties, -D overrides
│   ├── api/
│   │   ├── client/BankApiClient.java   # every REST call in one place
│   │   ├── models/                     # Customer, Account, Transaction POJOs
│   │   └── tests/                      # Login, Accounts, Transfer API tests
│   └── ui/
│       ├── driver/DriverFactory.java   # Chrome / Edge / Firefox, headless
│       ├── pages/                      # Page Object Model
│       ├── context/TestContext.java    # shared state per scenario
│       ├── hooks/Hooks.java            # browser start/stop, screenshots
│       ├── stepdefs/                   # Cucumber step definitions
│       └── runner/TestRunner.java
├── src/test/resources/
│   ├── features/                       # login, register, open_account, transfer_funds
│   ├── schemas/                        # JSON schemas
│   ├── config.properties
│   └── testng-*.xml                    # api, ui, all, known-defects suites
└── .github/workflows/ci.yml
```

## How to run

**Needs:** Java 17+, Maven 3.9+, Chrome (or Edge). No driver download is needed, because Selenium Manager handles it.

```bash
mvn test                       # everything (API + UI)
mvn test -Papi                 # API tests only
mvn test -Pui                  # UI tests only
mvn test -Pui -Dheadless=true  # UI tests without opening a browser window
mvn test -Pui -Dbrowser=edge   # run on Edge
mvn test -Pui -Dcucumber.filter.tags="@smoke"     # only smoke scenarios
mvn test -DsuiteXmlFile=testng-known-defects.xml  # checks that ParaBank is expected to fail
```

Postman: import both files from `postman/`, select the *ParaBank - Public Demo* environment and run the collection. Or use Newman:

```bash
newman run postman/BankAssure.postman_collection.json -e postman/ParaBank.postman_environment.json
```

## Reports
- Cucumber: `target/cucumber-reports/cucumber.html`. Failed scenarios include a screenshot.
- TestNG: `target/surefire-reports/index.html`
- CI: download them from the *Artifacts* section of each GitHub Actions run.

## Test data note
`john/demo` is ParaBank's shared demo user, so other people may change its balances while your tests run. For stable runs, register your own user on the site and update `username` / `password` in `config.properties` (or pass `-Dusername=... -Dpassword=...`). ParaBank sometimes resets its database. If login suddenly fails, register again.

## Known defects
ParaBank is deliberately buggy. Tests in the `known-defect` group describe correct banking behaviour, such as refusing negative or overdraft transfers. They are kept out of the main suite. Every failure among them is logged in the Bug Log.

## Author
**Kumaresan B** – QA Engineer
