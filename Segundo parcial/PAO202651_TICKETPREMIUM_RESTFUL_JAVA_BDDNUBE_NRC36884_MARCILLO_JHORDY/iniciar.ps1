# Levanta el servidor REST y la web. -Escritorio abre ademas el cliente de escritorio.
param([switch]$Escritorio, [switch]$Compilar)
$r = $PSScriptRoot
if ($Compilar -or -not (Test-Path "$r\04. SERVIDOR\servidor\target\servidor-1.0.jar")) { mvn -q -DskipTests -f "$r\pom.xml" package; if (-not $?) { exit 1 } }
Start-Process java -ArgumentList '-jar', "`"$r\04. SERVIDOR\servidor\target\servidor-1.0.jar`"" -WorkingDirectory $r
Start-Process java -ArgumentList '-jar', "`"$r\04. CLIWEB\web\target\web-1.0.jar`"" -WorkingDirectory $r
if ($Escritorio) { Start-Process javaw -ArgumentList '-jar', "`"$r\04. CLIESC\escritorio\target\escritorio-1.0.jar`"" -WorkingDirectory $r }
"Web: http://localhost:5610   REST: http://localhost:5600/ticketpremium/api"
"Consola: java -jar `"$r\04. CLICON\consola\target\consola-1.0.jar`""
