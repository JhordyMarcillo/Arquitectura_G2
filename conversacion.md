# Conversación

> Contraseñas, tokens, claves de API y códigos de acceso aparecen como `[REDACTADO]`. Las imágenes que adjuntó el usuario se indican como *[Imagen adjunta]*.

---

## Usuario

revisa lo que tiene la carpeta segundo parcial/trabajo grupal cisco

## Asistente

La carpeta `Segundo parcial/Trabajo Grupal Cisco` tiene tres laboratorios de Cisco DevNet, cada uno en una subcarpeta con sufijo `_MONSTER`. Son carpetas de Drive descomprimidas (`...-20261123T...-1-001`).

## Laboratorio 8.6.7: Webex API y RESTCONF
- **Documentación:** `API_DEVNET_LABORATORIO8.6.7_MONSTER.docx` (11 MB).
- **PDF de la guía:** `8.3.7-lab---use-restconf-to-access-an-ios-xe-device_es-XL.pdf`.
- **Scripts Python** en `02. SCRIPTS PYTHON/`, que usan la API de Webex:
  - `authentication.py`
  - `list-people.py`
  - `list-rooms.py`
  - `create-rooms.py`
  - `list-memberships.py`
  - `create-membership.py`
  - `creat-markdown-message.py`

## Laboratorio 8.8.2: Packet Tracer
- **Documentación:** `API_DEVNET_LABORATORIO8.8.2_MONSTER.docx` (2.4 MB).
- **Packet Tracer:** `API_DEVNET_LABORATORIO8.8.2_MONSTER_RESUELTO.pka`.

## Laboratorio 8.8.3: Cisco DNA Center / APIC-EM
- **Documentación:** `API_DEVNET_LABORATORIO8.8.3_MONSTER.docx` (3.2 MB).
- **Packet Tracer:** `API_DEVNET_LABORATORIO8.8.3_MONSTER_RESUELTO.pka`.
- **Scripts Python** (contra `http://localhost:58000/api/v1`):
  - `01_get-ticket.py` pide el ticket con POST a `/ticket`.
  - `02_get-network-device.py` lista los dispositivos de red.
  - `03_get-host.py` lista los hosts.
- **Postman:** `API_DEVNET_LABORATORIO8.8.3_EduardoCampaña.json`.

## Observaciones
- **Credenciales expuestas:** `authentication.py` del 8.6.7 trae un `access_token` de Webex en texto plano. Los scripts del 8.8.3 traen usuario y clave de laboratorio y un `X-Auth-Token`. Los de 8.8.3 son credenciales de laboratorio, pero el token de Webex sí es de una cuenta real. Si el repo se sube a GitHub, conviene revocarlo o quitarlo antes.
- **Git:** la carpeta aparece como no rastreada (`??`) y los `.docx`, `.pka` y el PDF pesan unos 20 MB en total.
- **Contenido sin abrir:** no abrí los `.docx`, los `.pka`, el PDF ni el JSON de Postman. Solo revisé la estructura y el código de los scripts.

¿Quieres que lea alguno de los `.docx` o el JSON de Postman?

---

## Usuario

sí, lee los docx y dime qué piden

## Asistente

Los tres `.docx` no son enunciados. Son informes de laboratorio ya resueltos y entregados, con portada, índice, marco teórico, desarrollo con capturas, conclusiones y bibliografía. Lo que "piden" es lo que se ve en sus objetivos. Tutor: Ing. Eduardo Mauricio Campaña Ortega, materia Arquitectura de Software.

## Lab 8.6.7: Script de Python para administrar equipos de Webex
Usa las API REST de Webex para autenticar, administrar personas, salas y membresías, y enviar un mensaje. Necesita VirtualBox o VMware, la VM DEVASC y la app de Webex con al menos un contacto agregado. Se hace en 7 partes:
1. Ejecutar la VM DEVASC.
2. Obtener el token de acceso de Webex en developer.webex.com.
3. Probar el token, en el sitio y con un script.
4. Listar personas con `list-people.py`.
5. Listar y crear salas con `list-rooms.py` y `create-rooms.py`.
6. Gestionar membresías, es decir, agregar a alguien a la sala (`list-memberships.py`, `create-membership.py`).
7. Enviar un mensaje en Markdown a la sala creada (`creat-markdown-message.py`).

El token caduca a las 12 horas, así que el `authentication.py` que revisé antes ya no sirve.

## Lab 8.8.2: Administrar una red desde CLI y con un controlador SDN
Se hace en Packet Tracer en 6 partes:
1. Explorar la topología de red.
2. Usar la CLI para recopilar información (por ejemplo `show version | include RELEASE`, y CDP para descubrir vecinos).
3. Configurar un controlador SDN.
4. Usar el controlador para descubrir la topología.
5. Usar el controlador para recopilar información.
6. Usar el controlador para configurar ajustes de red.

El informe tiene un apartado de recomendaciones y lista a los autores, con Carlos Martínez entre ellos.

## Lab 8.8.3: Consumir la API REST del controlador
Se hace con Packet Tracer, Postman, VS Code y la VM DEVASC, en 6 partes:
1. Iniciar la VM DEVASC.
2. Verificar la conectividad externa a Packet Tracer.
3. Pedir un token de autenticación con Postman (el `serviceTicket`, que funciona como API key).
4. Enviar solicitudes REST con Postman.
5. Enviar solicitudes REST con VS Code, que corresponde a los 3 scripts `01`, `02` y `03`.
6. Enviar solicitudes REST dentro de Packet Tracer.

## Lo que falta
- **Vigencia de los tokens:** el de Webex y el `X-Auth-Token` del 8.8.3 ya están vencidos.
- **Tema del curso:** los tres laboratorios hablan de REST y APIs, igual que el trabajo de países del segundo parcial.
- **Autoría:** solo el 8.8.2 lista autores, y el 8.8.3 y el 8.6.7 no los muestran en el texto. Los archivos `_MONSTER` sugieren que son del grupo.
- **Sin revisar:** no abrí los `.pka` ni el JSON de Postman.

¿Quieres que revise el JSON de Postman y los `.pka`, o que prepare algo con esto, como un resumen o un chequeo de qué falta entregar?

---

*(Notificación automática: terminó un comando en segundo plano.)*

## Asistente

Esa notificación es de la primera lectura de los `.docx` con `unzip`, que se colgó. Ya hice esa lectura con PowerShell, así que no cambia nada de lo que te conté ni hace falta revisar su salida.

Sigo esperando tu respuesta sobre lo siguiente: ¿reviso el JSON de Postman y los `.pka`, o preparo un resumen o un chequeo de qué falta entregar?

---

## Usuario

ya quiro que repliques cambies todos los nombres por los siguientes German Caceres, David Cepeda, Jhordy Marcillo; el grupo ponle 02, ademas primero haz que funcione cmabiando todo eso; para posteriormente modificar en cada uno de los documentos con las nuevas capturas y los nuevos nombres; entendido?

## Asistente

Entendido. Primero dejo todo funcionando con tus nombres y el grupo 02, y después actualizo cada documento con las capturas nuevas. Empiezo buscando dónde aparecen los nombres actuales.

Entendido. Dejé la primera fase lista, pero solo compilé los scripts y no los he probado contra Webex ni contra Packet Tracer. Los originales de "Trabajo Grupal Cisco" no se tocaron. La copia está en `Segundo parcial/Trabajo Grupal Cisco G02/`.

**Qué cambié**
- **Nombres de archivos y carpetas:** `MONSTER` pasó a `G02`, y el JSON de Postman ya no lleva "EduardoCampaña".
- **Postman:** la colección se llama ahora "Grupo 02".
- **Scripts de Webex (8.6.7):**
  - Quité el token y el correo de Anthony que estaban escritos en el código. Ahora todo sale de un `config.py` común, que lee las variables de entorno `WEBEX_TOKEN`, `WEBEX_ROOM_ID` y `WEBEX_PERSON_EMAIL`.
  - Corregí un error en `list-memberships.py`, que enviaba `RoomId` en vez de `roomId`.
  - La sala se llama "DevNet Associate Training - Grupo 02" y el mensaje de prueba lleva sus tres nombres.
- **Scripts del controlador (8.8.3):** `02` y `03` ya no usan un token fijo, que estaba vencido. Piden un ticket nuevo solos con un módulo `ticket.py`.

**Lo que no pude probar**
- **8.8.3:** Packet Tracer no está abierto. El puerto 58000 rechaza la conexión, así que `01_get-ticket.py` falla por eso. Hay que abrir el `.pka` de 8.8.3 con el acceso externo a la API activado.
- **8.6.7:** sin `WEBEX_TOKEN`, el script sale con un mensaje claro que explica cómo definirlo. Necesito tu token de https://developer.webex.com y el correo de un compañero.
- **8.8.2:** es solo Packet Tracer, sin scripts. Su fase de funcionamiento es abrir el `.pka` y repetir los pasos en la CLI.

**Siguiente fase**
- **Documentos:** sigo sin tocar los `.docx`. Cuando tengas las capturas nuevas, cambio los nombres y las fechas, y reemplazo las imágenes.
- **Autores:** el 8.8.2 lista a otros autores (Martínez, Monteros y Torres). Los otros dos informes no traen autores, así que habrá que agregar la línea "Autores".

---

## Usuario

Aún no

## Asistente

Está bien. Lo dejo así por ahora. La copia en `Segundo parcial/Trabajo Grupal Cisco G02/` ya tiene los nombres nuevos y los scripts listos, y los `.docx` y `.pka` siguen sin tocar.

Cuando tengas Packet Tracer abierto y tu token de Webex, avísame y pruebo los scripts. Después cambio los nombres en los documentos y pongo las capturas nuevas.

---

## Usuario

*[Imagen adjunta: formulario "New Integration" de developer.webex.com]*

cuales permisos necesitas de webex?

## Asistente

Para este laboratorio no necesitas crear una integración. Los scripts usan el token personal de la página **Getting Started** de developer.webex.com (Documentation → Getting Started → "Your Personal Access Token"). Ese token ya trae permisos y dura 12 horas.

Si prefieres seguir con la integración, estos son los scopes que usan los scripts:

| Script | Scope |
|---|---|
| `authentication.py` y `list-people.py` | `spark:people_read` |
| `list-rooms.py` | `spark:rooms_read` |
| `create-rooms.py` | `spark:rooms_write` |
| `list-memberships.py` | `spark:memberships_read` |
| `create-membership.py` | `spark:memberships_write` |
| `creat-markdown-message.py` | `spark:messages_write` |

Marca también `spark:messages_read` por si después quieres listar mensajes.

Con una integración, el formulario te exige un **Redirect URI** (puedes poner `http://localhost`). Además tendrías que hacer el flujo OAuth para obtener el token, que no es lo que pide el laboratorio. Por eso te recomiendo el token personal.

Cuando lo tengas, defínelo en PowerShell antes de correr los scripts:

```powershell
$env:WEBEX_TOKEN = 'tu_token_aqui'
```

---

## Usuario

el uri?

## Asistente

Pon `http://localhost` en el campo **Redirect URI(s)**. Webex solo exige que sea una URL válida, y este laboratorio no usa la redirección. También sirve `http://localhost:8080/callback` o `https://localhost`.

Esa pantalla además tiene un campo obligatorio de **App Hub Description** (una descripción de 1 línea basta) y un nombre, por ejemplo "Grupo 02 DevNet". Marca "No" en lo del SDK móvil.

Después de crear la integración tendrías que hacer el flujo OAuth con ese URI para sacar el token. Si no quieres hacerlo, el token personal de Getting Started evita todo este paso.

---

## Usuario

*[Imagen adjunta: página "Webex Monster" con OAuth settings; Client ID, Client Secret, Authorization URL e Integration ID tapados]*

cual de estos es?

## Asistente

Ninguno de esos valores es el token que necesitan los scripts. Son las credenciales de la integración: Client ID, Client Secret, el OAuth Authorization URL e Integration ID.

Con una integración, el token sale de un flujo en 3 pasos:
1. Abres el **OAuth Authorization URL** en el navegador e inicias sesión en Webex.
2. Aceptas los permisos. Webex redirige a `http://localhost/?code=XXXX&state=...` (la página no carga, es normal). Copias el valor de `code` de la barra de direcciones.
3. Cambias ese `code` por el token con un POST a `https://webexapis.com/v1/access_token`, enviando `grant_type=authorization_code`, el Client ID, el Client Secret, el `code` y el mismo `redirect_uri`. La respuesta trae `access_token`, que es el valor para `WEBEX_TOKEN`.

El `code` dura poco, así que haz el paso 3 enseguida.

**Cuidado:** tu captura muestra parte del Client ID y del Client Secret. Los tapaste con verde, pero no la compartas más, y regenera el secret si la subes a algún lado. Tampoco me pegues el secret en el chat.

Para este laboratorio es más rápido el token personal de developer.webex.com → Documentation → Getting Started, que no necesita nada de esto. Si prefieres seguir con la integración, haz los pasos 1 y 2, y el paso 3 lo corro yo con un script que lee el secret de una variable de entorno. Solo pásame el `code` cuando lo tengas.

---

## Usuario

ya no entendí xd ya tengo hasta aquí http://localhost/?code=[REDACTADO]

## Asistente

