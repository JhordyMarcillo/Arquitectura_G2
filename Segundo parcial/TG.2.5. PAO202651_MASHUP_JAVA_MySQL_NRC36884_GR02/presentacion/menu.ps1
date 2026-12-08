# Menu del Taller Mashup EurekaBank (Java + MySQL en Amazon RDS) - GR02
# Uso directo sin menu: menu.ps1 -Accion ip|login|base|levantar|detener
param([string]$Accion = '')
$ErrorActionPreference = 'Continue'
$Raiz = Split-Path $PSScriptRoot -Parent
$Proyecto = Join-Path $Raiz '04. SERVIDOR\EurekaBankMashup'
$Url = 'http://localhost:8080/EurekaBankMashup/'
$Region = 'us-east-2'
$GrupoSeguridad = 'gpcaceres-rds-sg'

$aws = 'C:\Program Files\Amazon\AWSCLIV2\aws.exe'
if (-not (Test-Path $aws)) { $aws = 'aws' }
$jdk = Get-ChildItem 'C:\Program Files\Eclipse Adoptium' -Directory -Filter 'jdk-21*' -ErrorAction SilentlyContinue | Select-Object -First 1
if ($jdk) { $env:JAVA_HOME = $jdk.FullName; $env:Path = "$($jdk.FullName)\bin;$env:Path" }
$mvn = (Get-Command mvn.cmd -ErrorAction SilentlyContinue).Source
if (-not $mvn) { $mvn = 'C:\Program Files\Apache NetBeans\java\maven\bin\mvn.cmd' }
$asadmin = @($env:PAYARA_HOME, "$env:USERPROFILE\Payara_Server", "$env:USERPROFILE\Documents\payara7", 'C:\payara7') |
    Where-Object { $_ -and (Test-Path "$_\bin\asadmin.bat") } | Select-Object -First 1 | ForEach-Object { "$_\bin\asadmin.bat" }

function Actualizar-Ip {
    & $aws sts get-caller-identity --output text 2>$null | Out-Null
    if ($LASTEXITCODE -ne 0) { Write-Host 'La sesion de AWS vencio. Use la opcion 2 (Login AWS).' -ForegroundColor Yellow; return }
    $miIp = (Invoke-RestMethod 'https://checkip.amazonaws.com').Trim()
    $sg = & $aws ec2 describe-security-groups --region $Region --filters "Name=group-name,Values=$GrupoSeguridad" --query 'SecurityGroups[0].GroupId' --output text
    # Se agrega la IP actual sin borrar las anteriores (otros trabajos usan la misma base)
    $r = & $aws ec2 authorize-security-group-ingress --region $Region --group-id $sg --protocol tcp --port 3306 --cidr "$miIp/32" 2>&1
    if ($LASTEXITCODE -eq 0) { Write-Host "Acceso a MySQL agregado para $miIp" -ForegroundColor Green }
    elseif ("$r" -match 'Duplicate') { Write-Host "La IP $miIp ya tenia acceso" }
    else { Write-Host "$r" -ForegroundColor Red }
}

function Base-De-Datos {
    Write-Host 'Se borrara y volvera a cargar eurekabank_db con los datos de prueba.' -ForegroundColor Yellow
    if ((Read-Host '  Escriba SI para continuar').Trim() -ne 'SI') { return }
    & (Join-Path $Raiz '03. BDD\crear_bdd_nube.ps1') -Recrear
    # La clave del usuario de la aplicacion cambia: si la app ya estaba desplegada se vuelve a desplegar
    if ($asadmin -and (& $asadmin list-applications 2>$null | Select-String 'EurekaBankMashup')) { Levantar }
}

function Payara-Encendido {
    try { Invoke-WebRequest 'http://localhost:8080/' -UseBasicParsing -TimeoutSec 5 | Out-Null; return $true } catch { return $false }
}

