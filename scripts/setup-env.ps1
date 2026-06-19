# JobEZ Automation - Windows environment setup
# Run once in PowerShell:  .\scripts\setup-env.ps1
# Re-open terminal/Cursor after running for changes to take effect.

$ErrorActionPreference = "Stop"

$javaHome   = "C:\Program Files\Java\jdk-21"
$mavenHome  = "C:\Users\ritik thakre\tools\apache-maven-3.9.9"
$androidSdk = "$env:LOCALAPPDATA\Android\Sdk"

function Test-RequiredPath {
    param([string]$Path, [string]$Label)
    if (-not (Test-Path $Path)) {
        throw "$Label not found at: $Path"
    }
}

Test-RequiredPath $javaHome   "JAVA_HOME (JDK 21)"
Test-RequiredPath $mavenHome  "MAVEN_HOME"
Test-RequiredPath $androidSdk "Android SDK"
Test-RequiredPath (Join-Path $androidSdk "platform-tools\adb.exe") "Android platform-tools (adb)"

$pathEntries = @(
    "$javaHome\bin",
    "$mavenHome\bin",
    "$androidSdk\platform-tools",
    "$androidSdk\emulator",
    "$androidSdk\tools"
)

# --- Set user-level variables ---
[Environment]::SetEnvironmentVariable("JAVA_HOME", $javaHome, "User")
[Environment]::SetEnvironmentVariable("MAVEN_HOME", $mavenHome, "User")
[Environment]::SetEnvironmentVariable("ANDROID_HOME", $androidSdk, "User")
[Environment]::SetEnvironmentVariable("ANDROID_SDK_ROOT", $androidSdk, "User")

Write-Host "[OK] JAVA_HOME        = $javaHome"
Write-Host "[OK] MAVEN_HOME       = $mavenHome"
Write-Host "[OK] ANDROID_HOME     = $androidSdk"
Write-Host "[OK] ANDROID_SDK_ROOT = $androidSdk"

# --- Update user PATH (append missing entries only) ---
$userPath = [Environment]::GetEnvironmentVariable("Path", "User")
if ([string]::IsNullOrWhiteSpace($userPath)) { $userPath = "" }

$segments = @($userPath -split ';' | Where-Object { $_ -and $_.Trim() -ne '' })
$updated = [System.Collections.Generic.List[string]]::new()
foreach ($segment in $segments) {
    $updated.Add([string]$segment)
}

foreach ($entry in $pathEntries) {
    $normalized = $entry.TrimEnd('\')
    $exists = $updated | Where-Object { $_.TrimEnd('\').ToLower() -eq $normalized.ToLower() }
    if (-not $exists) {
        $updated.Add($entry)
        Write-Host "[ADD] PATH += $entry"
    } else {
        Write-Host "[SKIP] PATH already contains $entry"
    }
}

$newPath = ($updated | Select-Object -Unique) -join ';'
[Environment]::SetEnvironmentVariable("Path", $newPath, "User")

# --- Apply to current session ---
$env:JAVA_HOME = $javaHome
$env:MAVEN_HOME = $mavenHome
$env:ANDROID_HOME = $androidSdk
$env:ANDROID_SDK_ROOT = $androidSdk
$env:Path = $newPath + ';' + [Environment]::GetEnvironmentVariable("Path", "Machine")

Write-Host ""
Write-Host "=== Verification (current session) ==="
java -version
Write-Host "adb: $(adb version 2>&1 | Select-Object -First 1)"
Write-Host "mvn: $(mvn -version 2>&1 | Select-Object -First 1)"
Write-Host ""
Write-Host "Done. Restart Cursor/terminal so all new windows pick up the variables."
