@echo off
REM Quick env check for JobEZ automation stack
REM Loads user-level variables so this works without restarting the terminal.

for /f "tokens=2*" %%a in ('reg query HKCU\Environment /v JAVA_HOME 2^>nul') do set "JAVA_HOME=%%b"
for /f "tokens=2*" %%a in ('reg query HKCU\Environment /v MAVEN_HOME 2^>nul') do set "MAVEN_HOME=%%b"
for /f "tokens=2*" %%a in ('reg query HKCU\Environment /v ANDROID_HOME 2^>nul') do set "ANDROID_HOME=%%b"
for /f "tokens=2*" %%a in ('reg query HKCU\Environment /v ANDROID_SDK_ROOT 2^>nul') do set "ANDROID_SDK_ROOT=%%b"

if defined JAVA_HOME set "PATH=%JAVA_HOME%\bin;%PATH%"
if defined MAVEN_HOME set "PATH=%MAVEN_HOME%\bin;%PATH%"
if defined ANDROID_HOME (
    set "PATH=%ANDROID_HOME%\platform-tools;%ANDROID_HOME%\emulator;%ANDROID_HOME%\tools;%PATH%"
)

echo === Core Variables ===
echo JAVA_HOME=%JAVA_HOME%
echo MAVEN_HOME=%MAVEN_HOME%
echo ANDROID_HOME=%ANDROID_HOME%
echo ANDROID_SDK_ROOT=%ANDROID_SDK_ROOT%
echo.
echo === Tool Versions ===
where java 2>nul && java -version 2>&1 | findstr /i version
where mvn 2>nul && mvn -version 2>&1 | findstr /i "Apache Maven"
where node 2>nul && node -v
where adb 2>nul && adb version 2>&1 | findstr /i version
echo.
echo === adb devices ===
where adb >nul 2>&1 && adb devices || echo [WARN] adb not found - run scripts\setup-env.ps1
echo.
if "%JAVA_HOME%"=="" echo [WARN] JAVA_HOME is not set - run scripts\setup-env.ps1
if "%ANDROID_HOME%"=="" echo [WARN] ANDROID_HOME is not set - run scripts\setup-env.ps1
