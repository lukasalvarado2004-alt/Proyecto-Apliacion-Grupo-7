param([switch]$Firmar)
$ErrorActionPreference = "Stop"
Push-Location (Join-Path $PSScriptRoot "..")
try {
    & .\gradlew.bat "-PKAIJU_COBERTURA=true" :app:createDebugUnitTestCoverageReport
    if ($LASTEXITCODE -ne 0) { throw "Gradle no completó las pruebas con cobertura." }
    $informe = Get-ChildItem app/build/reports -Filter *.xml -Recurse | Where-Object {
        (Select-String -LiteralPath $_.FullName -Pattern '<report[ >]' -Quiet)
    } | Sort-Object LastWriteTime -Descending | Select-Object -First 1
    if (!$informe) { throw "No se encontró el XML de JaCoCo en app/build/reports." }
    Write-Output $informe.FullName
    & "$PSScriptRoot/medir-cobertura.ps1" -Informe $informe.FullName
    if ($LASTEXITCODE -ne 0) { throw "Aún falta cobertura en la lógica." }
    if ($Firmar) {
        foreach ($nombre in @("KAIJU_KEYSTORE","KAIJU_STORE_PASSWORD","KAIJU_KEY_ALIAS","KAIJU_KEY_PASSWORD")) {
            if (![Environment]::GetEnvironmentVariable($nombre)) { throw "Falta $nombre para firmar el APK." }
        }
        & .\gradlew.bat :app:assembleRelease
        if ($LASTEXITCODE -ne 0) { throw "Falló la generación del APK." }
        $apk = Get-Item app/build/outputs/apk/release/app-release.apk
        $sdk = $env:ANDROID_HOME
        if (!$sdk) { $sdk = Join-Path $env:LOCALAPPDATA 'Android/Sdk' }
        $firmador = Get-ChildItem "$sdk/build-tools" -Filter apksigner.bat -Recurse |
            Sort-Object LastWriteTime -Descending | Select-Object -First 1
        if (!$firmador) { throw "Instala Android SDK Build Tools para verificar la firma." }
        & $firmador.FullName verify --verbose --print-certs $apk.FullName
        if ($LASTEXITCODE -ne 0) { throw "La verificación de firma falló." }
        Write-Output $apk.FullName
    }
} finally { Pop-Location }
