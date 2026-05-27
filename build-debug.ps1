param(
    [switch]$SkipTests
)

$ErrorActionPreference = "Stop"

$projectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$javaHome = "C:\Program Files\Android\Android Studio\jbr"
$sdkRoot = Join-Path $env:LOCALAPPDATA "Android\Sdk"

if (!(Test-Path $javaHome)) {
    throw "Android Studio JBR not found: $javaHome"
}
if (!(Test-Path $sdkRoot)) {
    throw "Android SDK not found: $sdkRoot"
}

$drive = $null
foreach ($letter in "Z","Y","X","W","V","U","T") {
    if (!(Test-Path "$letter`:\")) {
        $drive = "$letter`:"
        break
    }
}
if ($null -eq $drive) {
    throw "No free temporary drive letter is available."
}

$env:JAVA_HOME = $javaHome
$env:ANDROID_HOME = $sdkRoot
$env:ANDROID_SDK_ROOT = $sdkRoot
$env:Path = "$javaHome\bin;$sdkRoot\platform-tools;$env:Path"

try {
    cmd /c "subst $drive `"$projectRoot`"" | Out-Null
    Push-Location "$drive\"
    if (!$SkipTests) {
        .\gradlew.bat testDebugUnitTest --no-daemon
    }
    .\gradlew.bat assembleDebug --no-daemon
}
finally {
    Pop-Location -ErrorAction SilentlyContinue
    if ($drive) {
        cmd /c "subst $drive /D" | Out-Null
    }
}

Write-Host "APK: $projectRoot\app\build\outputs\apk\debug\app-debug.apk"
