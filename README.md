# SwagLabs E2E Test Automation Framework
**Java 17 · Selenium 4 · TestNG 7 · Maven · ExtentReports 5 · Apache POI**

Application under test: https://www.saucedemo.com (SwagLabs)

---

## 1. Folder Structure

```
selenium-testng-framework/
├── pom.xml                                  # Maven build & dependency management
├── testng.xml                               # Main suite: parallel + cross-browser config
├── smoke-testng.xml                         # Fast smoke suite (Chrome only, "smoke" group)
├── .gitignore                               # Excludes generated files from Git
├── .github/workflows/ci.yml                 # GitHub Actions CI pipeline
├── reports/                                 # Generated at runtime (HTML + screenshots)
│   └── screenshots/
├── logs/                                    # Generated at runtime (log4j2 rolling logs)
└── src/
    ├── main/
    │   ├── java/com/swaglabs/
    │   │   ├── base/                        # Framework core (driver + parents)
    │   │   │   ├── DriverFactory.java
    │   │   │   ├── BaseTest.java
    │   │   │   └── BasePage.java
    │   │   ├── pages/                       # Page Object Model classes
    │   │   │   ├── LoginPage.java
    │   │   │   ├── ProductsPage.java
    │   │   │   ├── ProductDetailPage.java
    │   │   │   ├── CartPage.java
    │   │   │   └── CheckoutPage.java
    │   │   └── utils/                       # Reusable helpers
    │   │       ├── ConfigReader.java
    │   │       ├── ExcelUtils.java
    │   │       ├── ExtentReportManager.java
    │   │       ├── ScreenshotUtils.java
    │   │       └── TestListener.java
    │   └── resources/
    │       ├── config.properties            # Environment configuration
    │       └── log4j2.xml                   # Logging configuration
    └── test/
        ├── java/com/swaglabs/tests/         # Test classes (TC-001..TC-020)
        │   ├── LoginTests.java
        │   ├── ProductTests.java
        │   ├── CartTests.java
        │   ├── CheckoutTests.java
        │   └── E2ETests.java
        └── resources/testdata/
            └── LoginData.xlsx               # Data-driven login inputs
```

### Purpose of each folder
| Folder | Purpose |
|---|---|
| `base/` | Framework backbone: driver creation (thread-safe), test lifecycle, and the shared page-object parent. Nothing here knows about SwagLabs specifics. |
| `pages/` | One class per screen. Each encapsulates that screen's locators and user actions. Tests never touch locators directly. |
| `utils/` | Cross-cutting helpers: config, Excel reading, reporting, screenshots, TestNG listener. |
| `tests/` | Only assertions and business flow. No Selenium API calls appear here. |
| `resources/` | `config.properties` (env config) and `testdata/` (Excel for data-driven tests). |
| `reports/` | Runtime output: timestamped Extent HTML report + failure screenshots. |

---

## 2. Configuration Files Explained

The framework has six configuration files. Together they answer: *what to build* (pom.xml), *what to run and how* (testng.xml / smoke-testng.xml), *against which environment* (config.properties), *how to log* (log4j2.xml), and *when to run automatically* (ci.yml).

### 2.1 pom.xml (project root)
Maven's build definition — the single source of truth for dependencies and how the suite is launched.

| Section | What it does |
|---|---|
| `<properties>` | Sets Java 17 as the compile target and defines `suite.file=testng.xml` as the default suite. Because it's a property, you can swap suites from the command line: `mvn test -Dsuite.file=smoke-testng.xml`. |
| `<dependencies>` | selenium-java (browser automation), testng (test runner/assertions), webdrivermanager (auto-downloads matching browser drivers — no manual chromedriver management), extentreports (HTML reporting), poi-ooxml (Excel reading for data-driven tests), commons-io (screenshot file copy), log4j-core/api (logging). |
| `maven-surefire-plugin` | Bridges Maven and TestNG: when you run `mvn test`, Surefire hands execution to whatever suite `${suite.file}` points at. Without this block, Maven would just run classes named `*Test` with no suite/parallel/parameter awareness. |

