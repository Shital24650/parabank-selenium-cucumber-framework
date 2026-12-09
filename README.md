# ParaBank Test Automation Framework

[![Tests](https://github.com/Shital24650/parabank-selenium-cucumber-framework/actions/workflows/tests.yml/badge.svg)](https://github.com/Shital24650/parabank-selenium-cucumber-framework/actions/workflows/tests.yml)
![Java](https://img.shields.io/badge/Java-17-orange)
![Selenium](https://img.shields.io/badge/Selenium-4.25-43B02A)
![Cucumber](https://img.shields.io/badge/Cucumber-7.20-23D96C)
![RestAssured](https://img.shields.io/badge/RestAssured-5.5-blue)

A BDD test automation framework that tests a banking application through **both the UI and the REST API**, including an end-to-end check that the two agree. It runs on every push in GitHub Actions and publishes an HTML report.

**System under test:** [ParaBank](https://parabank.parasoft.com), Parasoft's public demo bank.

---

## What it tests

| Tag | Scenario | Layer | Status |
|-----|----------|-------|--------|
| `@smoke @ui` | Valid user lands on the Accounts Overview page | UI | Passing |
| `@api` | REST login returns the customer (status 200, customer id) | API | Passing |
| `@e2e` | Account ids shown in the UI match the ids returned by the API | UI + API | Passing |
| `@ui @known-issue` | Invalid credentials are rejected | UI | Fails on the public site (see Engineering notes) |

The end-to-end scenario logs in through the API, fetches the customer's accounts, logs in through the browser, reads the accounts table, and compares both sets.

The default run executes the 3 passing scenarios. The known-issue scenario is excluded on purpose.

---

## Architecture

```mermaid
flowchart LR
    F[Feature files<br/>Gherkin] --> S[Step definitions]
    S --> P[Page objects<br/>LoginPage, AccountsPage]
    S --> A[ApiClient<br/>RestAssured]
    P --> D[DriverFactory<br/>headless Chrome]
    D --> UI[(ParaBank UI)]
    A --> API[(ParaBank REST API)]
    R[TestNG + Cucumber runner] --> F
    CI[GitHub Actions] --> R
    CI --> REP[HTML report artifact]
```

**Design choices**
- **Page Object Model.** Locators and page actions live in `pages/`. Step definitions contain no locators.
- **Explicit waits only.** `WebDriverWait` with expected conditions. No `Thread.sleep`.
- **API-only scenarios skip the browser.** A tag-based hook (`not @api`) starts Chrome only when a scenario needs it.
- **Shared state per scenario.** `TestContext` is injected into step classes with PicoContainer, so scenarios never share data.
- **Useful failures.** Assertion messages include the current URL or the API response body, so a CI log alone is enough to diagnose a failure.
- **Failure screenshots.** A screenshot is attached to the Cucumber report whenever a UI scenario fails.
- **Tag-based runs.** Scenarios are tagged by layer and purpose, and the runner excludes `@known-issue` by default.
- **Config overrides.** Values in `config.properties` can be overridden from the command line.

---

## Tech stack

Java 17 · Selenium WebDriver · Cucumber (BDD) · TestNG · RestAssured · Karate · Mockito · WireMock · Maven · PicoContainer · GitHub Actions · Jenkins (pipeline definition) · Docker

---

## Project structure

```
.
├── .github/workflows/tests.yml        # CI pipeline
├── pom.xml
└── src/test
    ├── java
    │   ├── pages/                     # Page objects
    │   │   ├── LoginPage.java
    │   │   └── AccountsPage.java
    │   ├── steps/                     # Step definitions and hooks
    │   │   ├── Hooks.java
    │   │   ├── TestContext.java
    │   │   ├── UiSteps.java
    │   │   └── ApiSteps.java
    │   ├── utils/                     # Driver, config, REST client
    │   │   ├── DriverFactory.java
    │   │   ├── ConfigReader.java
    │   │   └── ApiClient.java
    │   └── runners/TestRunner.java
    └── resources
        ├── config.properties
        └── features/parabank.feature
```

---

## Running the tests

**Prerequisites:** JDK 17, Maven, Google Chrome.

```bash
# Run the default suite (headless)
mvn test

# Watch the browser
mvn test -Dheadless=false

# Run one layer by tag
mvn test -Dcucumber.filter.tags="@api"
mvn test -Dcucumber.filter.tags="@smoke"

# Run the known-issue scenario (fails on the public site)
mvn test -Dcucumber.filter.tags="@known-issue"

# Point at another environment or user
mvn test -DbaseUrl=https://your-host/parabank -Dusername=john -Dpassword=demo
```

The report is written to `target/cucumber-report.html`.

---

## CI/CD

The workflow in `.github/workflows/tests.yml`:
1. Checks out the code and sets up Java 17 with a Maven cache.
2. Runs `mvn -B test` against headless Chrome on a GitHub-hosted runner.
3. Uploads the Cucumber HTML report as a build artifact, even when the run fails.

It runs on every push and pull request, and can be started manually from the **Actions** tab.

### Unit and component tests

`src/test/java/unit` holds tests that need no browser and no network:
- `ApiResponseParserTest` uses **Mockito** to mock RestAssured responses.
- `ApiClientStubTest` runs `ApiClient` against a **WireMock** stub of ParaBank, including 400 and 500 responses.

```bash
mvn test -Dtest="unit.*Test"      # unit and component tests only
mvn test -Dtest=TestRunner        # Cucumber functional suite only
```


### Data-driven API parser tests

`src/test/java/unit/DataDrivenApiResponseParserTest.java` uses TestNG `@DataProvider` to execute multiple login-status and account-list datasets as separate test invocations. Mockito keeps the cases isolated from browsers and external services. See [the dataset and execution guide](docs/DATA_DRIVEN_TESTING.md).

```bash
mvn -B test -Dtest=unit.DataDrivenApiResponseParserTest
```

### Jenkins

`Jenkinsfile` defines the pipeline for Jenkins: agent preflight, unit/lifecycle tests, local ParaBank startup, Karate API tests, Cucumber UI/API/E2E tests, metrics, JUnit publication, and report archiving. The [temporary GitHub Actions Jenkins live-verification guide](docs/qa/JENKINS_LIVE_CODESPACES.md) explains how a real Jenkins LTS controller is started, run, and destroyed inside an ephemeral GitHub-hosted runner. **Live Jenkins execution remains unverified until the workflow records a successful Jenkins build number and its reports are reviewed.**

### Test metrics and strategy

`scripts/metrics.py` summarises `target/cucumber.json` (pass rate, duration, results per tag) and CI prints it on the run summary. The approach, estimation and risks are in [`docs/TEST_STRATEGY.md`](docs/TEST_STRATEGY.md).

### Local ParaBank

`docker compose up -d`, then `mvn test -DbaseUrl=http://localhost:8080/parabank`.

---

## Sample report

![Cucumber report](report.png)

---

## Engineering notes

- **Known issue found.** The public ParaBank instance accepted invalid credentials and landed on the Accounts Overview page, so the "invalid credentials are rejected" scenario fails against it. The scenario is tagged `@known-issue` and excluded from the default run, so CI reflects what can be verified. I found this by adding the landing URL to the assertion message and reading the CI logs. Run it with `-Dcucumber.filter.tags="@known-issue"`.
- **Asynchronous table.** The accounts table is filled by a background request after login, so `AccountsPage` waits for the first account link instead of reading the table immediately.
- **Shared public environment.** ParaBank is a public demo, so data and availability can change. Occasional API errors (for example a 400 from the login endpoint) came from the site and cleared on re-run. A timeout or 5xx means re-run before debugging.

---

## Roadmap

- [x] Run against a local ParaBank instance (Docker) so results don't depend on the shared public site (`docker-compose.yml`)
- [ ] Register a fresh customer per run instead of using the shared `john` account
- [ ] More API coverage: transfers, bill pay, negative status codes
- [ ] Parallel execution
- [ ] AI-assisted failure summaries from the report

---

## Author

**Shital Parab**
[LinkedIn](https://www.linkedin.com/in/shital-parab-054751300) · [GitHub](https://github.com/Shital24650)


---

## Jenkins pipeline

The root `Jenkinsfile` is a Declarative Pipeline that mirrors the GitHub Actions test layers.

### Jenkins agent prerequisites

Use a **Linux** agent with:
- JDK 17 and Maven 3.8+.
- Docker Engine with the `docker compose` plugin.
- Google Chrome or Chromium (headless execution is configured by the test framework).
- Python 3 and curl.
- Jenkins Pipeline and JUnit plugins.

The Jenkins agent must be allowed to run Docker commands. Do not put passwords or tokens in the Jenkinsfile; use Jenkins Credentials if a future private environment requires authentication.

### Create the Jenkins job

1. In Jenkins, choose **New Item** → **Pipeline** (or create a Multibranch Pipeline).
2. Connect the repository using its Git URL and configure the branch to build.
3. For a Pipeline job, select **Pipeline script from SCM**, choose Git, and set the script path to `Jenkinsfile`.
4. Run **Build with Parameters**. The `TAGS` parameter defaults to `not @known-issue`.
5. Review the JUnit results and archived Cucumber/metrics artifacts after the build.

### Pipeline stages

1. Checkout and agent preflight.
2. Unit and driver-lifecycle tests (`unit.*Test` and `utils.*Test`).
3. Start the local ParaBank Docker Compose service and wait for readiness.
4. Run Karate API tests against the local service.
5. Run Cucumber UI/API/E2E tests against the same local service.
6. Generate Cucumber scenario metrics.
7. Publish JUnit results, archive reports, and stop the Docker service in the post action.

**Verification honesty:** GitHub Actions validates the test commands and application test suite. A successful GitHub Actions run does not prove that this Jenkinsfile has executed on a Jenkins controller. Record a Jenkins build number and link only after a real Jenkins job has run.
