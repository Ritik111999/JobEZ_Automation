# JobEZ Automation

Cross-platform QA automation for **JobEZ** — Customer/Vendor mobile apps (Appium) and Admin PWA (Selenium).

## Tech Stack

| Layer | Tools |
|-------|-------|
| Language | Java 21 |
| Build | Maven 3.9+ |
| Mobile | Appium 2.x, UiAutomator2, XCUITest |
| Web | Selenium WebDriver 4.x, WebDriverManager |
| Tests | TestNG, Page Object Model |
| CI | GitHub Actions |

## Project Structure

```
JobEz_Automation/
├── .github/workflows/test-pipeline.yml
├── config/
│   ├── mobile-config.properties       # Target platform (android/ios) & Appium caps
│   └── web-config.properties          # Admin PWA browser capabilities
├── scripts/                           # Appium/env setup (Windows)
├── src/main/java/com/jobez/
│   ├── common/                        # Shared enums & constants ONLY
│   │   ├── ConfigConstants.java
│   │   ├── config/DomainConfigLoader.java
│   │   └── enums/PlatformType, UserRole, BrowserType
│   ├── mobile/                        # STRICTLY APPIUM
│   │   ├── base/MobileBasePage.java
│   │   ├── config/MobileConfigReader.java
│   │   ├── driver/
│   │   ├── pages/                     # Dual-locator POMs (@AndroidFindBy + @iOSXCUITFindBy)
│   │   └── utils/MobileGestures.java
│   └── web/                           # STRICTLY WEBDRIVER
│       ├── base/WebBasePage.java
│       ├── config/WebConfigReader.java
│       ├── driver/
│       ├── pages/
│       └── utils/WebElementUtils, ScreenshotUtils
└── src/test/java/com/jobez/
    ├── common/data/                   # Shared test data providers
    ├── common/tests/                  # Sanity tests
    ├── mobile/base/ + mobile/tests/
    ├── web/base/ + web/tests/ + web/listeners/
    └── e2e/base/ + e2e/flows/ + e2e/support/
```

## Run Tests

```powershell
# Sanity (config only — no device/browser)
mvn test

# Mobile-only (Appium + device)
mvn test -DsuiteXmlFile=testng-mobile.xml

# Admin PWA (browser)
mvn test -DsuiteXmlFile=testng-web.xml

# E2E dual-driver (Appium + device + browser)
mvn test -DsuiteXmlFile=testng-e2e.xml

# Compile only
mvn clean compile test-compile
```

## Prerequisites

- Java JDK 21, Maven 3.9+, Node.js 18+ (Appium server)
- Android device/emulator or iOS device/simulator (mobile tests)
- Chrome/Firefox/Edge (Admin PWA tests)

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\setup-env.ps1
npm run setup:appium
npm run appium   # before mobile tests
```

## Writing Page Objects

- **Mobile POMs** → `com.jobez.mobile.pages`, extend `MobileBasePage`, dual locators
- **Admin PWA POMs** → `com.jobez.web.pages`, extend `WebBasePage`
- **E2E flows** → `com.jobez.e2e.flows`, extend `CrossPlatformBaseTest`

## Git Remote

```text
origin → https://github.com/Ritik111999/JobEZ_Automation.git
```
