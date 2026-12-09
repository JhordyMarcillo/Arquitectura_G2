# Menu de TG.2.1 (EurekaBank SOAP Java con MySQL en Amazon RDS).
# Uso directo: menu.ps1 -Accion ip|login|servidor|consola|escritorio|web|movil|detener  [-Ip 192.168.1.20]
param([string]$Accion = '', [string]$Ip = 'localhost')
$ErrorActionPreference = 'Continue'
$Raiz = Split-Path $PSScriptRoot -Parent
$Sufijo = 'EurekaBank_JAVA_SOAP_NUBE_GR02'
$Region = 'us-east-1'
$Dominio = 'eurekarest'
$GrupoSeguridad = 'sg-0afa01e19a3b63b69'

$aws = 'C:\Program Files\Amazon\AWSCLIV2\aws.exe'
if (-not (Test-Path $aws)) { $aws = 'aws' }
$jdk = Get-ChildItem 'C:\Program Files\Eclipse Adoptium' -Directory -Filter 'jdk-21*' -ErrorAction SilentlyContinue | Select-Object -First 1
if ($jdk) { $env:JAVA_HOME = $jdk.FullName; $env:Path = "$($jdk.FullName)\bin;$env:Path" }
$mvn = (Get-Command mvn.cmd -ErrorAction SilentlyContinue).Source
if (-not $mvn) { $mvn = 'C:\Program Files\Apache NetBeans\java\maven\bin\mvn.cmd' }
$asadmin = @($env:PAYARA_HOME, "$env:USERPROFILE\Payara_Server", "$env:USERPROFILE\Documents\payara7", 'C:\payara7') |
    Where-Object { $_ -and (Test-Path "$_\bin\asadmin.bat") } | Select-Object -First 1 | ForEach-Object { "$_\bin\asadmin.bat" }
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"

function Url { "http://${Ip}:9180/WS_$Sufijo/WSEurekaBank" }
function Carpeta($tipo, $prefijo) { Join-Path $Raiz "$tipo\${prefijo}_$Sufijo" }

function Compilar($carpeta) {
    Write-Host "Compilando $(Split-Path $carpeta -Leaf) ..."
    Push-Location -LiteralPath $carpeta
    & $mvn -q -DskipTests package | Out-Host
    $ok = $LASTEXITCODE -eq 0
    Pop-Location
    if (-not $ok) { Write-Host 'No se pudo compilar.' -ForegroundColor Red }
    return $ok
}

function Jar($carpeta) {
    Get-ChildItem -LiteralPath "$carpeta\target" -Filter *.jar -ErrorAction SilentlyContinue |
        Where-Object { $_.Name -notmatch '^original-' } | Sort-Object Length -Descending | Select-Object -First 1
}

function Actualizar-Ip {
    & $aws sts get-caller-identity --output text 2>$null | Out-Null
    if ($LASTEXITCODE -ne 0) { Write-Host 'La sesion de AWS vencio. Use la opcion 2 (Login AWS).' -ForegroundColor Yellow; return }
    $miIp = (Invoke-RestMethod 'https://checkip.amazonaws.com').Trim()
    $sg = $GrupoSeguridad
    $r = & $aws ec2 authorize-security-group-ingress --region $Region --group-id $sg --protocol tcp --port 3306 --cidr "$miIp/32" 2>&1
    if ($LASTEXITCODE -eq 0) { Write-Host "Acceso agregado para $miIp" }
    elseif ("$r" -match 'Duplicate') { Write-Host "La IP $miIp ya tenia acceso" }
    else { Write-Host "$r" -ForegroundColor Red }
}

function Encender-Payara {
    if (-not $asadmin) { Write-Host 'No se encontro Payara (defina PAYARA_HOME).' -ForegroundColor Red; return $false }
    $archivo = @((Join-Path $Raiz '03. BDD\.env'), "$env:USERPROFILE\.aws\rds-arqg2-eurekabank-rest.txt") |
        Where-Object { Test-Path -LiteralPath $_ } | Select-Object -First 1
    if (-not $archivo) { Write-Host 'Falta el archivo de la clave: pida rds-arqg2-eurekabank-rest.txt y copielo en %USERPROFILE%\.aws' -ForegroundColor Red; return $false }
    $datos = @{}
    Get-Content -LiteralPath $archivo | Where-Object { $_ -match '^(\w+)=(.*)$' } | ForEach-Object { $datos[$matches[1]] = $matches[2] }
    $env:DB_USER = if ($datos.DB_USER) { $datos.DB_USER } else { $datos.USUARIO }
    $env:DB_PASSWORD = if ($datos.DB_PASSWORD) { $datos.DB_PASSWORD } else { $datos.PASSWORD }
    $env:DB_URL = "jdbc:mysql://arqg2-mysql.c03ae0mmmpir.$Region.rds.amazonaws.com:3306/eurekabank?sslMode=REQUIRED&fallbackToSystemKeyStore=false&serverTimezone=America/Guayaquil"
    # dominio propio (HTTP 9180): no toca domain1 ni el puerto 8080
    & $asadmin --interactive=false stop-domain $Dominio 2>&1 | Out-Null
    & $asadmin --interactive=false delete-domain $Dominio 2>&1 | Out-Null
    & $asadmin --interactive=false create-domain --user admin --nopassword=true --portbase 9100 $Dominio 2>&1 | Out-Null
    Write-Host 'Encendiendo Payara ...'
    Start-Process $asadmin -ArgumentList '--interactive=false', 'start-domain', $Dominio -WindowStyle Hidden -Wait
    for ($i = 0; $i -lt 40; $i++) {
        if (Get-NetTCPConnection -LocalPort 9148 -State Listen -ErrorAction SilentlyContinue) { Start-Sleep -Seconds 5; return $true }
        Start-Sleep -Seconds 3
    }
    Write-Host 'Payara no termino de encender.' -ForegroundColor Red
    return $false
}