function Encender-Payara {
    if (Payara-Encendido) { return $true }
    if (-not $asadmin) { Write-Host 'No se encontro Payara (defina PAYARA_HOME).' -ForegroundColor Red; return $false }
    $ocupado = Get-NetTCPConnection -LocalPort 8080 -State Listen -ErrorAction SilentlyContinue | Select-Object -First 1
    if ($ocupado) {
        $prog = (Get-Process -Id $ocupado.OwningProcess -ErrorAction SilentlyContinue).Name
        Write-Host "El puerto 8080 esta ocupado por '$prog'. Cierrelo y vuelva a intentar." -ForegroundColor Red
        return $false
    }
    Write-Host 'Encendiendo Payara ...'
    # Payara responde antes de cargar sus aplicaciones; el mensaje NCLS-JMX-00005 indica que ya termino
    $registro = Join-Path (Split-Path (Split-Path $asadmin)) 'glassfish\domains\domain1\logs\server.log'
    $desde = Get-Date
    Start-Process $asadmin -ArgumentList '--interactive=false', 'start-domain', 'domain1' -WindowStyle Hidden
    for ($i = 0; $i -lt 60; $i++) {
        Start-Sleep -Seconds 3
        $ultima = Select-String -LiteralPath $registro -Pattern '^\[([\dT:.-]{23}).*NCLS-JMX-00005' -ErrorAction SilentlyContinue | Select-Object -Last 1
        if ($ultima -and [datetime]$ultima.Matches[0].Groups[1].Value -gt $desde) { Start-Sleep -Seconds 3; return $true }
    }
    Write-Host 'Payara no termino de encender.' -ForegroundColor Red
    return $false
}

function Levantar {
    $config = Join-Path $env:USERPROFILE '.eurekabank\mashup.properties'
    if (-not (Test-Path $config) -and -not $env:MASHUP_DB_URL) {
        Write-Host "Falta $config. Use primero la opcion 3 (crear la base)." -ForegroundColor Red
        return
    }
    Write-Host 'Compilando y ejecutando las pruebas unitarias ...'
    Push-Location -LiteralPath $Proyecto
    & $mvn -q -B clean package | Out-Host
    $ok = $LASTEXITCODE -eq 0
    Pop-Location
    if (-not $ok) { Write-Host 'No se pudo compilar.' -ForegroundColor Red; return }
    if (-not (Encender-Payara)) { return }
    & $asadmin --interactive=false deploy --force=true --name EurekaBankMashup --contextroot EurekaBankMashup `
        "$Proyecto\target\EurekaBankMashup.war" 2>&1 | Select-Object -Last 1 | Out-Host
    try {
        $r = Invoke-WebRequest "${Url}api/agencias" -UseBasicParsing -TimeoutSec 90
        Write-Host "Aplicacion lista (MySQL en RDS respondio, HTTP $($r.StatusCode))" -ForegroundColor Green
        Start-Process $Url
    } catch {
        Write-Host "La aplicacion no respondio: $($_.Exception.Message). Puede ser la IP: use la opcion 1." -ForegroundColor Red
    }
}

function Detener {
    if ($asadmin) { & $asadmin --interactive=false undeploy EurekaBankMashup 2>&1 | Select-Object -Last 1 | Out-Host }
}

function Ejecutar($a) {
    switch ($a) {
        { $_ -in '1', 'ip' } { Actualizar-Ip }
        { $_ -in '2', 'login' } { & $aws login --region $Region }
        { $_ -in '3', 'base' } { Base-De-Datos }
        { $_ -in '4', 'levantar' } { Levantar }
        { $_ -in '5', 'detener' } { Detener }
    }
}

if ($Accion) { Ejecutar $Accion; exit }
while ($true) {
    Clear-Host
    Write-Host ''
    Write-Host '  =================================================='
    Write-Host '    TALLER MASHUP EUREKABANK - JAVA + MySQL'
    Write-Host '    MySQL en Amazon RDS (us-east-2)  |  GR02'
    Write-Host '  =================================================='
    Write-Host ''
    Write-Host '    1. Actualizar IP en AWS (acceso a MySQL)'
    Write-Host '    2. Login AWS'
    Write-Host '    3. Crear / recargar la base eurekabank_db'
    Write-Host '    4. Levantar el proyecto (compilar, desplegar y abrir)'
    Write-Host '    5. Detener el proyecto'
    Write-Host '    6. Salir'
    Write-Host ''
    Write-Host "    Usuarios de prueba: gcaceres / Eureka2026!   admin / Admin2026!"
    Write-Host ''
    $o = (Read-Host '  Elige una opcion (1-6)').Trim()
    if ($o -eq '6') { exit }
    Ejecutar $o
    Read-Host '  Enter para volver al menu' | Out-Null
}