### 2.2 config.properties (src/main/resources)
Environment configuration, loaded once by `ConfigReader`. Keeping these values out of code means switching environments requires zero recompilation.

| Key | Purpose |
|---|---|
| `baseUrl` | The URL `BaseTest.setUp()` opens before every test. Point it at staging/prod as needed. |
| `browser` | Fallback browser when testng.xml doesn't inject one (testng.xml's `<parameter>` normally wins). |
| `headless` | `true` runs browsers without a UI — required on CI runners with no display. |
| `implicitWait` | Global implicit wait (seconds) applied to the driver in `setUp()`. |
| `explicitWait` | Ceiling (seconds) for the `WebDriverWait` used in `BasePage`. |

**Override precedence:** `ConfigReader.get()` checks JVM system properties first, so `mvn test -Dheadless=true -DbaseUrl=https://staging...` beats the file. This is how the same codebase serves local runs and CI without edits.

### 2.3 testng.xml (project root) — main regression suite
The orchestration file TestNG reads at startup.

- `parallel="tests" thread-count="3"` — each `<test>` block runs on its own thread; with three blocks, three browsers run concurrently.
- `<listeners>` — registers `TestListener` globally so reporting/screenshots need no per-class annotation.
- Three `<test>` blocks (Chrome, Firefox, Edge), each containing the same five test classes but a different `<parameter name="browser">`. That parameter is what `@Parameters({"browser"})` in `BaseTest.setUp()` receives — this is the entire cross-browser mechanism: same tests, different injected value.

### 2.4 smoke-testng.xml (project root) — fast sanity suite
A second suite for quick feedback (used by CI on every push):

- `<groups><run><include name="smoke"/></run></groups>` — runs only methods annotated `groups = {"smoke"}` (TC-001, TC-006, TC-011, TC-017, TC-018).
- `parallel="methods" thread-count="4"` — method-level parallelism: four smoke tests execute simultaneously, each in its own Chrome instance (safe because `DriverFactory` is ThreadLocal).
- Run it with: `mvn clean test -Dsuite.file=smoke-testng.xml`.

### 2.5 log4j2.xml (src/main/resources)
Logging configuration, picked up automatically by Log4j2 from the classpath.

- **Console appender** — live, timestamped output while the suite runs.
- **RollingFile appender** — writes `logs/automation.log`, rolls the file at 10 MB, keeps 5 gzipped backups so logs never grow unbounded.
- **Logger `com.swaglabs` at INFO** — framework classes log normally; **Root at WARN** silences noisy Selenium/HTTP-client internals so the log stays readable.
- Usage in code: `private static final Logger log = LogManager.getLogger(MyClass.class);` then `log.info("...")`.

### 2.6 .github/workflows/ci.yml
GitHub Actions pipeline — makes the suite run automatically.

| Part | What it does |
|---|---|
| `on: push / pull_request / schedule` | Runs on every push and PR to `main`, plus a nightly run at 02:00 UTC. |
| `setup-java` with `cache: maven` | Installs JDK 17 and caches `~/.m2` so dependency download doesn't repeat every build. |
| Run step | `mvn clean test -Dheadless=true -Dsuite.file=smoke-testng.xml` — headless because CI runners have no display; smoke suite for speed (switch to `testng.xml` for full nightly regression). |
| Upload artifact with `if: always()` | Publishes the `reports/` folder (Extent HTML + screenshots) as a downloadable build artifact **even when tests fail** — which is exactly when you need the report most. |

### 2.7 .gitignore
Keeps generated and machine-local content out of version control: `target/` (compiled classes), `reports/` and `logs/` (runtime output), and IDE folders (`.idea/`, `.vscode/`). Test *data* (`LoginData.xlsx`) is deliberately **not** ignored — it's an input, not an output.

---

## 3. Class-by-Class and Method-by-Method Explanation

### base/DriverFactory.java
Thread-safe browser factory using `ThreadLocal<WebDriver>` — the key to parallel execution. Each TestNG thread gets its own isolated driver.
- `initDriver(browser, headless)` — switches on the browser name, resolves the driver binary via WebDriverManager, applies options (headless, window size), stores the instance in the ThreadLocal, and returns it.
- `getDriver()` — returns the driver bound to the *current* thread (used by the listener to take screenshots).
- `quitDriver()` — quits the browser and calls `ThreadLocal.remove()` to prevent memory leaks in thread pools.

