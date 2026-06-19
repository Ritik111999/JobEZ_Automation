# Start Appium with Android SDK / Java env vars (required by UiAutomator2 driver)
$ErrorActionPreference = "Stop"

$javaHome   = [Environment]::GetEnvironmentVariable("JAVA_HOME", "User")
$mavenHome  = [Environment]::GetEnvironmentVariable("MAVEN_HOME", "User")
$androidSdk = [Environment]::GetEnvironmentVariable("ANDROID_HOME", "User")

if ([string]::IsNullOrWhiteSpace($javaHome)) {
    $javaHome = "C:\Program Files\Java\jdk-21"
}
if ([string]::IsNullOrWhiteSpace($androidSdk)) {
    $androidSdk = "$env:LOCALAPPDATA\Android\Sdk"
}

$env:JAVA_HOME = $javaHome
$env:MAVEN_HOME = $mavenHome
$env:ANDROID_HOME = $androidSdk
$env:ANDROID_SDK_ROOT = $androidSdk

$pathPrefix = @(
    "$javaHome\bin",
    "$androidSdk\platform-tools",
    "$androidSdk\emulator",
    "$androidSdk\tools"
) -join ";"

$env:Path = "$pathPrefix;$env:Path"

Write-Host "[Appium] JAVA_HOME=$env:JAVA_HOME"
Write-Host "[Appium] ANDROID_HOME=$env:ANDROID_HOME"
Write-Host "[Appium] Starting server on http://127.0.0.1:4723 ..."
Write-Host ""

Set-Location $PSScriptRoot\..
npx appium
