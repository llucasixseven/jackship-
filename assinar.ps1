param(
    [Parameter(Mandatory=$true)][string]$Chave,
    [Parameter(Mandatory=$true)][ValidatePattern('^[a-zA-Z0-9_][a-zA-Z0-9_.-]*$')][string]$Apelido
)
$ErrorActionPreference='Stop'
$jdk=$env:JAVA_HOME
if (-not $jdk) { $jdk="$env:ProgramFiles\Android\Android Studio\jbr" }
$sign=Join-Path $jdk 'bin\jarsigner.exe'
$inspect=Join-Path $jdk 'bin\keytool.exe'
if (!(Test-Path -LiteralPath $sign) -or !(Test-Path -LiteralPath $inspect)) { throw 'Instale o JDK e confira JAVA_HOME.' }
$store=(Get-Item -LiteralPath $Chave -ErrorAction Stop).FullName
if ($store.StartsWith(($PSScriptRoot+'\'),[StringComparison]::OrdinalIgnoreCase) -or
    [IO.Path]::GetFileName($store) -ieq 'debug.keystore' -or $Apelido -ieq 'androiddebugkey') {
    throw 'Use a chave de upload fora do projeto. Chave de debug nao permitida.'
}
$bundle=Join-Path $PSScriptRoot 'app\build\outputs\bundle\release\app-release.aab'
if (!(Test-Path -LiteralPath $bundle -PathType Leaf)) { throw 'Rode compilar.ps1 antes de assinar.' }
$folder=Join-Path $PSScriptRoot ('app\build\entregas\'+(Get-Date -Format 'yyyyMMdd-HHmmss'))
New-Item -ItemType Directory -Path $folder -ErrorAction Stop | Out-Null
$temp=Join-Path $folder 'pendente.aab'
$dest=Join-Path $folder 'Jackship-Rasante-3.aab'
Write-Host 'Digite a senha apenas no prompt local do JDK.'
& $sign -keystore $store -signedjar $temp $bundle $Apelido
if ($LASTEXITCODE -ne 0) { throw 'Falha ao assinar. Nao envie o arquivo.' }
$result=& $sign '-J-Duser.language=en' '-J-Duser.country=US' -verify $temp
if ($LASTEXITCODE -ne 0 -or ($result -join ' ') -notmatch 'jar verified\.' -or ($result -join ' ') -match 'unsigned entries') {
    throw 'Assinatura incompleta ou invalida. Nao envie o arquivo.'
}
$result | Out-Host
Add-Type -AssemblyName System.IO.Compression.FileSystem
$zip=[IO.Compression.ZipFile]::OpenRead($temp)
try {
    foreach ($name in @('BundleConfig.pb','base/manifest/AndroidManifest.xml','base/assets/game.js','base/assets/three.min.js','base/assets/game.css','base/assets/index.html')) {
        $entry=$zip.GetEntry($name)
        if (!$entry -or $entry.Length -eq 0) { throw ('Ausente no pacote: '+$name) }
    }
} finally { $zip.Dispose() }
$cert=& $inspect '-J-Duser.language=en' -printcert -jarfile $temp
if ($LASTEXITCODE -ne 0 -or ($cert -join ' ') -match 'CN=Android Debug' -or ($cert -join ' ') -notmatch 'SHA256:') {
    throw 'Confira o certificado de upload. Nao envie o arquivo.'
}
$cert | Set-Content -LiteralPath (Join-Path $folder 'certificado-publico.txt') -Encoding UTF8
$cert | Out-Host
Rename-Item -LiteralPath $temp -NewName ([IO.Path]::GetFileName($dest))
$map=Join-Path $PSScriptRoot 'app\build\outputs\mapping\release\mapping.txt'
if (Test-Path -LiteralPath $map) { Copy-Item -LiteralPath $map -Destination $folder }
Get-FileHash -LiteralPath $dest -Algorithm SHA256 | Format-List
Write-Host "Compare o certificado com o do Play Console e valide o pacote com bundletool antes de enviar: $dest"