### base/BaseTest.java
Parent of every test class; owns lifecycle so tests stay clean.
- `beforeSuite()` (`@BeforeSuite`) — initializes the Extent report once for the run.
- `afterSuite()` (`@AfterSuite`) — flushes (writes) the HTML report.
- `setUp(browser)` (`@BeforeMethod`, `@Parameters("browser")`) — reads the browser name injected by `testng.xml`, creates the driver, sets the implicit wait from config, and opens the base URL. Because it runs before *each* test, every test starts from a clean browser.
- `tearDown()` (`@AfterMethod`) — quits the driver, guaranteeing test isolation even after failures (`alwaysRun = true`).

### base/BasePage.java
Abstract parent for all page objects. Wraps Selenium with explicit waits so pages are flake-resistant.
- Constructor — stores the driver and creates a 10-second `WebDriverWait`.
- `click(locator)` — waits until clickable, then clicks.
- `type(locator, text)` — waits for visibility, clears, types.
- `getText(locator)` — waits for visibility, returns text.
- `isDisplayed(locator)` — short 5-second wait returning true/false instead of throwing; used for state checks and negative assertions.
- `getElements(locator)` — waits for at least one, then returns the full list.

### utils/ConfigReader.java
- Static block loads `config.properties` from the classpath exactly once.
- `get(key)` — returns the value, but a JVM system property wins (`mvn test -Dheadless=true` overrides the file) — handy for CI.