Vas bien: ese `code` es el paso 2. Falta cambiarlo por el token. Para eso creé un script que lo hace y yo no necesito ver tu Client Secret.

Creé `get-token.py` en `02. SCRIPTS PYTHON` del 8.6.7. Hazlo así, todo en la misma ventana de PowerShell:

1. Abre PowerShell en la carpeta de los scripts.

```powershell
cd "C:\Users\Acer\Documents\ESPE\9no\Arquitectura G2\Segundo parcial\Trabajo Grupal Cisco G02\API_DEVNET_LABORATORIO8.6.7_G02\02. SCRIPTS PYTHON"
```

2. Pega tus datos de la integración, uno por uno. El Client ID y el Secret los copias con el botón **Copy** de la página de Webex.

```powershell
$env:WEBEX_CLIENT_ID = 'pega_aqui_el_client_id'
```

```powershell
$env:WEBEX_CLIENT_SECRET = 'pega_aqui_el_client_secret'
```

```powershell
$env:WEBEX_CODE = 'pega_aqui_el_code_de_la_url'
```

3. Ejecuta el script. El `code` dura pocos minutos, así que hazlo rápido.

```powershell
python get-token.py
```

4. Copia el `access_token` que imprime y guárdalo como tu token:

```powershell
$env:WEBEX_TOKEN = 'pega_aqui_el_access_token'
```

Después prueba con `python authentication.py`. Si todo salió bien, te muestra tus datos de Webex.

- **Error de `code`:** si dice que el `code` es inválido o expiró, repite el paso 1 de antes (abrir la URL de autorización) para sacar uno nuevo.
- **Pegado completo:** el `code` va completo, solo lo que sigue a `code=` y antes de `&state`.
- **Redirect URI:** debe coincidir exactamente con el de la integración (`http://localhost`).

---

## Usuario

```
2b&state'
PS C:\Users\Acer\Documents\ESPE\9no\Arquitectura G2\Segundo parcial\Trabajo Grupal Cisco G02\API_DEVNET_LABORATORIO8.6.7_G02\02. SCRIPTS PYTHON> python get-token.py
Error 400: {
  "message": "POST failed: HTTP/1.1 400 Bad Request (url = https://idbroker-b-us.webex.com/idb/oauth2/v1/access_token, request/response TrackingId = ROUTERGW_836cf130-0cc1-4a95-96f4-44b73bb5ae49, error = '(invalid_grant) The provided access grant is invalid, expired, or revoked.')",
  "errors": [
    {
      "description": "(invalid_grant) The provided access grant is invalid, expired, or revoked."
    }
  ],
  "error": "invalid_grant",
  "error_description": "The provided access grant is invalid, expired, or revoked.",
  "trackingId": "ROUTERGW_836cf130-0cc1-4a95-96f4-44b73bb5ae49"
}
PS C:\Users\Acer\Documents\ESPE\9no\Arquitectura G2\Segundo parcial\Trabajo Grupal Cisco G02\API_DEVNET_LABORATORIO8.6.7_G02\02. SCRIPTS PYTHON>
```

## Asistente

Ese error casi seguro viene de cómo pegaste el `code`. En lo que se ve arriba del error termina en `2b&state'`, o sea que metiste en `WEBEX_CODE` también el `&state=...`. Webex recibe un código que no existe y responde `invalid_grant`.

Además, cada `code` sirve **una sola vez** y dura pocos minutos. Si ya lo intentaste una vez, está gastado aunque lo pegues bien. Saca uno nuevo:

1. Abre otra vez el **OAuth Authorization URL** en el navegador y acepta los permisos. La página redirige a algo como `http://localhost/?code=ABC123xyz&state=set_state_here`.
2. Copia **solo** lo que está entre `code=` y `&state`, que en el ejemplo es `ABC123xyz`.
3. Pégalo y ejecuta el script enseguida:

```powershell
$env:WEBEX_CODE = 'ABC123xyz'
```

```powershell
python get-token.py
```

Si vuelve a fallar con un `code` recién sacado y bien cortado, revisa que el Client ID y el Secret sean de la misma integración y que el Redirect URI sea exactamente `http://localhost`. También puede ser que el secret se haya pegado con un espacio al final.

---

## Usuario

ya tengo el token

## Asistente

Perfecto. Guárdalo en la variable y prueba:

```powershell
$env:WEBEX_TOKEN = 'pega_aqui_el_access_token'
```

```powershell
python authentication.py
```

Si imprime tus datos de Webex (nombre, correo), el token funciona. Pásame la salida, o dime que salió bien, y seguimos con el resto. Falta definir dos variables más:

- `WEBEX_PERSON_EMAIL`: el correo de un compañero del grupo con cuenta en Webex.
- `WEBEX_ROOM_ID`: sale de `create-rooms.py`, así que se define después de crear la sala.

El orden de los scripts es:
1. `authentication.py`
2. `list-people.py`
3. `create-rooms.py`
4. `list-rooms.py`
5. `create-membership.py`
6. `list-memberships.py`
7. `creat-markdown-message.py`

Si quieres, los corro yo en tu lugar. Tendrías que decirme el correo, y el token lo tomo de tu sesión de PowerShell solo si lo defines en una variable de entorno de usuario. Si no, corre tú los comandos y me pegas la salida.

---

## Usuario

sí ya sale

## Asistente

Bien, el token funciona. Ahora necesito el correo de un compañero con cuenta en Webex para `list-people.py` y `create-membership.py`. Puede ser el de German o David, o el tuyo si no tienen cuenta todavía.

Mientras tanto, crea la sala. Corre esto en la misma ventana de PowerShell:

```powershell
python create-rooms.py
```

De la respuesta copia el valor de `"id"`, que es el id de la sala, y guárdalo así:

```powershell
$env:WEBEX_ROOM_ID = 'pega_aqui_el_id_de_la_sala'
```

Después pásame el correo y sigo con los demás scripts. Para las capturas del informe, conviene que cada paso se vea con la salida visible en la terminal. Cuando llegues a ese punto lo preparamos.

---

## Usuario

```
python create-rooms.py
{
    "message": "The server understood the request, but refused to fulfill it because the access token is missing required scopes or the user is missing required roles or licenses.",
    "errors": [
        {
            "description": "The server understood the request, but refused to fulfill it because the access token is missing required scopes or the user is missing required roles or licenses."
        }
    ],
    "trackingId": "ROUTERGW_f9b0ca0b-b0ef-4d48-8c0a-3edb61830201"
}
PS C:\Users\Acer\Documents\ESPE\9no\Arquitectura G2\Segundo parcial\Trabajo Grupal Cisco G02\API_DEVNET_LABORATORIO8.6.7
```

## Asistente

Ese error significa que el token no tiene el scope `spark:rooms_write`. El token solo trae los scopes que marcaste al crear la integración. `authentication.py` funcionó porque usa `spark:people_read`, pero crear salas necesita otro.

Tienes dos salidas:

**Opción A: token personal (más rápida, recomendada).**
1. Entra a https://developer.webex.com, ve a Documentation → Getting Started y copia "Your Personal Access Token".
2. Ese token ya trae todos los permisos de tu cuenta y dura 12 horas.

```powershell
$env:WEBEX_TOKEN = 'pega_aqui_el_token_personal'
```

3. Corre `python create-rooms.py` otra vez.

**Opción B: arreglar la integración.**
1. En My Webex Apps, abre "Webex Monster" y edita los scopes. Deben estar marcados `spark:people_read`, `spark:rooms_read`, `spark:rooms_write`, `spark:memberships_read`, `spark:memberships_write`, `spark:messages_write` y `spark:messages_read`.
2. Guarda y copia el **nuevo** OAuth Authorization URL, porque el anterior sigue pidiendo los scopes viejos.
3. Repite el flujo: abre la URL, acepta, copia el `code` limpio y corre `python get-token.py`.
4. Define de nuevo `WEBEX_TOKEN` con el token nuevo.

Si no necesitas la integración para otra cosa, usa la opción A. Es lo que pide el laboratorio y te ahorra repetir todo el flujo OAuth.

---

## Usuario

```
Traceback (most recent call last):
  File "C:\Users\Acer\AppData\Local\Programs\Python\Python310\lib\site-packages\urllib3\connection.py", line 239, in _new_conn
    sock = connection.create_connection(
  File "C:\Users\Acer\AppData\Local\Programs\Python\Python310\lib\site-packages\urllib3\util\connection.py", line 60, in create_connection
    for res in socket.getaddrinfo(host, port, family, socket.SOCK_STREAM):
  File "C:\Users\Acer\AppData\Local\Programs\Python\Python310\lib\socket.py", line 955, in getaddrinfo
    for res in _socket.getaddrinfo(host, port, family, type, proto, flags):
socket.gaierror: [Errno 11001] getaddrinfo failed

The above exception was the direct cause of the following exception:

Traceback (most recent call last):
  File "C:\Users\Acer\AppData\Local\Programs\Python\Python310\lib\site-packages\urllib3\connectionpool.py", line 793, in urlopen
    response = self._make_request(
  File "C:\Users\Acer\AppData\Local\Programs\Python\Python310\lib\site-packages\urllib3\connectionpool.py", line 494, in _make_request
    raise new_e
  File "C:\Users\Acer\AppData\Local\Programs\Python\Python310\lib\site-packages\urllib3\connectionpool.py", line 470, in _make_request
    self._validate_conn(conn)
  File "C:\Users\Acer\AppData\Local\Programs\Python\Python310\lib\site-packages\urllib3\connectionpool.py", line 1125, in _validate_conn
    conn.connect()
  File "C:\Users\Acer\AppData\Local\Programs\Python\Python310\lib\site-packages\urllib3\connection.py", line 827, in connect
    self.sock = sock = self._new_conn()
  File "C:\Users\Acer\AppData\Local\Programs\Python\Python310\lib\site-packages\urllib3\connection.py", line 246, in _new_conn
    raise NameResolutionError(self.host, self, e) from e
urllib3.exceptions.NameResolutionError: HTTPSConnection(host='webexapis.com', port=443): Failed to resolve 'webexapis.com' ([Errno 11001] getaddrinfo failed)

The above exception was the direct cause of the following exception:

Traceback (most recent call last):
  File "C:\Users\Acer\AppData\Local\Programs\Python\Python310\lib\site-packages\requests\adapters.py", line 644, in send
    resp = conn.urlopen(
  File "C:\Users\Acer\AppData\Local\Programs\Python\Python310\lib\site-packages\urllib3\connectionpool.py", line 847, in urlopen
    retries = retries.increment(
  File "C:\Users\Acer\AppData\Local\Programs\Python\Python310\lib\site-packages\urllib3\util\retry.py", line 555, in increment
    raise MaxRetryError(_pool, url, reason) from reason  # type: ignore[arg-type]
urllib3.exceptions.MaxRetryError: HTTPSConnectionPool(host='webexapis.com', port=443): Max retries exceeded with url: /v1/rooms (Caused by NameResolutionError("HTTPSConnection(host='webexapis.com', port=443): Failed to resolve 'webexapis.com' ([Errno 11001] getaddrinfo failed)"))

During handling of the above exception, another exception occurred:

Traceback (most recent call last):
  File "C:\Users\Acer\Documents\ESPE\9no\Arquitectura G2\Segundo parcial\Trabajo Grupal Cisco G02\API_DEVNET_LABORATORIO8.6.7_G02\02. SCRIPTS PYTHON\create-rooms.py", line 6, in <module>
    res = requests.post('https://webexapis.com/v1/rooms', headers=config.headers(), json=params)
  File "C:\Users\Acer\AppData\Local\Programs\Python\Python310\lib\site-packages\requests\api.py", line 115, in post
    return request("post", url, data=data, json=json, **kwargs)
  File "C:\Users\Acer\AppData\Local\Programs\Python\Python310\lib\site-packages\requests\api.py", line 59, in request
    return session.request(method=method, url=url, **kwargs)
  File "C:\Users\Acer\AppData\Local\Programs\Python\Python310\lib\site-packages\requests\sessions.py", line 589, in request
    resp = self.send(prep, **send_kwargs)
  File "C:\Users\Acer\AppData\Local\Programs\Python\Python310\lib\site-packages\requests\sessions.py", line 703, in send
    r = adapter.send(request, **kwargs)
  File "C:\Users\Acer\AppData\Local\Programs\Python\Python310\lib\site-packages\requests\adapters.py", line 677, in send
    raise ConnectionError(e, request=request)
requests.exceptions.ConnectionError: HTTPSConnectionPool(host='webexapis.com', port=443): Max retries exceeded with url: /v1/rooms (Caused by NameResolutionError("HTTPSConnection(host='webexapis.com', port=443): Failed to resolve 'webexapis.com' ([Errno 11001] getaddrinfo failed)"))
```

## Asistente

Este error no es de Webex ni de tu token. Tu PC no pudo resolver `webexapis.com` (`getaddrinfo failed`), o sea que en ese momento no hubo internet o falló el DNS. Antes funcionaba, así que probablemente fue un corte momentáneo o cambiaste de red.

Comprueba la conexión:

```powershell
Test-NetConnection webexapis.com -Port 443
```

