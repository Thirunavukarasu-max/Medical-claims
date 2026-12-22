[![Medical Claims QA CI](https://github.com/Thirunavukarasu-max/Medical-claims/actions/workflows/ci-tests.yml/badge.svg)](https://github.com/Thirunavukarasu-max/Medical-claims/actions/workflows/ci-tests.yml)
# Medical Claims Adjudication Portal - QA Automation

A portfolio-ready UI automation framework for a self-contained claims portal. It demonstrates Java 17, Maven, Selenium 4, TestNG, strict Page Object Model, JDBC/MySQL verification, and ExtentReports. The mock application is served directly from test resources, so no external application is needed.

## Architecture

```text
src/test/java/com/claims/automation/
├── config/       # Properties and command-line overrides
├── data/         # CSV-backed TestNG DataProvider
├── db/           # JDBC verification and in-memory fallback
├── driver/       # Thread-local WebDriver lifecycle
├── pages/        # Login and claims dashboard page objects
├── reporting/    # Thread-local Extent test and TestNG listener
└── tests/        # Base setup, login checks, claim scenarios

src/test/resources/
├── mock-portal/  # Local login and dashboard HTML/JavaScript
├── test-data/    # Claim scenario CSV and upload fixture
└── config.properties
```

Page objects use explicit Selenium `By` locators, and dynamic content is synchronized with `WebDriverWait`. There is no `PageFactory` or fixed sleep. `DriverFactory` stores drivers in a `ThreadLocal` so parallel TestNG methods use separate browser sessions.

`ClaimDataProvider` reads valid claims, zero/negative amount boundaries, and missing-upload scenarios from `claim-cases.csv`. Valid submissions are checked in the UI table and against the configured database. The default in-memory fallback records submitted claims while keeping the suite runnable without MySQL.

## Prerequisites

- JDK 17 or later
- Maven 3.9+
- Google Chrome
- Internet access for the first Maven dependency download and WebDriverManager driver setup

The portal itself is local and does not require network access. The first run may need internet access to obtain dependencies and a matching ChromeDriver.

## Run

From the project root:

```bash
mvn test
```

The suite runs with `parallel="methods"` and two TestNG threads. Results are written to:

- `target/extent-reports/claims-portal-report.html`
- `target/surefire-reports/`
- `target/screenshots/` (captured automatically when a test fails)

To run Chrome with a visible window, override the config property:

```bash
mvn test -Dheadless=false
```

## Optional MySQL mode

1. Start MySQL and create the database/table by running `schema.sql` (for example, `mysql -u root -p < schema.sql`).
2. Set `db.mock.mode=false` in `src/test/resources/config.properties` and set `db.url`, `db.username`, and `db.password` for your local instance.
3. Keep `db.mock.fallback=true` to fall back to seeded in-memory records if MySQL cannot be reached, or set it to `false` to fail fast.

`DatabaseUtils` seeds a baseline row before the suite, inserts successful UI submissions, and queries by patient, policy, amount, and status for the integrity assertion. Since the included portal is a static client-side mock with no server API, the test harness mirrors accepted form values into the selected store before querying; for a production application, replace that mirror step with the application's actual persistence path. Credentials are local configuration only; do not commit real credentials.

## Test flows

- `LoginTest`: valid Claims Processor login and invalid-credential validation.
- `ClaimSubmissionTest`: successful claims including a minimum positive amount, zero/negative boundary amounts, and a missing supporting document.
- `BaseTest`: per-method browser setup/teardown, suite DB initialization, and failure screenshots.
- `ExtentReportListener`: per-test report entries and HTML report flush.

The mock portal is intentionally small and deterministic for interview demonstrations; it is not a production claims or authentication system.