### utils/ExcelUtils.java
- `readSheet(filePath, sheetName)` — opens the workbook with Apache POI, skips the header row, and converts every cell to a String via `DataFormatter` (so numbers like ZIP codes don't come back as `560001.0`). Returns `Object[][]`, the exact shape a TestNG `@DataProvider` needs.

### utils/ExtentReportManager.java
Singleton around ExtentReports with a `ThreadLocal<ExtentTest>` so parallel tests each write to their own report node without interleaving logs.
- `initReport()` — creates a `SparkReporter` writing to `reports/ExtentReport_<timestamp>.html`, dark theme, titles set. `synchronized` so parallel `@BeforeSuite` calls can't create two reports.
- `createTest(name, description)` — adds a node to the report and binds it to the current thread.
- `getTest()` — returns the current thread's node for logging.
- `flushReport()` — writes the accumulated results to disk.

### utils/ScreenshotUtils.java
- `capture(driver, testName)` — casts the driver to `TakesScreenshot`, saves a PNG to `reports/screenshots/<test>_<epoch>.png`, and returns the path (null-safe on error).

### utils/TestListener.java (implements `ITestListener`)
Registered in `testng.xml`; TestNG calls these hooks automatically:
- `onTestStart` — creates the Extent node using the test's method name and `@Test(description=...)`.
- `onTestSuccess` — logs PASS.
- `onTestFailure` — logs FAIL with the thrown exception and embeds a screenshot captured from the current thread's driver.
- `onTestSkipped` — logs SKIP.

### pages/LoginPage.java
Locators: username, password, login button, error banner.
- `login(user, pass)` — types both fields, clicks Login, returns a `ProductsPage` (fluent navigation: successful actions return the next page object).
- `loginExpectingFailure(user, pass)` — same steps but stays on `LoginPage`, for negative tests.
- `getErrorMessage()` — text of the red error banner.
- `isAt()` — verifies the login button is visible (page identity check).

### pages/ProductsPage.java
- `isAt()` — confirms the "Products" title.
- `addToCart(name)` / `removeFromCart(name)` — builds SwagLabs's predictable button IDs (`add-to-cart-sauce-labs-backpack`) dynamically from the product name.
- `getCartCount()` — parses the cart badge; returns 0 if absent.
- `sortBy(text)` — selects a sort option via `Select`.
- `getProductNames()` / `getProductPrices()` — lists in display order (prices parsed to `double` for sort assertions).
- `openProduct(name)` — clicks a product title, returns `ProductDetailPage`.
- `goToCart()` — returns `CartPage`.
- `logout()` — opens the burger menu, clicks Logout, returns `LoginPage`.

### pages/ProductDetailPage.java
- `getName()` / `getPrice()` — detail values for consistency checks.
- `addToCart()` — detail-page add button.
- `backToProducts()` — returns to the catalog.

### pages/CartPage.java
- `getItemNames()` — items currently in the cart.
- `removeItem(name)` — removes by dynamic ID.
- `isEmpty()` — true when no items remain.
- `checkout()` — proceeds to `CheckoutPage`; `continueShopping()` — back to catalog.

### pages/CheckoutPage.java
Covers step one (info), step two (overview) and completion.
- `fillInformation(first, last, zip)` — fills the buyer form and continues.
- `continueWithoutInfo()` — clicks Continue blank (validation test).
- `getErrorMessage()` — form validation error.
- `amountFrom(locator)` (private) — extracts the number after `$` from labels like "Item total: $39.98".
- `getItemTotal()` / `getTax()` / `getTotal()` — numeric summary values.
- `finish()` — places the order; `getConfirmationMessage()` — the "Thank you for your order!" header.

### Test classes
Each extends `BaseTest`, so it inherits driver/report lifecycle. Each `@Test` has a `description` starting with its TC ID for traceability to the manual cases. `LoginTests.loginData()` is the `@DataProvider` feeding TC-005 from `LoginData.xlsx` — add a row to the spreadsheet and a new test iteration runs with no code change.

---

## 4. End-to-End Execution Walkthrough

Command: `mvn clean test` (Surefire picks up `testng.xml`).

1. **TestNG parses testng.xml.** `parallel="tests" thread-count="3"` means the Chrome, Firefox, and Edge `<test>` blocks each get a thread and run simultaneously. The `TestListener` is registered globally.
2. **`@BeforeSuite`** → `ExtentReportManager.initReport()` creates one timestamped HTML report (synchronized, so only once).
3. **Per test method, per browser thread:**
   - `@BeforeMethod setUp("firefox")` — the browser parameter from that thread's `<test>` block is injected. `DriverFactory.initDriver` builds a Firefox instance and stores it in *that thread's* ThreadLocal slot; the base URL opens.
   - Listener `onTestStart` creates a report node for the method.
   - The `@Test` body runs: it instantiates page objects, chains fluent actions (`login(...).addToCart(...).goToCart().checkout()...`), and asserts. Every element interaction inside a page routes through `BasePage`'s wait-wrapped `click`/`type`/`getText`.
   - On success → listener logs PASS. On assertion/exception → listener logs FAIL, grabs `DriverFactory.getDriver()` (thread-correct driver), saves a screenshot, embeds it in the report.
   - `@AfterMethod tearDown()` quits the browser — no state bleeds into the next test.
4. **Data-driven tests** (TC-005): TestNG calls `loginData()`, `ExcelUtils` returns one `Object[]` per Excel row, and the test method executes once per row — each with its own fresh browser thanks to `@BeforeMethod`.
5. **`@AfterSuite`** → `flushReport()` writes `reports/ExtentReport_<timestamp>.html` with per-browser, per-test results and failure screenshots.

### How to run
```bash
mvn clean test                          # full cross-browser parallel suite
mvn clean test -Dheadless=true          # headless (CI)
mvn clean test -Dgroups=smoke           # smoke tests only
```
To parallelize at method level within one browser instead, change the suite to `parallel="methods" thread-count="4"`.

---

## 5. Manual Test Cases (Traceability: TC ID = automated @Test description ID)

**Common precondition for all:** Browser open at https://www.saucedemo.com. "Logged in" means logged in as `standard_user` / `secret_sauce` unless stated.

### Module: Login (LoginTests.java)

| TC ID | Title | Precondition | Steps | Expected Result |
|---|---|---|---|---|
| TC-001 | Valid login | User on login page | 1. Enter `standard_user` 2. Enter `secret_sauce` 3. Click Login | Products page loads with title "Products" |
| TC-002 | Invalid password | User on login page | 1. Enter `standard_user` 2. Enter `wrong_pass` 3. Click Login | Error: "Username and password do not match any user in this service" |
| TC-003 | Locked-out user | Locked account exists | 1. Enter `locked_out_user` 2. Enter `secret_sauce` 3. Click Login | Error: "Sorry, this user has been locked out." |
| TC-004 | Empty credentials | User on login page | 1. Leave both fields blank 2. Click Login | Error: "Username is required" |
| TC-005 | Data-driven login matrix | LoginData.xlsx prepared | For each data row: 1. Enter username 2. Enter password 3. Click Login | Outcome matches "expected" column (success → Products page; else the specified error) |

### Module: Product Catalog (ProductTests.java)

| TC ID | Title | Precondition | Steps | Expected Result |
|---|---|---|---|---|
| TC-006 | Product count | Logged in | 1. Observe inventory list | Exactly 6 products displayed |
| TC-007 | Sort price low→high | Logged in | 1. Open sort dropdown 2. Select "Price (low to high)" | Products ordered by ascending price |
| TC-008 | Sort name Z→A | Logged in | 1. Open sort dropdown 2. Select "Name (Z to A)" | Products ordered reverse-alphabetically |
| TC-009 | Detail page consistency | Logged in | 1. Note first product's name 2. Click its title | Detail page shows the same name and a $-prefixed price |
| TC-010 | Add to cart from detail | Logged in | 1. Open "Sauce Labs Backpack" 2. Click Add to cart 3. Click Back to products | Cart badge shows 1 |

### Module: Cart (CartTests.java)

| TC ID | Title | Precondition | Steps | Expected Result |
|---|---|---|---|---|
| TC-011 | Add single item | Logged in | 1. Click Add to cart on "Sauce Labs Backpack" 2. Open cart | Badge shows 1; cart lists the Backpack |
| TC-012 | Add multiple items | Logged in | 1. Add Backpack, Bike Light, Onesie 2. Open cart | Badge shows 3; cart lists all 3 items |
| TC-013 | Remove item from cart | Logged in; Backpack & Bike Light in cart | 1. Open cart 2. Click Remove on Backpack | Only Bike Light remains |
| TC-014 | Cart persistence | Logged in; Fleece Jacket in cart | 1. Open cart 2. Click Continue Shopping | Badge still shows 1 on the catalog |

### Module: Checkout (CheckoutTests.java)

| TC ID | Title | Precondition | Steps | Expected Result |
|---|---|---|---|---|
| TC-015 | Checkout info validation | Item in cart; on Checkout Step One | 1. Leave all fields blank 2. Click Continue | Error: "First Name is required" |
| TC-016 | Order totals correct | Backpack ($29.99) + Bike Light ($9.99) in cart | 1. Checkout 2. Fill valid info 3. Review Overview page | Item total = $39.98; Total = Item total + Tax |
| TC-017 | Successful checkout | Onesie in cart | 1. Checkout 2. Fill valid info 3. Click Continue 4. Click Finish | "Thank you for your order!" confirmation shown |

### Module: End-to-End & Session (E2ETests.java)

| TC ID | Title | Precondition | Steps | Expected Result |
|---|---|---|---|---|
| TC-018 | Full purchase journey | User logged out | 1. Login 2. Sort price low→high 3. Add Onesie & Bike Light 4. Open cart 5. Checkout 6. Fill info 7. Finish | Order confirmation displayed |
| TC-019 | Logout | Logged in | 1. Open burger menu 2. Click Logout | Login page displayed |
| TC-020 | Direct URL blocked | User logged out | 1. Navigate directly to /inventory.html | Redirected to login with an access-denied error |

---

## 6. Reporting

- **ExtentReports 5 (Spark)** — dark-themed HTML at `reports/ExtentReport_<timestamp>.html`.
- Per-test nodes are created automatically by `TestListener`; pass/fail/skip status logged with exceptions.
- **Failure screenshots** are embedded inline in the report.
- Thread-safe via `ThreadLocal<ExtentTest>`, so parallel cross-browser logs never interleave.