Si dice `TcpTestSucceeded : True`, vuelve a correr `python create-rooms.py`. Si falla:
- Revisa que tengas internet (abre cualquier página en el navegador).
- Si usas una VPN o la red de la universidad, prueba desactivarla o cambiar a otra red, porque a veces bloquean o fallan con ese dominio.
- Si sigue fallando, limpia el caché de DNS con `ipconfig /flushdns` y reintenta.

Cuando conecte, si ahora usas el token personal y `create-rooms.py` responde sin error de scopes, copia el `"id"` de la sala para `WEBEX_ROOM_ID`.

---

## Usuario

ya se creo, este es el id "Y2lzY29zcGFyazovL3VybjpURUFNOnVzLXdlc3QtMl9yL1JPT00vOGNkZjg3NzAtZTc1Mi0xMWYxLWJlM2UtODdiMWZiM2U2YTY0"

## Asistente

Perfecto. Guarda el id de la sala en la variable:

```powershell
$env:WEBEX_ROOM_ID = 'Y2lzY29zcGFyazovL3VybjpURUFNOnVzLXdlc3QtMl9yL1JPT00vOGNkZjg3NzAtZTc1Mi0xMWYxLWJlM2UtODdiMWZiM2U2YTY0'
```

Para correr los scripts que faltan necesito el correo de un compañero con cuenta en Webex (German, David o el tuyo). Defínelo así:

```powershell
$env:WEBEX_PERSON_EMAIL = 'correo_del_companero@ejemplo.com'
```

Con eso, corre en este orden. Para las capturas del informe, deja visible cada comando junto con su salida:

```powershell
python list-rooms.py
```

```powershell
python list-people.py
```

```powershell
python create-membership.py
```

```powershell
python list-memberships.py
```

```powershell
python creat-markdown-message.py
```

Si algún paso da error, pégamelo. Un caso común: `create-membership.py` falla si esa persona no tiene cuenta de Webex con ese correo.

---

## Usuario

no se puede sin que mis compañeros no creen correo?

## Asistente

Sí se puede, y no necesitan crear nada para el laboratorio.

**Para la persona del correo:**
- **Tu propio correo en `list-people.py`:** funciona sin problema. Muestra tus datos como persona registrada en Webex.
- **Correo de un compañero en `create-membership.py`:** para agregarlo a la sala basta con su correo. Si no tiene cuenta de Webex, Webex normalmente le manda una invitación por correo. No lo verifiqué, así que si da error, pégamelo.
- **Tu mismo correo en `create-membership.py`:** no sirve para agregar a alguien nuevo, porque ya estás en la sala como creador. Devuelve un error de que ya eres miembro, o no cambia nada.

**Sin correo de compañero:**
- Define `WEBEX_PERSON_EMAIL` con el tuyo y corre los 5 scripts.
- `list-memberships.py` te muestra a ti como único miembro de la sala. El mensaje de `creat-markdown-message.py` se envía igual.

Si te sirve para el informe, usa tu correo en `list-people.py` y el de un compañero en `create-membership.py`.

¿Quieres usar el tuyo para todo, o tienes el correo de uno de ellos?

---

## Usuario

usa el mío para todo y el correo de mi compañero puede ser gpcaceres@espe.edu.ec de ahí también el packet tracer ya esta corriendo

## Asistente

Packet Tracer está corriendo, pero el puerto 58000 rechaza la conexión, así que los scripts del 8.8.3 no pueden conectarse todavía. En Packet Tracer el servidor REST solo responde si se cumplen dos cosas:

1. **Abrir el `.pka` del 8.8.3.** Es `API_DEVNET_LABORATORIO8.8.3_G02/02. PACKET TRACER/API_DEVNET_LABORATORIO8.8.3_G02_RESUELTO.pka`. Con otro archivo abierto no hay controlador.
2. **Activar el acceso externo a Packet Tracer.** Ve a Options → Preferences → Miscellaneous → External Network Access, activa **Enable External Network Access** y pon el puerto en **58000**. Debe quedar sin contraseña o con la que uses en el script.

El controlador del `.pka` también debe estar encendido, con el servicio de API habilitado. Cuando termines, avísame y repito la prueba. También puedes verificarlo tú:

```powershell
Test-NetConnection localhost -Port 58000
```

**Webex:** esos scripts no los puedo correr yo, porque tu token está en tu ventana de PowerShell y no en la mía. Córrelos tú así. Para el primer correo, pon el correo con el que iniciaste sesión en Webex, el mismo que salió en `authentication.py`:

```powershell
$env:WEBEX_PERSON_EMAIL = 'tu_correo_de_webex'
```

```powershell
python list-rooms.py
```

```powershell
python list-people.py
```

Después cambia al correo del compañero y agrégalo a la sala:

```powershell
$env:WEBEX_PERSON_EMAIL = 'gpcaceres@espe.edu.ec'
```

```powershell
python create-membership.py
```

```powershell
python list-memberships.py
```

```powershell
python creat-markdown-message.py
```

Si algún comando falla, pégame la salida.

---

## Usuario

python create-membership.py
Falta la variable de entorno WEBEX_ROOM_ID. Ej. PowerShell: $env:WEBEX_ROOM_ID='...'

y el test sale error como lo activo?

## Asistente

Hay dos cosas distintas.

## 1. `WEBEX_ROOM_ID` falta
Las variables solo viven en la ventana de PowerShell donde las definiste. Si abriste otra ventana, o después de un reinicio, se pierden. En la ventana donde vas a correr los scripts, define de nuevo las tres (mismo orden de antes):

```powershell
$env:WEBEX_TOKEN = 'pega_aqui_el_token'
```

```powershell
$env:WEBEX_ROOM_ID = 'Y2lzY29zcGFyazovL3VybjpURUFNOnVzLXdlc3QtMl9yL1JPT00vOGNkZjg3NzAtZTc1Mi0xMWYxLWJlM2UtODdiMWZiM2U2YTY0'
```

```powershell
$env:WEBEX_PERSON_EMAIL = 'gpcaceres@espe.edu.ec'
```

Después corre `python create-membership.py`.

## 2. Activar el API REST en Packet Tracer
Según el propio informe del 8.8.2, son dos pasos. Con el `.pka` del 8.8.3 abierto:

1. En el menú: **Options → Preferences → pestaña Miscellaneous**.
2. En **External Network Access**, activa **Access Enabled** para la API REST del controlador de red. Cierra Preferences.
3. En el escritorio de Packet Tracer, haz clic en el **PT-Controller0**. Si no existe, agrégalo desde Dispositivos finales → Controlador de red.
4. En la pestaña **Config**, abre **Controller** en la columna del mundo real (MUNDO REAL).
5. Si el estado del servidor dice *Stopped*, pulsa **Access Enabled**. Debe cambiar a **Listening** en el puerto **58000**. Si el puerto es otro, cámbialo a 58000.

Cuando diga *Listening*, comprueba:

```powershell
Test-NetConnection localhost -Port 58000
```

Debe dar `TcpTestSucceeded : True`. Avísame y corro yo los 3 scripts del 8.8.3.

---

## Usuario

de donde saco el TOKEN TE REFIERES A este [REDACTADO]

## Asistente

No. Ese valor es un **Access Key ID de AWS**, no un token de Webex. No sirve para estos scripts, y ya lo escribiste en el chat. Esa clave identifica una cuenta de AWS y normalmente va acompañada de un secret. Si es real, desactívala o rota en la consola de AWS (IAM → Security credentials), y no la pegues más en chats ni en código.

El `WEBEX_TOKEN` es el **access token** de Webex. Es una cadena larga, parecida a `ZmIwOWNhMTItYjhj...`, y puede venir de dos lugares:

- **Token de la integración:** es el que salió de `python get-token.py` (el valor de `access_token`).
- **Token personal:** está en https://developer.webex.com → Documentation → Getting Started → "Your Personal Access Token".

Como `create-rooms.py` ya funcionó, ya tienes uno válido. Es el que usaste esa vez, probablemente el personal. Si cerraste esa ventana de PowerShell, cópialo otra vez de la página de Getting Started (dura 12 horas) y define:

```powershell
$env:WEBEX_TOKEN = 'pega_aqui_el_token_de_webex'
```

---

## Usuario

este? [REDACTADO]

## Asistente

Sí, tiene el formato de un token de Webex: una cadena larga que termina en `_P0A1_` seguido de un UUID. Sirve para `WEBEX_TOKEN`.

Úsalo así en tu ventana de PowerShell:

```powershell
$env:WEBEX_TOKEN = '[REDACTADO]'
```

Después corre `python authentication.py` para confirmar que funciona. Dura 12 horas, así que cuando venza hay que sacar otro. Como lo pegaste aquí, no lo reutilices en nada permanente y no lo subas al repo.

Si `create-rooms.py` ya funcionó con otro token, no necesitas cambiar nada. Sigue con `create-membership.py` y los demás.

---

## Usuario

dame los comandos siguientes

## Asistente

Estos son los comandos en orden, todos en la misma ventana de PowerShell. Primero define las variables (ya las tienes de antes, pero repítelas por si la ventana es nueva), y asegúrate de estar en la carpeta de los scripts:

```powershell
cd "C:\Users\Acer\Documents\ESPE\9no\Arquitectura G2\Segundo parcial\Trabajo Grupal Cisco G02\API_DEVNET_LABORATORIO8.6.7_G02\02. SCRIPTS PYTHON"
```

```powershell
$env:WEBEX_TOKEN = '[REDACTADO]'
```

```powershell
$env:WEBEX_ROOM_ID = 'Y2lzY29zcGFyazovL3VybjpURUFNOnVzLXdlc3QtMl9yL1JPT00vOGNkZjg3NzAtZTc1Mi0xMWYxLWJlM2UtODdiMWZiM2U2YTY0'
```

Con tu correo de Webex (el mismo de `authentication.py`):

```powershell
$env:WEBEX_PERSON_EMAIL = 'tu_correo_de_webex'
```

```powershell
python list-rooms.py
```

```powershell
python list-people.py
```

Ahora el correo del compañero:

```powershell
$env:WEBEX_PERSON_EMAIL = 'gpcaceres@espe.edu.ec'
```

```powershell
python create-membership.py
```

```powershell
python list-memberships.py
```

```powershell
python creat-markdown-message.py
```

Cuando termines, pásame la salida de los que fallen. Para las capturas del informe, toma cada comando con su salida visible.

---

## Usuario

*[Imágenes adjuntas: salida de `creat-markdown-message.py`, `list-memberships.py` y `create-membership.py`]*

## Asistente

Los scripts de Webex (8.6.7) funcionan. El mensaje se envió a la sala y `list-memberships.py` muestra a `gpcaceres@espe.edu.ec` y a `jhordy.sb123@gmail.com` como miembros.

**`create-membership.py`:** el error "User is already a participant" no es un fallo. German ya estaba agregado desde una corrida anterior (su membresía se creó el 23/11 a las 15:34), y Webex no permite agregarlo dos veces. Para el informe necesitas la captura donde el comando sí agrega a alguien. Hay dos opciones:
- **Crear una sala nueva:** corre `python create-rooms.py`, actualiza `WEBEX_ROOM_ID` con el nuevo `id` y repite `create-membership.py` y `list-memberships.py`.
- **Usar esta captura:** funciona si la aclaras en el informe, pero queda menos limpia.

Recomiendo la sala nueva. Si la creas, el mensaje de `creat-markdown-message.py` también se vuelve a enviar a la sala nueva.

**Lo que falta:**
- **Webex:** tomar las capturas finales de cada script (`authentication`, `list-people`, `create-rooms`, `list-rooms`, `create-membership`, `list-memberships`, `creat-markdown-message`).
- **Packet Tracer 8.8.3:** que el puerto 58000 diga *Listening*, para probar los 3 scripts del controlador y Postman.
- **Packet Tracer 8.8.2:** repetir los pasos en el `.pka`.
- **Informes:** cambiar nombres, fechas y capturas en los 3 `.docx`.

¿Seguimos con Packet Tracer, o prefieres cerrar primero las capturas de Webex?

---

## Usuario

Sí hazlo

## Asistente

Probé los 3 scripts del 8.8.3 y todavía no conectan. El puerto 58000 sigue rechazando la conexión, así que el controlador de Packet Tracer no está en *Listening*. No es un fallo de los scripts.

Lo que me pediste en "hazlo" tiene una parte que no puedo ejecutar yo. La sala nueva de Webex necesita tu token, que está en tu PowerShell y no en la mía. Esos comandos los corres tú.

**1. Sala nueva de Webex (para la captura limpia de `create-membership`).** En tu ventana de PowerShell, dentro de la carpeta de scripts del 8.6.7:

```powershell
python create-rooms.py
```

Copia el `"id"` nuevo y guárdalo:

```powershell
$env:WEBEX_ROOM_ID = 'pega_aqui_el_id_nuevo'
```

```powershell
$env:WEBEX_PERSON_EMAIL = 'gpcaceres@espe.edu.ec'
```

```powershell
python create-membership.py
```

```powershell
python list-memberships.py
```

```powershell
python creat-markdown-message.py
```

**2. Packet Tracer 8.8.3.** Con el `.pka` del 8.8.3 abierto, revisa que:
- En Options → Preferences → Miscellaneous esté activado **Access Enabled** para la API REST.
- En PT-Controller0 → Config → Controller el estado diga **Listening** en el puerto **58000**.