function Desplegar($carpeta, $nombre) {
    $war = Get-ChildItem -LiteralPath "$carpeta\target" -Filter *.war | Select-Object -First 1
    & $asadmin --interactive=false --port 9148 deploy --force=true --name $nombre --contextroot $nombre $war.FullName 2>&1 | Select-Object -Last 1 | Out-Host
}

function Servidor {
    $c = Carpeta '04. SERVIDOR' 'WS'
    if (-not (Compilar $c)) { return }
    if (-not (Encender-Payara)) { return }
    Desplegar $c "WS_$Sufijo"
    try { $r = Invoke-WebRequest -UseBasicParsing "http://localhost:9180/WS_$Sufijo/WSEurekaBank?wsdl" -TimeoutSec 40; Write-Host "Servidor listo (WSDL HTTP $($r.StatusCode))" -ForegroundColor Green }
    catch { Write-Host "El servidor no respondio: $($_.Exception.Message)" -ForegroundColor Red }
    $mia = (Get-NetIPConfiguration | Where-Object { $_.IPv4DefaultGateway } | Select-Object -First 1).IPv4Address.IPAddress
    Write-Host "IP de este equipo para los clientes: $mia"
}

function Consola {
    $c = Carpeta '04. CLICON' 'CLICON'
    if (Compilar $c) { Start-Process cmd -ArgumentList '/k', "chcp 65001 >nul & java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -jar `"$((Jar $c).FullName)`" $(Url)" }
}

function Escritorio {
    $c = Carpeta '04. CLIESC' 'CLIESC'
    if (Compilar $c) { Start-Process javaw -ArgumentList '-jar', "`"$((Jar $c).FullName)`"", (Url) }
}

function Web {
    $c = Carpeta '04. CLIWEB' 'CLIWEB'
    if (Compilar $c) { Desplegar $c "CLIWEB_$Sufijo"; Start-Process "http://localhost:9180/CLIWEB_$Sufijo" }
}

function Movil {
    $cel = & $adb devices 2>$null | Select-Object -Skip 1 | Where-Object { $_ -match '\sdevice$' } | ForEach-Object { ($_ -split '\s')[0] } | Select-Object -First 1
    if (-not $cel) { Write-Host 'No hay celular ni emulador conectado.' -ForegroundColor Yellow; return }
    $destino = $Ip
    if ($destino -eq 'localhost') {
        $destino = if ($cel -like 'emulator-*') { '10.0.2.2' } else { (Get-NetIPConfiguration | Where-Object { $_.IPv4DefaultGateway } | Select-Object -First 1).IPv4Address.IPAddress }
    }
    Remove-Item Env:ANDROID_SDK_ROOT -ErrorAction SilentlyContinue
    $env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
    Push-Location -LiteralPath (Carpeta '04. CLIMOV' 'CLIMOV')
    & .\gradlew.bat installDebug --console=plain | Select-Object -Last 3 | Out-Host
    Pop-Location
    & $adb -s $cel shell am start -S -n ec.edu.monster.eurekabank.soapjavanube/ec.edu.monster.vistas.ActividadLogin --es urlServidor "http://${destino}:9180/WS_$Sufijo/WSEurekaBank" | Out-Null
    Write-Host "Aplicacion abierta en $cel (servidor $destino)"
}

function Detener {
    foreach ($n in "CLIWEB_$Sufijo", "WS_$Sufijo") { & $asadmin --interactive=false --port 9148 undeploy $n 2>&1 | Select-Object -Last 1 | Out-Host }
}

function Ejecutar($a) {
    switch ($a) {
        { $_ -in '1', 'ip' } { Actualizar-Ip }
        { $_ -in '2', 'login' } { & $aws login --region $Region }
        { $_ -in '3', 'servidor' } { Servidor }
        { $_ -in '4', 'consola' } { Consola }
        { $_ -in '5', 'escritorio' } { Escritorio }
        { $_ -in '6', 'web' } { Web }
        { $_ -in '7', 'movil' } { Movil }
        { $_ -in '8', 'detener' } { Detener }
    }
}

if ($Accion) { Ejecutar $Accion; exit }
while ($true) {
    Clear-Host
    Write-Host ''
    Write-Host '  =================================================='
    Write-Host '    TG.2.1  EUREKABANK SOAP JAVA - BDD EN LA NUBE'
    Write-Host '    MySQL en Amazon RDS (us-east-1)  |  GR02'
    Write-Host '  =================================================='
    Write-Host '    1. Actualizar IP en AWS'
    Write-Host '    2. Login AWS'
    Write-Host '    3. Levantar servidor'
    Write-Host '    4. Cliente consola'
    Write-Host '    5. Cliente escritorio'
    Write-Host '    6. Cliente web'
    Write-Host '    7. Cliente movil'
    Write-Host '    8. Detener servidor y web'
    Write-Host '    9. Salir'
    $o = (Read-Host '  Elige una opcion (1-9)').Trim()
    if ($o -eq '9') { exit }
    if ($o -in '4', '5', '7') { $x = (Read-Host "  IP del servidor (Enter = $Ip)").Trim(); if ($x) { $Ip = $x } }
    Ejecutar $o
    Read-Host '  Enter para volver al menu' | Out-Null
}
