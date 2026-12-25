$ErrorActionPreference='Stop'
Set-Location -LiteralPath $PSScriptRoot
if (-not $env:JAVA_HOME -and (Test-Path "$env:ProgramFiles\Android\Android Studio\jbr\bin\java.exe")) {
    $env:JAVA_HOME="$env:ProgramFiles\Android\Android Studio\jbr"
}
if (-not $env:ANDROID_HOME) {
    if ($env:ANDROID_SDK_ROOT) { $env:ANDROID_HOME=$env:ANDROID_SDK_ROOT }
    else { $env:ANDROID_HOME="$env:LOCALAPPDATA\Android\Sdk" }
}
if (-not (Test-Path "$env:ANDROID_HOME\platforms\android-36\android.jar")) { throw 'Instale SDK Platform 36 pelo SDK Manager do Android Studio.' }
if (-not (Test-Path "$env:ANDROID_HOME\build-tools\36.0.0")) { throw 'Instale Android SDK Build-Tools 36.0.0 pelo SDK Manager.' }
$base=Join-Path $PSScriptRoot '.gradle\bootstrap'
New-Item -ItemType Directory -Force -Path $base | Out-Null
$archive=Join-Path $base 'gradle-9.3.1-bin.zip'
if (-not (Test-Path -LiteralPath $archive)) {
    Invoke-WebRequest -UseBasicParsing -Uri 'https://services.gradle.org/distributions/gradle-9.3.1-bin.zip' -OutFile $archive
}
$sha='b266d5ff6b90eada6dc3b20cb090e3731302e553a27c5d3e4df1f0d76beaff06'
if ((Get-FileHash -LiteralPath $archive -Algorithm SHA256).Hash -ne $sha) { throw 'Gradle divergente. Verifique o download antes de continuar.' }
$run=Join-Path $base ([guid]::NewGuid().ToString())
Expand-Archive -LiteralPath $archive -DestinationPath $run
$gradle=Join-Path $run 'gradle-9.3.1\bin\gradle.bat'
& $gradle --no-daemon wrapper --gradle-version 9.3.1 --distribution-type bin --gradle-distribution-sha256-sum $sha
if ($LASTEXITCODE) { throw 'Falha ao gerar o Gradle Wrapper.' }
if ((Get-FileHash -LiteralPath '.\gradle\wrapper\gradle-wrapper.jar' -Algorithm SHA256).Hash -ne 'b3a875ddc1f044746e1b1a55f645584505f4a10438c1afea9f15e92a7c42ec13') { throw 'Wrapper divergente.' }
& $gradle --no-daemon :app:assembleDebug :app:lintDebug
if ($LASTEXITCODE) { throw 'Falha no teste de compilacao ou lint.' }
Write-Host 'APK de desenvolvimento em app\build\outputs\apk\debug'
& $gradle --no-daemon :app:checkBeta :app:lintRelease :app:bundleRelease
if ($LASTEXITCODE) { throw 'Falha na verificacao ou compilacao da beta.' }
Write-Host 'AAB sem assinatura. Para enviar, gere a variante release assinada pelo Android Studio ou rode assinar.ps1 com a chave de upload.'
Get-FileHash -LiteralPath 'app\build\outputs\bundle\release\app-release.aab' -Algorithm SHA256