Cuando lo veas así, avísame y repito la prueba de los scripts. Si el controlador no aparece en la topología, dime qué `.pka` tienes abierto.

---

## Usuario

no o sea vamos con los demás talleres

## Asistente

Los dos laboratorios que quedan (8.8.2 y 8.8.3) se hacen dentro de Packet Tracer, y eso lo tienes que operar tú. Yo no puedo abrir ni manejar su interfaz. Lo que sí hago es darte la lista exacta de pasos y capturas, tomada de los informes.

## Lab 8.8.2: CLI y controlador SDN
Usa `02. PACKET TRACER/API_DEVNET_LABORATORIO8.8.2_G02_RESUELTO.pka`.

| Parte | Qué hacer | Captura |
|---|---|---|
| 1. Topología | Verifica con ping y la herramienta PDU que todos se ven | Topología, pings OK |
| 2. CLI | Desde Admin: `ssh -l cisco 10.0.1.4` (clave `[REDACTADO]`) y `show version \| include RELEASE` en los 9 dispositivos (SWL1, SWL2, SWR1–4, R1–3). Guarda `software-versions.txt` | SSH en SWR3, versiones |
| 3. Controlador | Agrega PT-Controller0 a la izquierda de SWL1. IP `192.168.101.254`, gateway `192.168.101.1`. Pon el acceso REST en *Listening* 58000. Entra por el navegador de Admin a `192.168.101.254` y crea el usuario `cisco / [REDACTADO]` | Controlador, creación de usuario, dashboard |
| 4. Descubrimiento | Provisioning → Credential (`cisco / [REDACTADO]`) → Discovery (nombre SWL1, IP `192.168.101.2`) | Estado completo |
| 5. Información | Network Device (9 equipos), Dashboard 100 %, Hosts, Topology, Trace Path de PC1 a PC4 | Cada pestaña |
| 6. Configuración | Policy → DNS (`example.com` / `192.168.101.100`), NTP y Syslog con esa IP → Push Config. En un router: verifica DNS, NTP y baja y sube `Serial0/1/0`. Mira el Syslog del servidor | Policy, CLI de R1, Syslog |

## Lab 8.8.3: API REST con Postman y scripts
1. Verifica que `http://localhost:58000/api/v1/host` responda desde el navegador.
2. En Postman: `POST /api/v1/ticket` con `{"username":"cisco","password":"[REDACTADO]"}`. Luego `GET /host` y `GET /network-device` con el header `X-Auth-Token`. Importa `API_DEVNET_LABORATORIO8.8.3_G02.json`.
3. En VS Code o PowerShell: corre `01_get-ticket.py`, `02_get-network-device.py` y `03_get-host.py`. Si el puerto está en *Listening*, avísame y los corro yo.
4. Dentro de Packet Tracer (pestaña de programación del controlador): envía las mismas solicitudes.

Los dos 8.8.x comparten el controlador, así que activa el acceso a la API REST una sola vez. Cuando tengas capturas de cada parte, o el puerto 58000 esté escuchando, sigo con los scripts o con los `.docx`.

---

## Usuario

no puedes manejar? :c

## Asistente

Con las herramientas que tengo en esta sesión, no. Packet Tracer es una aplicación de escritorio con interfaz gráfica, y no tengo forma de ver ni controlar su pantalla. Solo puedo usar la terminal, el navegador integrado y los archivos.

Aun así te puedo acelerar de estas formas:
- **Guiarte paso a paso:** me mandas una captura de donde estés y te digo qué clic sigue. Así lo hicimos con Webex.
- **Probar lo que se pueda desde terminal:** en cuanto el puerto 58000 diga *Listening*, yo corro los scripts del 8.8.3 y verifico que respondan.
- **Preparar los `.docx`:** puedo dejar listos los cambios de nombres, grupo y fechas, y marcar dónde va cada captura nueva. Mientras tú haces Packet Tracer, así no esperamos.

¿Empezamos por los documentos, o seguimos con Packet Tracer y me mandas la primera captura?

---

## Usuario

cual abro? cual estaría mas completo?

## Asistente

No puedo abrirlos para ver cuál está más completo. Los dos dicen `RESUELTO` y pesan casi igual (676 KB el 8.8.2 y 684 KB el 8.8.3), pero no sé qué traen configurado por dentro.

**Abre primero el del 8.8.3.** Es el que necesitamos para probar los scripts y Postman, porque ahí el controlador debe quedar escuchando en el puerto 58000. Para saber si está completo, mira estas dos cosas:
- Que en la topología aparezca **PT-Controller0** conectado al switch SWL1.
- Que en PT-Controller0 → Config → Controller el estado diga **Listening** en 58000. Si dice *Stopped*, pulsa Access Enabled.

Si el controlador no aparece, ese archivo no sirve para el 8.8.3. En ese caso abre el del 8.8.2, que sí describe cómo agregarlo (paso 4.3 del informe), y desde ahí armas el controlador.

Con un solo `.pka` abierto a la vez y *Listening* activo, avísame y corro los 3 scripts. Dime también cuál abriste y qué ves en la topología, y te guío con lo que sigue.

---

## Usuario

*[Imágenes adjuntas: topología de Packet Tracer y tabla de direcciones de la actividad "Implementar las API REST con un Controlador SDN"]*

## Asistente

Ese `.pka` sirve: el PT-Controller0 ya está en la topología, conectado a SWL1, con la IP `192.168.101.254`, y las direcciones coinciden con la tabla de la actividad. Es la práctica del 8.8.3 ("Implementar las API REST con un controlador SDN"), que se hace en 6 partes.

**1. Activa el servicio REST del controlador.** Haz clic en PT-Controller0 y ve a **Config**. En el panel izquierdo, bajo **MUNDO REAL**, entra a **Controller**. Si dice *Stopped*, pulsa **Access Enabled**. Debe quedar en **Listening** y puerto **58000**.

Si ahí aparece como deshabilitado, activa primero Options → Preferences → Miscellaneous → External Network Access → Access Enabled.

**2. Verifica la conexión.** Desde PowerShell:

```powershell
Test-NetConnection localhost -Port 58000
```

Debe dar `TcpTestSucceeded : True`. También puedes abrir en el navegador `http://localhost:58000/api/v1/host`. Es la Parte 2 de la actividad, y esa captura va al informe.

**3. Usuario del controlador.** Desde el PC **Administrador** abre Desktop → Web Browser y entra a `192.168.101.254`. Si aún no existe el usuario, créalo como `cisco / [REDACTADO]`. Después inicia sesión.

Cuando el puerto 58000 diga *True*, avísame y yo corro los 3 scripts del 8.8.3. Postman, la Parte 6 dentro de Packet Tracer y las capturas del controlador las haces tú.

---

## Usuario

ya está en Listening, corre los scripts

## Asistente

Los 3 scripts del 8.8.3 funcionan contra tu controlador de Packet Tracer:

- **`01_get-ticket.py`:** devolvió el ticket `NC-90-010805ccb297436b89a7-nbi`.
- **`02_get-network-device.py`:** respondió 200 con 9 dispositivos (SWL1, R1, R3, SWR1–4, R2, SWL2). Coincide con la topología.
- **`03_get-host.py`:** respondió 200 con los hosts y `pingStatus: SUCCESS` en los que vi (PC4, PC3).

El "exit code 255" es solo porque corté la salida de `03` con `Select-Object -First 30`, no es un error.

Para las capturas del informe, corre cada script en tu terminal con el comando y la salida a la vista:

```powershell
cd "C:\Users\Acer\Documents\ESPE\9no\Arquitectura G2\Segundo parcial\Trabajo Grupal Cisco G02\API_DEVNET_LABORATORIO8.8.3_G02\03. SCRPT PYTHON"
```

```powershell
python 01_get-ticket.py
```

```powershell
python 02_get-network-device.py
```

```powershell
python 03_get-host.py
```

Falta que tú hagas Postman con la colección `API_DEVNET_LABORATORIO8.8.3_G02.json` (ticket, `GET /host` y `GET /network-device`) y la Parte 6 dentro de Packet Tracer. Cuando tengas las capturas, o antes si quieres, empiezo con los `.docx`.

---

## Usuario

*[Imágenes adjuntas: salida de `01_get-ticket.py`, `02_get-network-device.py` y `03_get-host.py`]*

## Asistente

Las tres capturas salieron bien. Ya tienes las evidencias de la Parte 5 del 8.8.3:

- **`01_get-ticket.py`:** el ticket nuevo es `NC-93-1d4f7e2109ae47cd91c6-nbi`.
- **`02_get-network-device.py`:** estado 200 y los 9 dispositivos listados.
- **`03_get-host.py`:** estado 200 con los hosts (PC4, PC3, Administrador, ...) y `pingStatus: SUCCESS`.

En `03` se alcanza a ver el primer tramo de la lista. Si quieres que se vean todos los hosts, haz otra captura con la ventana más alta, o dos capturas seguidas.

**Para que el informe quede completo, te faltan:**
- **Parte 2:** una captura de `http://localhost:58000/api/v1/host` en el navegador.
- **Parte 3 y 4 (Postman):** abre la colección `API_DEVNET_LABORATORIO8.8.3_G02.json` y haz `addTicket`, `GestHost` y `GetDeviceNetwork`. El ticket cambia cada vez, así que en las dos últimas pega el ticket nuevo en el header `X-Auth-Token`.
- **Parte 6:** las solicitudes REST dentro de Packet Tracer, en la pestaña de programación del controlador.
- **Lab 8.8.2:** las capturas de CLI y del controlador de la tabla que te pasé.

Cuando tengas esas capturas en una carpeta (por ejemplo, `Trabajo Grupal Cisco G02/capturas/8.6.7`, `8.8.2` y `8.8.3`), las pongo en los `.docx` junto con los nombres nuevos del grupo 02. ¿Quieres que mientras tanto cree esa estructura de carpetas?

---

## Usuario

*[Imagen adjunta: respuesta del navegador "Ticket-based authorization: empty ticket."]*

el 3 y 4 como se hace? en postman verdad?

## Asistente

Esa captura ya es la **Parte 2** y está bien. El navegador llegó al controlador y respondió "empty ticket" porque no mandó el ticket. Eso prueba que la API externa funciona, así que sirve para el informe.

Las Partes 3 y 4 se hacen en **Postman**, sí:

**Parte 3: pedir el ticket**
1. Abre Postman e importa la colección: File → Import → `API_DEVNET_LABORATORIO8.8.3_G02.json` (carpeta `04. POSTMAN`). Aparece como "Grupo 02".
2. Abre la solicitud **addTicket**. Es un `POST` a `http://localhost:58000/api/v1/ticket` con el body JSON `{"username":"cisco","password":"[REDACTADO]"}`.
3. Pulsa **Send**. En la respuesta (200) copia el valor de `serviceTicket`. Esa es la captura de la Parte 3.

**Parte 4: solicitudes con el ticket**
1. Abre **GestHost**, que es un `GET` a `/api/v1/host`. En la pestaña **Headers**, pon `X-Auth-Token` con el ticket que acabas de copiar. Pulsa **Send** y toma la captura.
2. Haz lo mismo en **GetDeviceNetwork** (`GET /api/v1/network-device`), con el mismo header.

El ticket de la colección ya viene vencido, así que hay que reemplazarlo en las dos solicitudes. Si Postman devuelve "empty ticket" o error de autenticación, es que falta ese header o el ticket está viejo. Pide uno nuevo con `addTicket`.

Para cada captura deja visibles el método, la URL, el header y la respuesta con el estado 200.

---

## Usuario

*[Imágenes adjuntas: Postman `addTicket` (201 Created), `GestHost` (200 OK) y `GetDeviceNetwork` (200 OK)]*

## Asistente

Las tres solicitudes de Postman salieron bien, y con eso quedan hechas las Partes 3 y 4 del 8.8.3:

- **`addTicket`:** `POST /api/v1/ticket` devolvió **201 Created** con el ticket `NC-96-4fd973ea2aa44f78baaa-nbi`.
- **`GestHost`:** `GET /api/v1/host` con el header `X-Auth-Token` devolvió **200 OK**, con PC4, PC3 y los demás hosts en `SUCCESS`.
- **`GetDeviceNetwork`:** `GET /api/v1/network-device` devolvió **200 OK** (12.34 KB), con el primer dispositivo SWL1 en estado Managed.

Las capturas se ven bien. Muestran método, URL, header y respuesta.

**Pendiente del 8.8.3:**
- **Parte 6:** las solicitudes REST dentro de Packet Tracer (pestaña de programación del controlador). Es la única parte que falta.
- **Capturas sueltas:** si te interesa, la del navegador en `/api/v1/host` con el ticket, aunque no es obligatoria.

**Pendiente del 8.8.2:** repetir la CLI y el controlador, o decidir si dejamos ese informe para el final.

¿Hacemos la Parte 6, o prefieres que empiece ya con los informes del 8.6.7 y el 8.8.3 con las capturas que tienes?

---

## Usuario

Vamos con la parte 6 paso a paso

## Asistente

Esta es la Parte 6: los mismos scripts, pero ejecutados **dentro** de Packet Tracer, desde el PC Administrador. Vamos de a poco.

## Paso 1: abrir el editor de código
1. Haz clic en el PC **Administrador** → pestaña **Desktop** → **Programming**.
2. Pulsa **New Project** → elige **Python** (nombre sugerido: `01_get-ticket`) → **Create**.
3. Borra el contenido de `main.py` y pega este código:

