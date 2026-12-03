# Crea la base eurekabank_db en Amazon RDS for MySQL, carga los datos de prueba,
# crea el usuario de la aplicacion (solo SELECT/INSERT/UPDATE/DELETE y con SSL obligatorio)
# y guarda la conexion en %USERPROFILE%\.eurekabank\mashup.properties (fuera del repositorio).
#
# Uso:
#   powershell -ExecutionPolicy Bypass -File .\crear_bdd_nube.ps1 [-Recrear]
#              [-Servidor host-de-rds] [-Admin usuario] [-ArchivoCredenciales ruta]
param(
    [string]$Servidor = 'gpcaceres-mysql.clkk8o82un0n.us-east-2.rds.amazonaws.com',
    [string]$Admin = 'admin',
    [string]$ArchivoCredenciales = "$env:USERPROFILE\.aws\rds-gpcaceres-credenciales.txt",
    [switch]$Recrear
)
$ErrorActionPreference = 'Stop'
# PowerShell 5.1 envia por defecto el texto a los programas en ASCII: sin esto las tildes llegan como '?'
$OutputEncoding = New-Object System.Text.UTF8Encoding $false
$carpeta = $PSScriptRoot
$baseDatos = 'eurekabank_db'
$usuarioApp = 'eurekabank_app'

# Cliente de MySQL (el que trae MySQL Workbench o uno en el PATH)
$mysql = @("$env:ProgramFiles\MySQL\MySQL Workbench 8.0 CE\mysql.exe",
           "$env:ProgramFiles\MySQL\MySQL Server 8.4\bin\mysql.exe") | Where-Object { Test-Path $_ } | Select-Object -First 1
if (-not $mysql) { $mysql = (Get-Command mysql.exe -ErrorAction SilentlyContinue).Source }
if (-not $mysql) { throw 'No se encontro mysql.exe (instale MySQL Workbench o MySQL Shell).' }

# Clave del administrador de RDS: del archivo local o se pide por teclado
$claveAdmin = $null
if (Test-Path $ArchivoCredenciales) {
    $linea = Get-Content $ArchivoCredenciales | Where-Object { $_ -match '^\s*PASSWORD\s*=' } | Select-Object -First 1
    if ($linea) { $claveAdmin = ($linea -split '=', 2)[1].Trim() }
}
if (-not $claveAdmin) {
    $segura = Read-Host "Clave del usuario $Admin de RDS" -AsSecureString
    $claveAdmin = [Runtime.InteropServices.Marshal]::PtrToStringAuto([Runtime.InteropServices.Marshal]::SecureStringToBSTR($segura))
}

function Invoke-Sql([string]$sql, [string]$archivo) {
    $env:MYSQL_PWD = $claveAdmin
    try {
        $argumentos = @('-h', $Servidor, '-u', $Admin, '--ssl-mode=REQUIRED', '--default-character-set=utf8mb4', '-N', '-B')
        if ($archivo) {
            Get-Content -Raw -Encoding UTF8 $archivo | & $mysql @argumentos
        } else {
            & $mysql @argumentos -e $sql
        }
        if ($LASTEXITCODE -ne 0) { throw "mysql termino con codigo $LASTEXITCODE" }
    } finally {
        Remove-Item Env:\MYSQL_PWD -ErrorAction SilentlyContinue
    }
}

$existe = Invoke-Sql "SELECT COUNT(*) FROM information_schema.schemata WHERE schema_name='$baseDatos';"
if ([int]$existe -gt 0) {
    if (-not $Recrear) { throw "La base $baseDatos ya existe. Use -Recrear para borrarla y volver a cargarla." }
    Write-Host "Borrando la base $baseDatos ..."
    Invoke-Sql "DROP DATABASE $baseDatos;"
}

Write-Host 'Creando tablas ...'
Invoke-Sql $null (Join-Path $carpeta '01_esquema.sql')
Write-Host 'Cargando datos de prueba ...'
Invoke-Sql $null (Join-Path $carpeta '02_datos.sql')

# Usuario de la aplicacion con una clave aleatoria nueva
$bytes = New-Object byte[] 24
[Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($bytes)
$claveApp = ([Convert]::ToBase64String($bytes) -replace '[+/=]', 'x')
Write-Host "Creando el usuario $usuarioApp (solo DML y SSL obligatorio) ..."
Invoke-Sql ("CREATE USER IF NOT EXISTS '$usuarioApp'@'%' IDENTIFIED BY '$claveApp' REQUIRE SSL; " +
            "ALTER USER '$usuarioApp'@'%' IDENTIFIED BY '$claveApp' REQUIRE SSL; " +
            "GRANT SELECT, INSERT, UPDATE, DELETE ON $baseDatos.* TO '$usuarioApp'@'%';")

# Configuracion para la aplicacion (fuera del repositorio)
$destino = Join-Path $env:USERPROFILE '.eurekabank'
New-Item -ItemType Directory -Force $destino | Out-Null
$url = "jdbc:mysql://${Servidor}:3306/${baseDatos}?sslMode=REQUIRED&fallbackToSystemKeyStore=false" +
       "&connectionTimeZone=LOCAL&forceConnectionTimeZoneToSession=true&characterEncoding=UTF-8"
@(
    '# Conexion de EurekaBankMashup (generado por crear_bdd_nube.ps1). No subir a Git.',
    "db.url=$($url -replace ':', '\:')",
    "db.user=$usuarioApp",
    "db.password=$claveApp"
) | Set-Content -Encoding ASCII (Join-Path $destino 'mashup.properties')
Write-Host "Listo. Conexion guardada en $destino\mashup.properties"
