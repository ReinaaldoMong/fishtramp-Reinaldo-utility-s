param([ValidateSet('build','runClient','runServer')][string]$Tarea = 'build')
$ErrorActionPreference = 'Stop'
Set-Location -LiteralPath $PSScriptRoot
[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
$ProgressPreference = 'SilentlyContinue'
$toolsDir = Join-Path $PSScriptRoot '.tools'
New-Item -ItemType Directory -Force -Path $toolsDir | Out-Null

function Get-Sha256Text([object]$Content) {
    # Windows PowerShell puede devolver Content como byte[] para application/octet-stream.
    if ($Content -is [byte[]]) {
        $text = [System.Text.Encoding]::UTF8.GetString($Content)
    } else {
        $text = [string]$Content
    }
    $text = $text.Trim().Trim([char]0xFEFF).Trim()
    if ($text -notmatch '^[a-fA-F0-9]{64}$') {
        throw 'El servidor no devolvio un checksum SHA256 valido para Gradle.'
    }
    return $text
}

function Download-Checked([string]$Uri, [string]$Target, [string]$Checksum) {
    if (-not (Test-Path -LiteralPath $Target)) {
        $partial = $Target + '.partial'
        Invoke-WebRequest -UseBasicParsing -Uri $Uri -OutFile $partial
        Move-Item -LiteralPath $partial -Destination $Target -Force
    }
    $actual = (Get-FileHash -LiteralPath $Target -Algorithm SHA256).Hash
    if ($actual -ne $Checksum.Trim()) {
        throw "La descarga no coincide con su SHA256: $Target. Borra solo ese ZIP y vuelve a intentar."
    }
}

try {
    Write-Host 'Preparando Java 21 y Gradle. La primera vez necesita Internet y puede tardar varios minutos.'
    $jdkRoot = Join-Path $toolsDir 'jdk'
    $javac = Get-ChildItem -LiteralPath $jdkRoot -Filter javac.exe -File -Recurse -ErrorAction SilentlyContinue | Select-Object -First 1
    if (-not $javac) {
        $assets = Invoke-RestMethod -Uri 'https://api.adoptium.net/v3/assets/latest/21/hotspot?architecture=x64&image_type=jdk&os=windows&vendor=eclipse'
        $asset = @($assets)[0]
        if (-not $asset.binary.package.link -or -not $asset.binary.package.checksum) { throw 'No se encontro Java 21 para Windows x64.' }
        $jdkZip = Join-Path $toolsDir 'jdk21.zip'
        Download-Checked $asset.binary.package.link $jdkZip $asset.binary.package.checksum
        Expand-Archive -LiteralPath $jdkZip -DestinationPath $jdkRoot -Force
        $javac = Get-ChildItem -LiteralPath $jdkRoot -Filter javac.exe -File -Recurse | Select-Object -First 1
    }
    if (-not $javac) { throw 'No se encontro javac.exe despues de extraer Java.' }
    $env:JAVA_HOME = Split-Path (Split-Path $javac.FullName -Parent) -Parent
    $env:Path = (Join-Path $env:JAVA_HOME 'bin') + ';' + $env:Path
    $env:GRADLE_USER_HOME = Join-Path $toolsDir 'gradle-cache'

    $gradleVersion = '8.12'
    $gradleRoot = Join-Path $toolsDir "gradle-$gradleVersion"
    $gradleBin = Join-Path $gradleRoot 'bin\gradle.bat'
    if (-not (Test-Path -LiteralPath $gradleBin)) {
        $gradleUrl = "https://services.gradle.org/distributions/gradle-$gradleVersion-bin.zip"
        $shaResponse = Invoke-WebRequest -UseBasicParsing -Uri ($gradleUrl + '.sha256')
        $sha = Get-Sha256Text $shaResponse.Content
        $gradleZip = Join-Path $toolsDir 'gradle.zip'
        Download-Checked $gradleUrl $gradleZip $sha
        Expand-Archive -LiteralPath $gradleZip -DestinationPath $toolsDir -Force
    }
    & $gradleBin --no-daemon --console=plain $Tarea
    if ($LASTEXITCODE -ne 0) { throw "Gradle termino con error $LASTEXITCODE. Copia el error para revisarlo." }
    if ($Tarea -eq 'build') {
        $jarPath = Join-Path $PSScriptRoot 'build\libs\fishtramp-1.21.1-1.2.1.jar'
        if (-not (Test-Path -LiteralPath $jarPath -PathType Leaf)) { throw 'No se genero el JAR esperado.' }
        $distDir = Join-Path $PSScriptRoot 'MOD_LISTO'
        New-Item -ItemType Directory -Force -Path $distDir | Out-Null
        Copy-Item -LiteralPath $jarPath -Destination $distDir -Force
        Write-Host "LISTO: $distDir\fishtramp-1.21.1-1.2.1.jar" -ForegroundColor Green
        Write-Host 'Copia ese JAR a mods del perfil Minecraft 1.21.1 con NeoForge 21.1.172 o superior.'
    }
} catch {
    Write-Host $_.Exception.Message -ForegroundColor Red
    exit 1
}