```python
import json
import requests

api_url = "http://192.168.101.254/api/v1/ticket"
headers = {"content-type": "application/json"}
body_json = {"username": "cisco", "password": "[REDACTADO]"}

resp = requests.post(api_url, json.dumps(body_json), headers=headers, verify=False)
print("Ticket request status: ", resp.status_code)
serviceTicket = resp.json()["response"]["serviceTicket"]
print("The service ticket number is: ", serviceTicket)
```

Dentro de Packet Tracer el controlador no está en `localhost:58000`. Está en su IP de la red simulada, `192.168.101.254`, por el puerto 80. Por eso la URL cambia.

4. Pulsa **Run** (el triángulo verde). La salida aparece abajo en **Output**.

## Qué debe salir
`Ticket request status:  201` y `The service ticket number is: NC-...-nbi`. Copia ese ticket.

## Captura
Toma la pantalla con el código y la salida a la vista. Si sale un error, copia el mensaje y pásamelo.

## Paso 2 (después)
Con el ticket, crearemos `02_get-network-device` y `03_get-host` en proyectos nuevos, pegando el ticket en `X-Auth-Token`.

Dime qué te sale en el Output y seguimos.

---

## Usuario

*[Imagen adjunta: escritorio del PC con los íconos de aplicaciones]*

cual programminf?

## Asistente

En esa pantalla no está. **Programming** no es un ícono del escritorio, es una **pestaña** de la ventana del PC. Ninguno de los íconos de tu captura es el correcto (IoX IDE, IoT IDE y User Apps Manager son otras cosas).

1. Cierra esa vista del escritorio. Es la pestaña **Desktop** del PC Administrador.
2. En la parte de arriba de la misma ventana, junto a **Desktop**, están las pestañas **Physical / Config / Desktop / Programming / Attributes**. Haz clic en **Programming**.
3. Ahí pulsa **New Project**, elige **Python**, ponle un nombre (por ejemplo `01_get-ticket`) y crea el proyecto.

Si no ves la pestaña Programming, estás en una versión de Packet Tracer sin esa función, o el dispositivo que abriste no es un PC. Confirma que abres **Administrador** (el PC de la LAN 1) y no un servidor. Avísame qué pestañas ves arriba.

---

## Usuario

*[Imagen adjunta: topología de Packet Tracer]*

cual pc administrador? esa que esta arriba a la derecha?

## Asistente

Sí, es ese: el **PC-PT "Administrador"** de arriba a la derecha, con la IP `10.0.1.129`, junto a SWR3 en la LAN 1.

1. Haz **un clic** sobre ese PC. Se abre una ventana con las pestañas **Physical / Config / Desktop / Programming / Attributes**.
2. Haz clic en la pestaña **Programming** (no en Desktop).
3. Pulsa **New Project**, elige **Python**, nómbralo `01_get-ticket` y créalo.
4. Borra lo que traiga `main.py` y pega el código que te di antes.

Mira que el controlador (**PT-Controller0**, arriba a la izquierda) siga en *Listening*. En tu captura los enlaces de la red se ven en verde (con triángulos), así que la conexión funciona.

Cuando lo ejecutes con **Run**, dime qué sale en el Output.

---

## Usuario

*[Imagen adjunta: proyecto `01_get-ticket` en Packet Tracer con salida `201` y el ticket]*

## Asistente

Funcionó: `status: 201` y el ticket `NC-90-2695303786864143aca3-nbi`. Esa captura sirve para el informe, con el código y la salida a la vista.

## Paso 2: `02_get-network-device`
Para que no se venza el ticket entre scripts (dura 15 minutos sin uso), cada script lo pide al inicio.

1. En la barra superior, pulsa **New** y crea un proyecto Python llamado `02_get-network-device`.
2. Pega este código:

```python
import json
import requests

base = "http://192.168.101.254/api/v1"
body_json = {"username": "cisco", "password": "[REDACTADO]"}
r = requests.post(base + "/ticket", json.dumps(body_json),
                  headers={"content-type": "application/json"}, verify=False)
serviceTicket = r.json()["response"]["serviceTicket"]

headers = {"X-Auth-Token": serviceTicket}
resp = requests.get(base + "/network-device", headers=headers, verify=False)
print("Request status: ", resp.status_code)
networkDevices = resp.json()["response"]
for networkDevice in networkDevices:
    print(networkDevice["hostname"], "\t", networkDevice["platformId"], "\t", networkDevice["managementIpAddress"])
```

3. Pulsa **Run**. Debe salir `Request status: 200` y los 9 dispositivos (SWL1, R1, R3, SWR1–4, R2, SWL2).

Toma la captura con el código y la salida. Después haremos el paso 3, `03_get-host`.

---

## Usuario

*[Imagen adjunta: salida de `02_get-network-device` dentro de Packet Tracer]*

## Asistente

Funciona: `Request status: 200` y salen los dispositivos (SWL1, R1, R3, SWR1, SWR2, R2, SWL2, SWR4...). El formato con `'\t'` es normal, porque el Python de Packet Tracer imprime tuplas.

**Un detalle para el informe:** el Output dice `Starting 01_get-ticket (Python)`, así que pegaste este código dentro del proyecto del paso 1 en lugar de uno nuevo. Para que las capturas queden bien nombradas, pulsa **New** y crea un proyecto `02_get-network-device`, pega el mismo código y córrelo. Así la captura muestra el nombre correcto.

## Paso 3: `03_get-host`
1. **New** → proyecto Python llamado `03_get-host`.
2. Pega este código:

```python
import json
import requests

base = "http://192.168.101.254/api/v1"
body_json = {"username": "cisco", "password": "[REDACTADO]"}
r = requests.post(base + "/ticket", json.dumps(body_json),
                  headers={"content-type": "application/json"}, verify=False)
serviceTicket = r.json()["response"]["serviceTicket"]

headers = {"X-Auth-Token": serviceTicket}
resp = requests.get(base + "/host", headers=headers, verify=False)
print("Request status: ", resp.status_code)
hosts = resp.json()["response"]
for host in hosts:
    print(host["hostName"], "\t", host["hostIp"], "\t", host["hostMac"], "\t", host["connectedInterfaceName"])
```

3. Pulsa **Run**. Debe salir `Request status: 200` y una línea por host (PC4, PC3, Administrador, PC1, PC2, Ejemplo de Servidor...).

Toma la captura con el código y la salida. Con esto termina la Parte 6 del 8.8.3.

---

## Usuario

*[Imagen adjunta: salida de `03_get-host` dentro de Packet Tracer]*

## Asistente

La Parte 6 funciona: `Request status: 200` y salen los 7 hosts (PC4, PC2, Administrador, PC1, Ejemplo de Servidor, PC3) con IP, MAC e interfaz.

**Dos detalles para el informe:**
- **Nombre del proyecto:** el Output vuelve a decir `Starting 01_get-ticket`, aunque en la lista de la izquierda se ve otro proyecto (`02_get-network-dev...`). Parece que estás pegando el código dentro del proyecto equivocado. Si lo quieres bien nombrado, crea con **New** un proyecto `03_get-host`, pega el código y córrelo.
- **PC2 repetido:** aparece dos veces. Es un detalle de la simulación de Packet Tracer, no de tu script. Para la captura puedes dejarlo así.

## Estado del 8.8.3
- Partes 2 a 5: terminadas (navegador, Postman y scripts de Python).
- Parte 6: terminada, con `01`, `02` y `03` dentro de Packet Tracer.

Con esto, el laboratorio 8.8.3 tiene todas las evidencias. Lo que sigue es el **8.8.2**: abrir su `.pka` y repetir la CLI y el controlador. ¿Seguimos con ese, o prefieres que pase ya a los `.docx` con lo que tienes (8.6.7 y 8.8.3)?

---

## Usuario

ya veras entonces por el momento tenemos dos de los tres talleres?

## Asistente

Sí, tenemos dos de los tres con las evidencias hechas:

| Laboratorio | Estado |
|---|---|
| **8.6.7** (Webex) | Hecho. Scripts corridos y capturas tomadas. Falta, si quieres, repetir `create-membership` con la sala nueva para la captura limpia. |
| **8.8.3** (API REST) | Hecho. Navegador, Postman, scripts de Python y la Parte 6 dentro de Packet Tracer. |
| **8.8.2** (CLI y SDN) | Pendiente. Es el que falta para completar los tres. |

Aunque tengamos dos, los **informes `.docx` no están modificados todavía**. Siguen con el nombre, las fechas y las capturas originales. Eso hay que hacerlo para los tres.

Lo más práctico sería avanzar así: tú sigues con el 8.8.2 en Packet Tracer mientras yo preparo los `.docx` del 8.6.7 y el 8.8.3. Para eso necesito las capturas guardadas en una carpeta. Por ejemplo, `Trabajo Grupal Cisco G02/capturas/8.6.7/` y `capturas/8.8.3/`, con nombres como `01.png`, `02.png` en el orden del informe.

¿Quieres que cree las carpetas de capturas y te explique cómo nombrarlas?

---

## Usuario

no las capturas que te voy pasando ya son para los informes, ahora si dame el paso a paso para el 8.2

## Asistente

Perfecto, entonces las capturas que me pasas aquí son las que uso para los informes. Yo las guardo y las acomodo después.

Vamos con el **8.8.2**, de a partes. Abre `API_DEVNET_LABORATORIO8.8.2_G02_RESUELTO.pka`.

## Parte 1: explorar la topología (4.1)
1. Con el `.pka` abierto, revisa la topología. Debe verse como la del 8.8.3: SWL1, SWL2, SWR1 a SWR4, R1, R2, R3, los PC, el servidor y el controlador.
2. Comprueba que todos se pueden hacer ping. Usa **Add Simple PDU** (el sobre cerrado de la barra derecha, tecla `P`), haz clic en un PC y luego en otro. En la lista de eventos (abajo a la derecha) debe decir **Successful**.
3. Prueba dos o tres pares, por ejemplo Administrador a PC4, PC1 a PC3, y Servidor a Administrador.

**Capturas:** la topología completa y la lista de PDUs con *Successful*.

## Parte 2: recopilar información por CLI (4.2)
1. Haz clic en el PC **Administrador** → **Desktop** → **Command Prompt**.
2. Escribe:

```
ssh -l cisco 10.0.1.4
```

La opción es la letra L minúscula, no el número 1. Cuando pida contraseña, escribe la clave del laboratorio (`[REDACTADO]`). Entras a SWR3.

3. Escribe el comando para ver solo la versión del software:

```
show version | include RELEASE
```

Debe salir IOS 16.3.2 y Boot Loader 4.2.6.

4. Sal con `exit` y repite desde el **Administrador** para los otros 8 equipos. Cambia solo la IP: SWL1 `192.168.101.2`, SWL2 `192.168.102.2`, SWR1 `10.0.1.2`, SWR2 `10.0.1.3`, SWR4 `10.0.1.5`. Para R1, R2 y R3 usa las IPs de sus interfaces, por ejemplo R1 `192.168.101.1`, R2 `192.168.102.1` y R3 `10.0.1.1`.
5. Guarda las 9 salidas en un archivo con el editor de texto: Desktop → **Text Editor**, pega y guarda como `software-versions.txt`.

**Capturas:** el SSH a SWR3 con su `show version`, y el archivo `software-versions.txt` con las 9 versiones.

Cuando termines estas dos partes, pásame las capturas y seguimos con el controlador (Parte 3 en adelante). Si algún `ssh` no conecta, dime cuál y el mensaje.

---

## Usuario

*[Imágenes adjuntas: 9 capturas de SSH con `show version | include RELEASE` en SWR3, SWL1, SWL2, SWR1, SWR2, SWR4, R1, R2 y R3]*

no guarde el archivo, puedes guardarlo?

