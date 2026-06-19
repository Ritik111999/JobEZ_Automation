@echo off
REM Install Appium helper APKs on connected Xiaomi/Android device (without -g flag)
setlocal
for /f "tokens=2*" %%a in ('reg query HKCU\Environment /v ANDROID_HOME 2^>nul') do set "ANDROID_HOME=%%b"
if "%ANDROID_HOME%"=="" set "ANDROID_HOME=%LOCALAPPDATA%\Android\Sdk"
set "ADB=%ANDROID_HOME%\platform-tools\adb.exe"
set "BASE=%~dp0..\node_modules\appium-uiautomator2-driver\node_modules"

echo === Check device ===
"%ADB%" devices
echo.
echo IMPORTANT: On Xiaomi/MIUI enable Developer options:
echo   - USB debugging (Security settings)
echo   - Install via USB
echo Watch your phone and tap Allow when prompted.
echo.
pause

echo === Installing io.appium.settings ===
"%ADB%" install -r "%BASE%\io.appium.settings\apks\settings_apk-debug.apk"
echo.
echo === Installing UiAutomator2 server ===
"%ADB%" install -r "%BASE%\appium-uiautomator2-server\apks\appium-uiautomator2-server-v7.7.1.apk"
echo.
echo === Installing UiAutomator2 server test APK ===
"%ADB%" install -r "%BASE%\appium-uiautomator2-server\apks\appium-uiautomator2-server-debug-androidTest.apk"
echo.
echo === Verify ===
"%ADB%" shell pm list packages | findstr /i appium
pause
