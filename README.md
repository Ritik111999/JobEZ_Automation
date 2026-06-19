# JobEZ Automation

Cross-platform QA automation framework for **JobEZ** — Customer/Vendor mobile apps (Appium) and Admin PWA (Selenium).

## Tech Stack

| Layer | Tools |
|-------|-------|
| Language | Java 21 |
| Build | Maven 3.9+ |
| Mobile | Appium 2.x, UiAutomator2, XCUITest |
| Web | Selenium WebDriver 4.x, WebDriverManager |
| Tests | TestNG, Page Object Model |

## Prerequisites

- **Java JDK 21** — `java -version`
- **Apache Maven** — `mvn -version`
- **Node.js 18+** — for local Appium server
- **Android**: Android SDK, USB debugging enabled device/emulator
- **iOS** (macOS only): Xcode, real device or simulator
- **Web**: Chrome/Firefox/Edge browser

### Environment variables (Windows)

Run once to configure `JAVA_HOME`, `MAVEN_HOME`, `ANDROID_HOME`, and `PATH`:

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\setup-env.ps1
```

Verify anytime:

```powershell
.\scripts\check-env.bat
```

**Restart Cursor/terminal** after running setup so new sessions pick up the variables.

## Quick Setup

### 1. Clone and install Java dependencies

```powershell
cd "C:\Users\ritik thakre\OneDrive\Desktop\JobEz_Automation"
mvn clean install -DskipTests
```

### 2. Install Appium server and mobile drivers

```powershell
npm run setup:appium
```

### 3. Configure environment

Edit `config/config.properties`:

- Set `platform=WEB`, `ANDROID`, or `IOS`
- Update `admin.base.url` for Admin PWA tests
- Update `android.app.package`, `android.app.activity`, or `ios.bundle.id` for mobile

Optional local overrides (not committed): `config/config.local.properties`

### 4. Start Appium (mobile tests only)

```powershell
npm run appium
```

### 5. Appium Inspector (element inspection)

Appium Inspector is a **separate desktop app** from the Appium server. It is used to inspect mobile UI, export XML hierarchy, and find stable locators for POM classes.

**Installed:** Appium Inspector v2026.5.1 (via winget). Open it from the Start menu.

**Workflow:**

1. Start Appium server: `npm run appium`
2. Connect Android device or emulator (`adb devices`)
3. Open **Appium Inspector**
4. Set connection:
   - Remote Host: `127.0.0.1`
   - Remote Port: `4723`
   - Remote Path: `/`
5. Load capabilities from:
   - Android → `config/appium-inspector-android.json`
   - iOS → `config/appium-inspector-ios.json`
6. Update `appPackage`, `appActivity`, or `bundleId` to match your app
7. Click **Start Session** → inspect elements → copy XML for POM generation

> **Admin PWA (web):** Use Chrome DevTools (F12) instead of Appium Inspector.

### 6. Run tests

```powershell
# Run full suite
mvn test

# Run with platform override
mvn test -Dplatform=ANDROID

# Compile only
mvn clean compile test-compile
```

## Project Structure

```
JobEz_Automation/
├── config/
│   ├── config.properties              # Environment & device settings
│   ├── appium-inspector-android.json  # Inspector caps for Android
│   └── appium-inspector-ios.json      # Inspector caps for iOS
├── src/main/java/com/cora/
│   ├── base/BasePage.java      # Shared wait & interaction helpers
│   ├── config/ConfigReader.java
│   ├── driver/                 # DriverFactory, DriverManager
│   ├── enums/                  # Platform, BrowserType
│   └── pages/                  # POM classes go here
├── src/test/java/com/cora/
│   ├── base/BaseTest.java      # Test lifecycle (setup/teardown)
│   └── tests/                  # TestNG test classes
├── testng.xml
├── pom.xml
└── package.json                # Local Appium server
```

## Writing Page Objects

Place mobile POM classes in `com.cora.pages` using:

- `@AndroidFindBy` + `@iOSXCUITFindBy` for cross-platform mobile
- `@FindBy` for Admin PWA web screens
- Extend `BasePage` for built-in explicit waits

## Git Remote

```text
origin → https://github.com/Ritik111999/JobEZ_Automation.git
```

```powershell
git add .
git commit -m "Your message"
git push -u origin main
```

## Troubleshooting

| Issue | Fix |
|-------|-----|
| Appium connection refused | Run `npm run appium` first |
| Android device not found | Run `adb devices`, enable USB debugging |
| Browser driver mismatch | WebDriverManager auto-downloads drivers on first run |
| Config key missing | Check `config/config.properties` spelling |