```
isco Packet Tracer PC Command Line 1.0
C:\>ssh -l cisco 10.0.1.4

Password: 
% Login invalid


Password: 



SWR3#show version | include RELEASE
Cisco IOS Software [Denali], Catalyst L3 Switch Software (CAT3K_CAA-UNIVERSALK9-M), Version 16.3.2, RELEASE SOFTWARE (fc4)
BOOTLDR: CAT3K_CAA Boot Loader (CAT3K_CAA-HBOOT-M) Version 4.26, RELEASE SOFTWARE (P)
SWR3#
SWR3#
SWR3#exit

[Connection to 10.0.1.4 closed by foreign host]
C:\>ssh -l cisco 192.168.101.2

Password: 



SWL1#show version | include RELEASE
Cisco IOS Software [Denali], Catalyst L3 Switch Software (CAT3K_CAA-UNIVERSALK9-M), Version 16.3.2, RELEASE SOFTWARE (fc4)
BOOTLDR: CAT3K_CAA Boot Loader (CAT3K_CAA-HBOOT-M) Version 4.26, RELEASE SOFTWARE (P)
SWL1#exit

[Connection to 192.168.101.2 closed by foreign host]
C:\>ssh -l cisco 192.168.102.2

Password: 



SWL2#show version | include RELEASE
Cisco IOS Software [Denali], Catalyst L3 Switch Software (CAT3K_CAA-UNIVERSALK9-M), Version 16.3.2, RELEASE SOFTWARE (fc4)
BOOTLDR: CAT3K_CAA Boot Loader (CAT3K_CAA-HBOOT-M) Version 4.26, RELEASE SOFTWARE (P)
SWL2#EXIT

[Connection to 192.168.102.2 closed by foreign host]
C:\>ssh -l cisco 10.0.1.2

Password: 



SWR1#show version | include RELEASE
Cisco IOS Software [Denali], Catalyst L3 Switch Software (CAT3K_CAA-UNIVERSALK9-M), Version 16.3.2, RELEASE SOFTWARE (fc4)
BOOTLDR: CAT3K_CAA Boot Loader (CAT3K_CAA-HBOOT-M) Version 4.26, RELEASE SOFTWARE (P)
SWR1#exit

[Connection to 10.0.1.2 closed by foreign host]
C:\>ssh -l cisco 10.0.1.3

Password: 
% Login invalid


Password: 



SWR2#show version | include RELEASE
Cisco IOS Software [Denali], Catalyst L3 Switch Software (CAT3K_CAA-UNIVERSALK9-M), Version 16.3.2, RELEASE SOFTWARE (fc4)
BOOTLDR: CAT3K_CAA Boot Loader (CAT3K_CAA-HBOOT-M) Version 4.26, RELEASE SOFTWARE (P)
SWR2#ECIT
Translating "ECIT"...domain server (192.168.101.100)
% Unknown command or computer name, or unable to find computer address

SWR2#EXIT

[Connection to 10.0.1.3 closed by foreign host]
C:\>ssh -l cisco 10.0.1.5

Password: 



SWR4#show version | included RELEASE
                           ^
% Invalid input detected at '^' marker.
	
SWR4#show version | include RELEASE
Cisco IOS Software [Denali], Catalyst L3 Switch Software (CAT3K_CAA-UNIVERSALK9-M), Version 16.3.2, RELEASE SOFTWARE (fc4)
BOOTLDR: CAT3K_CAA Boot Loader (CAT3K_CAA-HBOOT-M) Version 4.26, RELEASE SOFTWARE (P)
SWR4#exit

[Connection to 10.0.1.5 closed by foreign host]
C:\>ssh -l cisco 192.168.101.1

Password: 



R1#show version | include RELEASE
Cisco IOS Software, ISR Software (X86_64_LINUX_IOSD-UNIVERSALK9-M), Version Version 15.5 (3)S5, RELEASE SOFTWARE (fc2)
R1#exit

[Connection to 192.168.101.1 closed by foreign host]
C:\>ssh -l cisco 192.168.102.1

Password: 



R2#show version | include RELEASE
Cisco IOS Software, ISR Software (X86_64_LINUX_IOSD-UNIVERSALK9-M), Version Version 15.5 (3)S5, RELEASE SOFTWARE (fc2)
R2#exit

[Connection to 192.168.102.1 closed by foreign host]
C:\>ssh -l cisco 10.0.1.1

Password: 



R3#show version | include RELEASE
Cisco IOS Software, ISR Software (X86_64_LINUX_IOSD-UNIVERSALK9-M), Version Version 15.5 (3)S5, RELEASE SOFTWARE (fc2
```

## Asistente

Sí, lo guardé en `API_DEVNET_LABORATORIO8.8.2_G02/software-versions.txt`, con los 9 equipos y sus versiones, tomados de la salida que pegaste:

- **Switches (SWL1, SWL2, SWR1–4):** IOS 16.3.2, Boot Loader 4.26.
- **Routers (R1, R2, R3):** IOS 15.5(3)S5.

El archivo es el que pide el informe (`software-versions.txt`). En la captura del Text Editor de Packet Tracer lo puedes mostrar abierto si quieres esa evidencia, aunque el archivo de tu PC ya existe.

Las 9 capturas de SSH están bien. Dos cosas que se ven en ellas: SWR2 y SWR3 piden la contraseña dos veces (`% Login invalid` la primera vez), y en SWR4 escribiste `included` por error y luego lo corregiste. No afecta el resultado, pero si quieres capturas más limpias, repite esos tres.

Falta el resto del **8.8.2**, que ya es la parte del controlador (Partes 3 a 6):
1. Revisar que PT-Controller0 esté conectado a SWL1 con IP `192.168.101.254` y gateway `192.168.101.1`.
2. Activar el servicio REST (*Listening*).
3. Crear el usuario del controlador desde el navegador del Administrador.
4. Credenciales y Discovery de SWL1.

Como el controlador ya estaba en el `.pka` del 8.8.3, probablemente este también lo trae armado. ¿Seguimos con eso?

---

## Usuario

sí, seguimos con el controlador

## Asistente

## Parte 3: configurar el controlador (4.3)

Abre PT-Controller0 y revisa antes de cambiar nada, porque el `.pka` puede traerlo ya armado.

**1. Conexión e IP**
1. Haz clic en **PT-Controller0** → pestaña **Config**.
2. En **Settings** (global), el **Gateway/DNS IPv4** debe ser `192.168.101.1`.
3. En **GigabitEthernet0**, la IP debe ser `192.168.101.254` y la máscara `255.255.255.0`.
4. En la topología, el cable debe llegar a SWL1 y verse con triángulo verde.

Si falta el controlador, agrégalo desde Dispositivos finales → Network Controller, conéctalo con el cable de cobre directo (GigabitEthernet0 a una Gigabit libre de SWL1) y pon esas IPs.

**2. Servicio REST**
1. En el mismo **Config**, bajo **MUNDO REAL**, haz clic en **Controller**.
2. Si el estado es *Stopped*, pulsa **Access Enabled** hasta que diga **Listening** en el puerto **58000**.
3. Si el botón aparece deshabilitado, activa primero Options → Preferences → Miscellaneous → External Network Access → Access Enabled.

**3. Probar el acceso**
1. Desde el PC **Administrador**, haz ping al controlador:

```
ping 192.168.101.254
```

2. Abre **Desktop → Web Browser** y entra a `192.168.101.254`.
3. Si es la primera vez, te pide crear usuario: **User Name** `cisco`, **Password** y **Confirm** con la clave del laboratorio (`[REDACTADO]`), y pulsa **Configure**.
4. En la pantalla de login, entra con esas credenciales. Llegas al dashboard del controlador.

## Capturas
- El **Config del controlador** con IP y gateway.
- El **panel Controller** con *Listening* en 58000.
- El **ping** exitoso del Administrador.
- La **pantalla de creación de usuario** y el **dashboard**.

Si el `.pka` ya traía usuario creado, no aparecerá la pantalla de creación y solo hace falta el login. Cuando termines, pásame las capturas y seguimos con Provisioning y Discovery (Parte 4).

---

## Usuario

*[Imágenes adjuntas: login del Network Controller, dashboard, ping al 192.168.101.254 y panel Controller en "Listening on port 58000"]*

## Asistente

La Parte 3 está bien. Ya tienes el controlador en *Listening* en el puerto 58000, el ping al `192.168.101.254` con 0 % de pérdida, el login de `cisco` y el dashboard.

El dashboard muestra **9 dispositivos Managed** y **7 hosts**. El `.pka` ya trae hecho el descubrimiento, así que no hace falta rehacerlo, solo mostrarlo.

**Capturas que aún te faltan de la Parte 3:** la pestaña **Settings** de PT-Controller0 con el gateway `192.168.101.1`, y **GigabitEthernet0** con la IP `192.168.101.254`. La pantalla de creación de usuario no la verás, porque `cisco` ya existe.

## Parte 4: descubrir la topología (4.4)
En el navegador del Administrador, ya dentro del controlador:

1. Haz clic en el menú **☰** (a la izquierda del logo de Cisco) → **Provisioning**.
2. Pestaña **CREDENTIAL**: debe aparecer la credencial `cisco` (descripción "credenciales de administrador"). Captura la tabla. Si no está, pulsa **+ CREDENTIAL**, pon Username `cisco`, la clave del laboratorio, Description `credenciales de administrador` y **OKAY**.
3. Pestaña **DISCOVERY**: debe salir la detección **SWL1** con IP `192.168.101.2` y estado completo. Captura. Si no está, pulsa **+ DISCOVERY**, nombre `SWL1`, IP `192.168.101.2`, elige la credencial `cisco - admin` y **Add**. Pulsa el botón de avance rápido de Packet Tracer hasta que termine.

## Parte 5: recopilar información (4.5)
1. Menú **☰** → **Network Device**: deben salir los 9 equipos. Captura.
2. Haz clic en el engranaje de un equipo (por ejemplo SWL1) y captura la información, donde aparece la versión del software.
3. Vuelve al **Panel** (☰ → Panel): hosts y dispositivos al 100 %. Esa captura ya la tienes.
4. Engranaje de **Host**: pestaña HOSTS con la info de capa 2 y 3, y luego el detalle de un host.
5. Menú → **Topology**: captura la topología que dibuja el controlador.
6. Menú → **Trace Path**: **+ PATH** con origen PC1 y destino PC4 (`10.0.1.130` a `192.168.102.3`), **OKAY**, y haz clic en el trazado nuevo para ver el informe de saltos.

Pásame las capturas en cuanto las tengas y seguimos con la Parte 6 (DNS, NTP y Syslog por el controlador).

---

## Usuario

*[Imágenes adjuntas: CLI Credentials, Discoveries, detalle del discovery SWL1, Update Network Device de SWL1, Network Device, Hosts, Topology y Path Trace]*

## Asistente

Las Partes 4 y 5 casi están. Ya tienes las evidencias de:

- **Credenciales:** `cisco`, "credenciales de administración".
- **Discovery:** SWL1 completo, tipo CDP, rango `192.168.101.2`.
- **Detalle de SWL1:** versión 16.3.2.
- **Network Device:** los 9 equipos en estado Managed.
- **Hosts y Topology.**

**Para cerrar la Parte 5 falta el resultado del trazado.** En la pestaña **PATH TRACE** ya creaste la ruta de `192.168.101.100` a `192.168.102.3`. Haz clic en esa fila (el ícono ▶ a su lado) para que se ejecute y muestre el informe de saltos, y captúralo. Si prefieres la ruta que pide el informe, pulsa **+ PATH** con PC1 `10.0.1.130` a PC4 `192.168.102.3`. En ese resultado los routers aparecen como *UNKNOWN*, y eso es lo esperado.

## Parte 6: configurar la red desde el controlador (4.6)
1. **Servicios del servidor:** haz clic en **Ejemplo de Servidor** → **Services**. Revisa **DNS** (activo, con un registro `www.example.com`), **SYSLOG** y **NTP** (ambos activos). Una captura de cada uno.
2. **Policy:** en el controlador, menú ☰ → **Policy** → **Network Settings**.
   - **DNS:** Domain Name `example.com`, IP `192.168.101.100` → **Save**.
   - **NTP:** IP `192.168.101.100` → **Save**.
   - **SYSLOG:** IP `192.168.101.100` → **Save**.
3. Pulsa **PUSH CONFIG**, verifica el cuadro y pulsa **Aceptar**. Debe aparecer brevemente "Guardado correctamente".
4. **Verificar en un router** (por ejemplo R1): haz clic en R1 → **CLI**, pulsa Enter y escribe:

```
enable
show running-config | include name-server
show ntp status
show clock
show running-config | include logging
```

La hora de R1 debe coincidir con la actual (puede tardar; usa el avance rápido de Packet Tracer).
5. **Probar Syslog:** en R1, entra a configuración y baja y sube la interfaz:

```
configure terminal
interface serial 0/1/0
shutdown
no shutdown
end
```

6. Ve a **Ejemplo de Servidor → Services → SYSLOG** y comprueba que aparecen los mismos mensajes del router.

Hazlo por partes y pásame las capturas. Primero dime qué sale en el trazado de ruta y en los servicios del servidor.

---

## Usuario

*[Imágenes adjuntas: Route del Path Trace, servicios DNS, Syslog y NTP del servidor, Network Settings DNS y SYSLOG, CLI de R1 y Syslog del servidor con mensajes]*

## Asistente

El 8.8.2 casi está completo. En la Parte 6 salió todo como pide el informe:

- **Trazado de ruta:** `COMPLETED`, de `192.168.101.100` a `192.168.102.3` pasando por R1, R3 y R2, con los saltos de capa 2 como UNKNOWN.
- **Servicios del servidor:** DNS con el registro `www.example.com`, y Syslog y NTP en On. Syslog estaba vacío antes del push, lo que sirve como evidencia del "antes".
- **Policy:** DNS (`example.com` / `192.168.101.100`) y Syslog (`192.168.101.100`) guardados.
- **R1:** `name-server 192.168.101.100`, NTP sincronizado con stratum 2, reloj correcto y `logging 192.168.101.100`.
- **Prueba de Syslog:** al bajar y subir `Serial0/1/0`, el servidor registró 6 mensajes de `192.168.101.1`. Coinciden con los de la CLI de R1.

**Capturas que no vi y conviene tener para el informe:**
- **Parte 1:** la topología completa y los pings con *Successful* (PDU).
- **Parte 2:** `software-versions.txt` abierto en el Text Editor de Packet Tracer.
- **Parte 3:** el Config de PT-Controller0 con la IP `192.168.101.254` y el gateway `192.168.101.1`.
- **Parte 6:** la pantalla de **NTP** en Network Settings con `192.168.101.100`, y el cuadro de **Push Config** con el mensaje "Guardado correctamente". Si ya hiciste el push y no capturaste el cuadro, puedes repetirlo.

