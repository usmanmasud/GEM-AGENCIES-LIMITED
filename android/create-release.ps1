# Builds the signed file for Google Play. The first run also creates your signing key.
param([SecureString]$Password)
$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot

if (-not $env:JAVA_HOME) { $env:JAVA_HOME = "$HOME\.jdks\temurin-21" }
$keytool = "$env:JAVA_HOME\bin\keytool.exe"
if (-not (Test-Path $keytool)) { throw "JDK 21 not found. Set JAVA_HOME to its folder." }

$hasKey = Test-Path 'upload.jks'
$hasProperties = Test-Path 'keystore.properties'
if ($hasKey -ne $hasProperties) {
    throw 'Only one of upload.jks and keystore.properties is here. Restore the other from your backup.'
}

if (-not $hasKey) {
    if (-not $Password) {
        $Password = Read-Host 'Choose a signing password (12 or more letters and numbers)' -AsSecureString
        $again = Read-Host 'Type it again' -AsSecureString
        if ((New-Object Net.NetworkCredential('', $again)).Password -cne (New-Object Net.NetworkCredential('', $Password)).Password) {
            throw 'The passwords do not match. Nothing was created.'
        }
    }
    $plain = (New-Object Net.NetworkCredential('', $Password)).Password
    if ($plain -cnotmatch '^[A-Za-z0-9]{12,}$') { throw 'Use 12 or more letters and numbers only. Nothing was created.' }

    $env:GEM_KEY_PASSWORD = $plain
    try {
        & $keytool -genkeypair -keystore upload.jks -storetype PKCS12 -alias upload -keyalg RSA -keysize 2048 -validity 10000 -dname 'CN=GEM Agencies Limited' -storepass:env GEM_KEY_PASSWORD
        if ($LASTEXITCODE -ne 0) { throw 'Could not create the signing key.' }
    } finally { Remove-Item Env:GEM_KEY_PASSWORD }
    [IO.File]::WriteAllText("$PSScriptRoot\keystore.properties", "storeFile=upload.jks`nstorePassword=$plain`nkeyAlias=upload`nkeyPassword=$plain`n")
}

& .\gradlew.bat bundleRelease
if ($LASTEXITCODE -ne 0) { throw 'The build failed. See the messages above.' }

Write-Host "`nReady to upload: $PSScriptRoot\app\build\outputs\bundle\release\app-release.aab"
Write-Host 'Back up upload.jks and keystore.properties somewhere private. Never share them.'
