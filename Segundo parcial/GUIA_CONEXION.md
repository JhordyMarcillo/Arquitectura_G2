# Cómo conectarse (Unidad 2, GR02)

Usuario de prueba de los TG: `MONSTER` / `Monster9`.

## Opción A (recomendada): todos usan el servidor de una sola PC

**En la PC que hace de servidor**

1. Encender las bases y levantar los servidores con `ARRANCADOR\PANEL_UNIDAD2.bat`.
2. Permitir los puertos en el firewall (una sola vez, PowerShell **como administrador**):

```powershell
New-NetFirewallRule -DisplayName "EurekaBank GR02" -Direction Inbound -Protocol TCP -LocalPort 9180,5190,5290,5080,5090 -Action Allow -RemoteAddress LocalSubnet
```

3. Ver la IP actual (cambia en cada red; el panel también la muestra):

```powershell
(Get-NetIPConfiguration | Where-Object IPv4DefaultGateway).IPv4Address.IPAddress
```

**En los demás equipos y celulares** (misma red):

| Trabajo | Web (navegador) | Consola, escritorio y móvil |
|---|---|---|
| TG.2.1 SOAP Java | `http://IP:9180/CLIWEB_EurekaBank_JAVA_SOAP_NUBE_GR02/` | escribir solo la IP |
| TG.2.2 SOAP .NET | `http://IP:5290/` | escribir solo la IP |
| TG.2.3 REST Java | `http://IP:9180/CLIWEB_EurekaBank_JAVA_RESTFUL_GR02/` | escribir solo la IP |
| TG.2.4 REST .NET | `http://IP:5090/` | escribir solo la IP |

Estos equipos no necesitan claves ni acceso a AWS.

> La red de la ESPE puede impedir que los equipos se vean entre sí. Si la web no abre desde otro equipo
> aunque el firewall esté permitido, conecten todos a la zona Wi-Fi de un celular.
> La cámara y la ubicación del navegador solo funcionan por `http` en `localhost`.

## Opción B: cada compañero levanta su propio servidor

Las claves **no están en el repositorio**. Quien administra la base entrega por un canal privado:

| Para | Archivo | Dónde copiarlo |
|---|---|---|
| TG.2.1 y 2.3 | `rds-arqg2-eurekabank-rest.txt` | `%USERPROFILE%\.aws\` |
| TG.2.2 y 2.4 | `.env` | carpeta `03. BDD` de cada trabajo |
| Mashup C# | `bdd.env` | `mashup c# & sqlserver\04. SERVIDOR\EurekaBankMashup\` |

Además, el administrador debe autorizar su IP **pública** desde el panel (sección de acceso de compañeros).
La IP pública cambia al cambiar de red.

Se necesita: JDK y Maven, Payara 7 (variable `PAYARA_HOME` si no está en `Documents\payara7`), .NET 10 y Python 3 para el panel.