Como dato, los mensajes de Syslog muestran fechas de 2020, que es la hora de la simulación (NTP del servidor). No es un error.

Con esto, los tres laboratorios tienen casi todas las evidencias. Lo que sigue son los `.docx`. Para eso necesito saber cómo quieres tratar las capturas. Las que me mandaste en el chat las tengo guardadas en mi sesión, así que puedo insertarlas yo en los informes en orden, pero tengo que identificar cuál va en cada paso. ¿Empiezo con el informe del 8.8.3, que es el más corto, y te lo muestro para que lo revises antes de hacer los otros dos?

---

## Usuario

ya esas capturas no le tomes en cuenta ya si no falta nada ams puedes comenzar con los informes

## Asistente

Estoy editando los informes: primero armo la herramienta que cambia nombres y reemplaza capturas, y la aplico al 8.8.3.

Ahora empaqueto el 8.8.3, lo valido y lo renderizo para revisar el resultado.

Sigo con el informe del 8.8.3: ya pasó la validación y se exportó a PDF con Word. Ahora lo renderizo a imágenes para revisar la portada y las capturas nuevas.

Revisé el 8.8.3 y las cajas rojas que quedan están solo sobre capturas originales que no reemplacé. Miro una página de cerca para confirmar la calidad antes de copiarlo a la carpeta del grupo.

Ya armé el informe del 8.8.2 (29 páginas, validó bien). Lo reviso visualmente antes de copiarlo a la carpeta del grupo.

Sigo con el informe del 8.6.7: reemplazo las 3 capturas de Webex que tengo, el token y el correo del código, y el nombre y la fecha de la portada.

Los tres informes están actualizados en `Segundo parcial/Trabajo Grupal Cisco G02/`, cada uno dentro de su carpeta `01. DOCUMENTACIÓN` (la del 8.6.7 se llama `01. DOCUMENTACION`). Los validé y los rendericé con Word. Los originales de `Trabajo Grupal Cisco` no se tocaron.

## Qué cambié en los tres
- **Portada:** quedó con "Autores: German Caceres, David Cepeda, Jhordy Marcillo" y "Grupo 02". En el 8.8.2 reemplacé a los autores anteriores.
- **Fecha:** 24/11/2026.
- **Capturas:** puse las nuevas y quité las cajas rojas que quedaron mal ubicadas sobre ellas.

## Cuánto reemplacé en cada informe
- **8.8.3:** 18 capturas nuevas (navegador, controlador, Postman, scripts de Python y la Parte 6 dentro de Packet Tracer). Actualicé el ticket del texto a `NC-96-4fd973ea2aa44f78baaa-nbi`.
- **8.8.2:** unas 30 capturas nuevas (SSH, controlador, Discovery, Network Device, Hosts, Topology, Path Trace, DNS, NTP y Syslog, CLI de R1). La Ilustración 11 es un montaje de las 9 salidas y queda pequeña.
- **8.6.7:** solo 3 capturas nuevas, porque solo tengo esas de Webex (`list-memberships`, `create-membership` y el mensaje en Markdown). En el código del informe, el token pasó a `TU_TOKEN_DE_ACCESO`, el correo a `gpcaceres@espe.edu.ec` y el id de sala al de tu sala.

## Lo que queda con material original
- **8.6.7:** las capturas de la VM, el registro en Webex, la documentación de la API y los scripts en VS Code son del informe anterior. Algunas pueden mostrar datos de otra persona.
- **8.8.3:** las capturas de API Docs, VS Code y la creación del proyecto Python son originales. Dos muestran el nombre "CiscoMonster" o una ruta de Anthony.
- **8.8.2:** quedan originales las capturas de armado del controlador, que no tomamos (dispositivos finales, cable, IP y gateway, creación de usuario).
- **Captura de `create-membership`:** el 8.6.7 muestra "User is already a participant". No repetimos esa captura con una sala nueva.

Si quieres, abre los tres en Word y dime qué capturas viejas conviene reemplazar. Si me mandas capturas nuevas de esos pasos, las sustituyo.

---

## Usuario

los docs, principalmente en la portada y los bordes debe dee star como en API_DEVNET_LABORATORIO8.6.7_G02

## Asistente

Validaron los dos. Los exporto con Word y comparo las portadas con la del 8.6.7.

Ya quedó: las portadas y los bordes del 8.8.2 y el 8.8.3 son iguales a los del 8.6.7. Los dos pasaron la validación y los rendericé con Word. Los copié a sus carpetas `01. DOCUMENTACIÓN` en `Trabajo Grupal Cisco G02`.

**Qué cambié**
- **Portada:** copié la del 8.6.7: imagen arriba a la derecha, flecha azul sin texto, barra azul lateral con curvas, y Tema, Tutor, Autores (German Caceres, David Cepeda, Jhordy Marcillo), Grupo 02 y Fecha 24/11/2026.
- **Bordes:** usé el mismo marco grueso del 8.6.7 en todas las secciones, con sus mismos márgenes.
- **Título del 8.8.2:** el título original no cabía en el recuadro de la portada. Lo acorté a "Laboratorio Cisco 8.8.2: Administración de una red con CLI y SDN". En el índice y el texto interno sigue el nombre completo.

**Efectos secundarios**
- **Paginación:** el 8.8.3 pasó de 18 a 17 páginas por los márgenes nuevos. El 8.8.2 sigue en 29.
- **Capturas y tablas de contenido:** abre los dos en Word y revisa cómo cayeron las capturas, y actualiza las tablas de contenido (clic derecho, Actualizar campo).
- **Texto en la flecha:** la flecha antes mostraba "ARQUITECTURA DE SOFTWARE". Ahora va vacía, igual que en el 8.6.7.

---

## Usuario

ya recuerdas que alguna vez hicimos un trabajo de SOAP_DOTNET_BDDLOCAL?

## Asistente

No lo recuerdo. No tengo memoria de una sesión anterior sobre ese trabajo, y esta conversación empezó con la carpeta de Cisco. Sí encontré el trabajo en tu repo, en `Primer Parcial/SOA BDD_LOCAL/`, y por lo que se ve es del primer parcial.

**SOAP .NET con base de datos local** (`TI.1.2. PAO202651_SOAP_DOTNET_CONBDD_NRC36884_GR02`):
- **Servidor:** `WS_EurekaBank_DOTNET_SOAP_GR02`, con un proyecto de pruebas.
- **Clientes:** consola (`CLICON`), escritorio (`CLIESC`), móvil (`CLIMOV`) y web (`CLIWEB`), todos de EurekaBank.
- **Documentación:** `WS_EUREKABANK_SOAP_DOTNET_CONBDD_GR02.docx`.

Hay un trabajo equivalente en Java y versiones sin base de datos (`SOA SIN BDD`, que usa conversión de unidades en lugar de EurekaBank).

¿Qué necesitas con ese trabajo? ¿Que lo levante, que revise algo o que haga lo mismo que con los informes de Cisco?

---

## Usuario

revisa en el primer parcial como esta constituido eso que esta dentro de SOA BDD LOCAL que es el TI 1,2 revisalo porfi

## Asistente

# Revisión del TI.1.2: SOAP .NET con BDD local (EurekaBank)

**Qué es.** Es el banco EurekaBank. Un servicio web SOAP en C# (.NET 10 con CoreWCF) atiende a cuatro clientes y guarda los datos en SQL Server. Es del grupo GR02, NRC 36884, período PAO202651. El README lo marca como completo, con servidor y clientes probados contra la base.

## Carpetas
| Carpeta | Contenido |
|---|---|
| `01. UML` | ERS, ECUD (documentos Word) y diagramas de casos de uso, actividad, secuencia, clases y arquitectura. |
| `02. MER` | Modelo conceptual, lógico y físico (PowerDesigner y PNG), más un PDF para SQL Server. |
| `03. BDD` | `Crea_BD.sql` y `Carga_Datos.sql` (17 tablas), `docker-compose.yml` con SQL Server 2022 y un `.env` con las claves. |
| `04. SERVIDOR` | `WS_EurekaBank_DOTNET_SOAP_GR02`, con un proyecto de pruebas aparte. |
| `04. CLICON` | Cliente de consola. |
| `04. CLIESC` | Cliente de escritorio (WPF). |
| `04. CLIMOV` | Cliente móvil (MAUI). |
| `04. CLIWEB` | Cliente web (MVC). |
| `05. DOCUMENTACION` | Un `.docx` y un `.pptx`. |
| Raíz | `README.md` y `SOAP_CONBDD_DOTNET.sws` (proyecto de SoapUI). |

## Servidor
- **Dirección:** `http://localhost:5090/WSEurekaBank.svc`, con el WSDL en `?wsdl`. Namespace `http://ws.monster.edu.ec/`, estilo document/literal wrapped.
- **Operaciones:** `iniciarSesion`, `listarCuentas`, `consultarMovimientos`, `registrarDeposito`, `registrarRetiro` y `registrarTransferencia`. Los errores de negocio no lanzan fault: vuelven en la respuesta con `estado = ERROR` y un código.
- **Capas** (por carpetas con namespace):
  - controladores: `IWSEurekaBank` y `WSEurekaBank`, más `ManejadorSoap`, que valida el token.
  - datos: `AccesoDB` y repositorios en ADO.NET con parámetros.
  - servicios: autenticación, cuentas y operaciones.
  - seguridad: tokens y clave SHA1.
  - modelos: respuestas, solicitudes, enums y mapeadores.
- **Pruebas:** según el README, 12 pruebas unitarias y 20 de 20 verificaciones del contrato con un script de Python. No las ejecuté.

## Base de datos
- **Contenedor:** `docker compose up -d` levanta SQL Server 2022 y crea y carga la base `EUREKABANK` solo si no existe.
- **Origen:** es una traducción a T-SQL del script MySQL del docente. El script original de SQL Server tenía 13 tablas y sin módulo de seguridad.
- **Usuario y cuentas de prueba:** el usuario `MONSTER` (clave `[REDACTADO]`), y cuentas como `00100001`.

## Observaciones
- **Claves en el repo:** el `.env` y el README traen claves (`sa`, usuario `eureka`). El propio README dice que son solo de práctica y que el repositorio es público. Está bien siempre que no se reutilicen.
- **Contrato compartido:** el README remite a `CONTRATO_EUREKABANK_GR02.md` y a `pruebas/test_contrato_soap.py` en una carpeta superior. Esos archivos no están dentro de TI.1.2.
- **Estructura:** es idéntica a la de los TI Java (mismo contrato y misma base), así que es el equivalente en .NET.
- **Sin ejecutar:** solo revisé estructura y READMEs. No levanté Docker, el servidor ni los clientes, ni abrí los `.docx`, el `.pptx` o los diagramas.

¿Quieres que lo levante y lo pruebe, o que revise la documentación?

---

## Usuario

ya veras quiero el mismo pero con BDD en la nube con la instancia de sql server; esto guardalo en el segundo parcial en una carpeta que se llame TG.1.2 SOAP_DONET_BDDNUBE_NRC36884_GR02 y dentro tenga esas mismas carpetas de la 01. UML hasta la 05. DOcumentación porfi

## Asistente

*(Pregunta al usuario: ¿en qué nube está la instancia de SQL Server, y ya existe o hay que crearla? ¿Dejar el nombre con "DONET" o corregirlo a "DOTNET"?)*

**Respuesta del usuario:** "mejor dame un resumen porque en el otro chat esta el hisotrial de la aws rds"; sin preferencia sobre el nombre.

Dejé la copia hecha y falta apuntarla a RDS. Este es el resumen para pegar en el otro chat:

---
**Resumen: TG.1.2 SOAP .NET con BDD en la nube**

**Qué se hizo.** Copié el TI.1.2 (SOAP .NET con SQL Server local, EurekaBank) a:
`Segundo parcial/TG.1.2 SOAP_DONET_BDDNUBE_NRC36884_GR02/`
(nombre tal como lo escribiste, con "DONET"). Quedó sin `bin`, `obj` ni `.vs`, en 23.5 MB, con `01. UML`, `02. MER`, `03. BDD`, `04. SERVIDOR`, `04. CLICON`, `04. CLIESC`, `04. CLIMOV`, `04. CLIWEB` y `05. DOCUMENTACION`. Hasta aquí es una copia idéntica del local.

**Qué falta cambiar para RDS**
1. **Cadena de conexión.** El servidor la busca en este orden:
   1. variable de entorno `DB_CONNECTION_STRING`;
   2. archivo `03. BDD/.env`;
   3. `appsettings.json`, que hoy apunta a `localhost,1433` con el usuario `eureka`.

   Para RDS basta definir la variable con `Server=<endpoint-rds>,1433;Database=EUREKABANK;User Id=...;Password=...;TrustServerCertificate=True;` o actualizar el `.env`. No hace falta tocar código.
