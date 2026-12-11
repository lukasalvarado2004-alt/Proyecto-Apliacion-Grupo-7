param([Parameter(Mandatory=$true)][string]$Informe)
$ErrorActionPreference = "Stop"
$xml = New-Object System.Xml.XmlDocument
$xml.XmlResolver = $null
$xml.Load((Resolve-Path -LiteralPath $Informe).Path)
$archivos = $xml.SelectNodes('//package/sourcefile') | Where-Object {
    $_.name -match '(ViewModel|Repository)\.kt$' -or $_.name -in @('ValidacionRegistro.kt','ValidacionProducto.kt','OperadorInventarioLocal.kt')
}
$lineasCubiertas = 0
$lineasOmitidas = 0
foreach ($archivo in $archivos) {
    $contador = $archivo.SelectSingleNode("counter[@type='LINE']")
    if ($null -eq $contador) { continue }
    $lineasCubiertas += [int]$contador.covered
    $lineasOmitidas += [int]$contador.missed
}
$total = $lineasCubiertas + $lineasOmitidas
if ($total -eq 0) { throw "El informe no contiene líneas de lógica medibles." }
$porcentaje = 100 * $lineasCubiertas / $total
Write-Output ("Lógica cubierta: {0} / {1} líneas ({2:N2} %)" -f $lineasCubiertas,$total,$porcentaje)
if ($porcentaje -lt 80) { exit 1 }