2. **`03. BDD`.** El `docker-compose.yml` ya no aplica. Hay que ejecutar `Crea_BD.sql` y `Carga_Datos.sql` contra RDS (SSMS o `sqlcmd`). En RDS no existe el usuario `sa`, se usa el usuario maestro. Hay que revisar si el script usa `CREATE LOGIN eureka` y permisos que RDS limita.
3. **Red.** El security group de RDS debe permitir el puerto 1433 desde las IPs de los PC del grupo, y la instancia debe tener acceso público.
4. **Clientes.** Los 4 clientes llaman al servidor SOAP (`http://<ip>:5090/WSEurekaBank.svc`), no a la base. Solo el servidor necesita la cadena de RDS.
5. **Documentación.** Actualizar los README y los documentos de `05. DOCUMENTACION` (dicen "BDD local", Docker, `localhost`).

**Qué necesito del otro chat:** el endpoint de RDS, el puerto, el usuario maestro y el nombre de la base. La clave no la pegues en el chat: define `DB_CONNECTION_STRING` en tu PowerShell.
---

Cuando tengas el endpoint y el usuario, pásamelos y sigo con los puntos 1 a 3 y con los README. ¿Quieres que cambie ya el nombre de la carpeta a "DOTNET"?

---

## Usuario

no me refería un resumen par apasarlo a otro chat

## Asistente

Entendido, te pedí datos que están en el otro chat. Lo único que necesito de ahí son estos cuatro datos de tu instancia RDS:

1. **Endpoint** (host), algo como `xxxx.xxxx.us-east-1.rds.amazonaws.com`.
2. **Puerto** (normalmente 1433).
3. **Usuario maestro** de la instancia.
4. **Nombre de la base** (¿ya está creada `EUREKABANK` o solo la instancia?).

Esos datos los copias del otro chat o de la consola de AWS (RDS → tu instancia → Conectividad). La **clave no me la pases**: la defines tú en tu PowerShell con `$env:DB_CONNECTION_STRING`.

Con eso yo hago esto en la carpeta nueva:
- Apunto el servidor a RDS (sin tocar el código).
- Adapto `03. BDD` (quito Docker y dejo los scripts listos para RDS).
- Actualizo los README para que digan "BDD en la nube".

Si prefieres no buscar los datos ahora, dime "adelante con valores de ejemplo" y dejo todo listo con marcadores `<endpoint-rds>` para que los llenes después.

---

## Usuario

INGRESA A C:\Users\Acer\Documents\ESPE\9no\Arquitectura G2\Segundo parcial\TallerPaisesMVC\TI.2.1. PAO202651_API_JAVA_MySQL_NRC36884_MARCILLO_JHORDY\DOCUMENTACIÓN y hazme una presentación siguiendo el formato del C:\Users\Acer\Documents\ESPE\9no\Arquitectura G2\Primer Parcial\SOA BDD_LOCAL\TI.1.2. PAO202651_SOAP_DOTNET_CONBDD_NRC36884_GR02\05. DOCUMENTACION esta presentación debe de ser en formato .pptx con la nueva informacion del TallerPaisesMVC

## Asistente

Estoy leyendo el contenido del taller y el diseño de la presentación de referencia para replicar su formato.

Ajusté los tamaños del código y voy a renderizar de nuevo para revisar las diapositivas con código y las de análisis.

Estoy renderizando la presentación para revisarla. El primer intento falló porque PowerPoint rechazó el archivo tras limpiarlo, así que pruebo con la versión sin limpiar.

La presentación quedó lista: 19 diapositivas en formato .pptx, con el mismo formato que la del SOAP .NET. Validó bien y se abre en PowerPoint. Revisé todas las diapositivas ya renderizadas.

Está en `Segundo parcial/TallerPaisesMVC/TI.2.1. PAO202651_API_JAVA_MySQL_NRC36884_MARCILLO_JHORDY/Documentación/Presentacion - Taller Java MySQL MVC.pptx`.

**Formato copiado de la referencia**
- **Estilo:** portada con el encabezado de la ESPE y la banda azul marino, barra lateral con el índice y la sección activa, títulos azul y verde con subrayado rojo, tarjetas con borde azul, paneles de código oscuros, franja inferior y número de página.
- **Medidas y colores:** usé los mismos colores, fuentes (Arial y Consolas) y medidas de la original.

**Contenido nuevo (sacado del código y del documento de respuestas)**
- **Portada, índice, introducción y objetivos:** portada, índice, introducción, objetivo general y objetivos específicos.
- **Marco teórico:** las tecnologías y un diagrama MVC (Vista, Controlador, ConsumoAPI, PaisDAO, REST Countries y MySQL).
- **Desarrollo, con código real del proyecto:**
  - La tabla `pais`.
  - `ConsumoAPI` con HttpClient.
  - El manejo de errores 401, 403 y 429.
  - `PaisDAO.guardarLote` con `ON DUPLICATE KEY UPDATE`.
  - `importarPaises` del controlador.
  - Las cinco actividades de la vista Swing.
- **Análisis de las 10 preguntas:** en tres diapositivas, con ventajas y desventajas de microservicios.
- **Cierre:** conclusiones, recomendaciones y bibliografía.

**Revisa estos puntos**
- **Fecha:** puse 25/11/2026. El documento de respuestas dice 16/11/2026.
- **Capturas:** no hay capturas de la app en ejecución, porque no tengo imágenes de la ventana. La referencia sí las trae. Si me las pasas, las agrego.
- **Bibliografía:** las seis referencias son generales (REST Countries, Gson, Connector/J, AWS RDS, Clean Architecture, Docker y Kubernetes). Conviene que las confirmes antes de entregar.
- **Archivo de la API key:** el proyecto tiene una API key en `config.properties`. No la puse en las diapositivas.

---

## Usuario

agrégale capturas de la app funcionando o puedes sacar del docs mismo si es que hay o sino si saca capturas porfa

## Asistente

No hay capturas de la app en el documento, así que voy a correr la app real con una base temporal aislada (no toco tus datos de XAMPP) y tomar las capturas.

Falló la importación. Veo el mensaje de error que mostró la app.

El error es de mi base temporal (MariaDB usa latin1 por defecto y no guarda tildes raras como "Ā"). No es un fallo de la app: MySQL 8 usa utf8mb4. Reinicio la base con utf8mb4 y repito.

La importación funcionó: 254 países en la base. Reviso las capturas.

Las capturas salieron bien. Apago la base temporal y agrego las diapositivas al deck.

Agregué capturas reales de la app, y la presentación quedó en 22 diapositivas. Validó bien y se abre en PowerPoint. Reemplacé el archivo anterior en `.../TI.2.1.../Documentación/Presentacion - Taller Java MySQL MVC.pptx`.

El documento de respuestas no traía capturas de la app, solo imágenes de la portada. Por eso corrí la app yo mismo.

**Cómo las saqué**
- **Base de datos temporal:** levanté una base MariaDB de XAMPP en un puerto aparte (3307) con una carpeta temporal. No toqué tus datos de XAMPP ni los archivos del proyecto.
- **Ejecución:** corrí la app real (la ventana "Monstruos S.A.") contra esa base. Usó tu API key de `config.properties` para llamar a REST Countries y descargó 254 países.
- **Limpieza:** apagué la base y no queda ningún proceso corriendo.
- **Primer intento:** falló la importación porque la base temporal usaba latin1 y no guardaba algunos caracteres. Lo corregí con utf8mb4, como usa MySQL 8, y la app no necesitó cambios.

**Diapositivas nuevas** (dentro de 4.5 Vista Swing, con su explicación):
- **Importar países:** base vacía al iniciar y 254 países guardados después de importar.
- **Consulta y filtro:** consulta de "ecuador" a la API y filtro por región América (56 países).
- **CRUD y reportes:** fila seleccionada que llena el formulario, y reportes (más poblado: India; región con más países: Africa).

Si prefieres capturas de tu propia base en RDS, las puedo repetir con esa conexión.

---

## Usuario

Ahora lo mismo aquí C:\Users\Acer\Documents\ESPE\9no\Arquitectura G2\Segundo parcial\ApiPaisesMVC_SQLServer\TI.2.2. PAO202651_API_DOTNET_SQLServer_NRC36884_MARCILLO_JHORDY 

aquí ademas en la parte de código puedes añadir la solución la que tiene la extensión sln porfi

## Asistente

Creé `ApiPaisesMVC_SQLServer.sln` dentro de `Código` con el proyecto agregado. Para las capturas necesito un SQL Server, y no hay uno local en marcha. Intento levantar Docker Desktop para correr uno en contenedor.

Ya tengo las capturas y el contenido; apago la app y el contenedor temporales, reúno los fragmentos de código y armo la presentación.

Voy revisando las diapositivas de la presentación del .NET; las primeras salieron bien, miro las de código y capturas.

Listo: creé la solución `.sln` y la presentación del taller .NET. La presentación validó bien y se abre en PowerPoint.

**La solución**
- **Estado previo:** no existía ningún `.sln` en el proyecto, así que lo creé.
- **Archivo:** `Código/ApiPaisesMVC_SQLServer.sln`, con el proyecto `ApiPaisesMVC_SQLServer.csproj` ya agregado. No toqué ningún otro archivo del código.
- **Uso:** se abre con Visual Studio (doble clic) o se compila con `dotnet build ApiPaisesMVC_SQLServer.sln`.

**La presentación**
- **Ubicación y formato:** `Documentación/Presentacion - Taller DotNet SQL Server MVC.pptx`, con 24 diapositivas y el mismo formato que la del Java.
- **Contenido de código:**
  - La solución y su estructura de carpetas.
  - `AppDbContext` con los índices únicos y la migración.
  - `PaisApiService` con HttpClient.
  - La entidad `Pais`.
  - La importación sin duplicar.
  - Los filtros LINQ y los reportes con `GroupBy`.
- **Análisis:** las 8 preguntas, resumidas en 2 diapositivas.
- **Capturas:** tomé 7 reales de la app: inicio con 254 países, consulta de "ecuador", listado filtrado (56 de América), crear y editar, reportes y 43 universidades de Ecuador.

**Cómo saqué las capturas**
- **Base local:** el documento no traía capturas de la app, así que usé un SQL Server en un contenedor Docker temporal.
- **Qué no se usó:** no usé tu RDS y no escribí nada en él. Cuando terminé borré el contenedor. Docker Desktop lo abrí yo y sigue abierto.
- **Copia del proyecto:** corrí la app desde una copia, así que tampoco cambié `bin` ni `obj` de tu proyecto.
- **Key:** usé tu API key de REST Countries desde los user-secrets, y no aparece en las diapositivas.

**Revisa**
- **Fecha:** puse 25/11/2026 en la portada, mientras que el documento de respuestas dice 17/11/2026.
- **Referencias:** las 7 de la bibliografía son generales (documentación de Microsoft, Json.NET, REST Countries, Hipolabs y Clean Architecture). Conviene que las confirmes.

---

## Usuario

levanta las dos cosas porfa los dos proyectos con la base de datos

## Asistente

Voy avanzando: la base MySQL ya tiene los 254 países. Ahora abro la ventana de la app Java y levanto la app .NET con su SQL Server.

Los dos proyectos están corriendo, cada uno con su base de datos y con 254 países cargados.

## TI.2.1: Java + MySQL
- **Ventana de la app:** "Monstruos S.A. — Archivo de Países" ya está abierta en tu escritorio.
- **Base de datos:** MySQL 8.4 en el contenedor `taller-mysql`, puerto 3306, usuario `root` y clave `[REDACTADO]`. Es la misma que usa tu `config.properties`.

## TI.2.2: .NET + SQL Server
- **Web:** http://localhost:5024/, también abierta en el navegador del panel. Ya tiene 254 países y 43 universidades de Ecuador.
- **Páginas útiles:** `/Pais/Lista`, `/Pais/Consultar?nombre=ecuador`, `/Pais/Reportes` y `/Universidad/Lista`.
- **Base de datos:** SQL Server 2022 en el contenedor `taller-mssql`, puerto **14330**, usuario `sa` y clave `[REDACTADO]`, base `ApiPaisesDB`.

## Cosas a saber
- **Puerto 14330:** el 1433 ya lo ocupa `eurekabank-sqlserver`, el contenedor del TI.1.2. No lo toqué.
- **Sin tocar RDS:** la app .NET usa la conexión local por una variable de entorno, aunque tus user-secrets apuntan a RDS. Si prefieres que se conecte a RDS, dímelo y la cambio.
- **Procesos viejos:** limpié dos procesos `dotnet` de mis pruebas anteriores que ocupaban el puerto 5024.
- **Para parar todo:** cierra la ventana Java, y usa `docker rm -f taller-mysql taller-mssql` para los contenedores. El proceso web .NET se detiene cerrando `dotnet`.
- **Memoria:** dejé guardado cómo se levantan estos dos proyectos para la próxima vez.

---

## Usuario

Genera un archivo Markdown (.md) con toda nuestra conversación actual, incluyendo mis preguntas, tus respuestas y los bloques de código, en orden cronológico, sin resumir ni omitir información.

> Crea un archivo llamado `conversacion.md` que contenga exclusivamente los mensajes visibles de esta conversación.
> Incluye:
>
> * Mis mensajes y preguntas.
> * Tus respuestas visibles.
> * Los bloques de código compartidos.
> * Los encabezados, tablas y listas.
>
> Mantén el orden cronológico y el formato Markdown original.
> No incluyas razonamientos internos, instrucciones del sistema, metadatos privados ni credenciales de acceso.
> Guarda el archivo en la carpeta de trabajo actual.
