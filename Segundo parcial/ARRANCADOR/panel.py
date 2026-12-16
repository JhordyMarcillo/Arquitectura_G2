"""Panel local de la Unidad 2 (EurekaBank GR02): bases en AWS, servidores, clientes y acceso de companeros.

Se abre con PANEL_UNIDAD2.bat. Solo escucha en 127.0.0.1: nadie de la red puede manejarlo.
No guarda claves: usa la AWS CLI ya configurada, los .env de cada trabajo y los archivos de %USERPROFILE%\\.aws.
"""
import ipaddress
import json
import os
import secrets
import shutil
import socket
import subprocess
import tempfile
import threading
import urllib.request
import webbrowser
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path

PUERTO = 8765
RAIZ = Path(__file__).resolve().parent.parent          # carpeta "Segundo parcial"
TOKEN = secrets.token_hex(16)                          # evita que otra pagina web mande ordenes al panel
REGION, GRUPO = "us-east-1", "sg-0afa01e19a3b63b69"
PAYARA = Path(os.environ.get("PAYARA_HOME", Path.home() / "Documents" / "payara7"))
DOMINIO, ADMIN, HTTP_JAVA = "eurekarest", "9148", 9180
LOGS = Path(tempfile.gettempdir()) / "panel_unidad2"
LOGS.mkdir(exist_ok=True)

BASES = {"mysql": ("arqg2-mysql", 3306), "sqlserver": ("arqg2-sqlserver", 1433)}


def carpeta(prefijo):
    return next(p for p in RAIZ.iterdir() if p.is_dir() and p.name.startswith(prefijo))


def proyecto(tg, parte):
    d = carpeta(tg) / ("04. " + parte)
    return next(p for p in d.iterdir() if p.is_dir() and (parte == "SERVIDOR" or p.name.startswith(parte)))


def carpeta_servidor(tg):
    """Carpeta del servidor .NET: la que tiene el .csproj (no .github ni las pruebas)."""
    base = proyecto(f"TG.{tg}.", "SERVIDOR")
    return next(p.parent for p in sorted(base.rglob("*.csproj")) if not p.parent.name.endswith(".Tests"))


JAVA_SOAP = f"http://localhost:{HTTP_JAVA}/WS_EurekaBank_JAVA_SOAP_NUBE_GR02/WSEurekaBank"
JAVA_REST = f"http://localhost:{HTTP_JAVA}/WS_EurekaBank_JAVA_RESTFUL_GR02/api/eurekabank"
TRABAJOS = {
    "2.1": {"nombre": "SOAP Java", "base": "mysql", "java": True, "puerto": HTTP_JAVA, "url": JAVA_SOAP,
            "web": f"http://localhost:{HTTP_JAVA}/CLIWEB_EurekaBank_JAVA_SOAP_NUBE_GR02/"},
    "2.2": {"nombre": "SOAP .NET", "base": "sqlserver", "java": False, "puerto": 5190, "url": "http://localhost:5190/WSEurekaBank.svc",
            "puerto_web": 5290, "web": "http://localhost:5290/"},
    "2.3": {"nombre": "RESTful Java", "base": "mysql", "java": True, "puerto": HTTP_JAVA, "url": JAVA_REST,
            "web": f"http://localhost:{HTTP_JAVA}/CLIWEB_EurekaBank_JAVA_RESTFUL_GR02/"},
    "2.4": {"nombre": "RESTful .NET", "base": "sqlserver", "java": False, "puerto": 5080, "url": "http://localhost:5080/api/eurekabank",
            "puerto_web": 5090, "web": "http://localhost:5090/"},
}


# ------------------------------------------------------------------ utilidades
def correr(args, timeout=300, env=None, cwd=None):
    p = subprocess.run([str(a) for a in args], capture_output=True, text=True, errors="replace", timeout=timeout, env=env, cwd=cwd)
    return p.returncode, (p.stdout + p.stderr).strip()


def aws(*args):
    codigo, salida = correr(["aws", *args, "--region", REGION], timeout=60)
    if codigo != 0:
        raise RuntimeError("AWS: " + salida[-300:] + "  (si la sesion vencio, ejecute: aws login)")
    return salida


def abierto(puerto):
    with socket.socket() as s:
        s.settimeout(0.3)
        return s.connect_ex(("127.0.0.1", puerto)) == 0


def ip_publica():
    return urllib.request.urlopen("https://checkip.amazonaws.com", timeout=10).read().decode().strip()


def ip_local():
    with socket.socket(socket.AF_INET, socket.SOCK_DGRAM) as s:
        try:
            s.connect(("8.8.8.8", 80))
            return s.getsockname()[0]
        except OSError:
            return "127.0.0.1"


def oculto(args, cwd, env, nombre):
    registro = open(LOGS / (nombre + ".log"), "w", encoding="utf-8", errors="replace")
    subprocess.Popen([str(a) for a in args], cwd=cwd, env=env, stdout=registro, stderr=subprocess.STDOUT,
                     creationflags=subprocess.CREATE_NO_WINDOW)


def ventana(args, cwd):
    subprocess.Popen([str(a) for a in args], cwd=cwd, creationflags=subprocess.CREATE_NEW_CONSOLE)


def matar_puerto(puerto):
    _, salida = correr(["netstat", "-ano", "-p", "TCP"])
    for linea in salida.splitlines():
        partes = linea.split()
        if len(partes) == 5 and partes[1].endswith(f":{puerto}") and partes[3] == "LISTENING":
            correr(["taskkill", "/PID", partes[4], "/T", "/F"])


def maven(directorio):
    war = list((directorio / "target").glob("*.war"))
    if war:
        return war[0]
    codigo, salida = correr([shutil.which("mvn") or "mvn", "-q", "-B", "package", "-DskipTests"], timeout=600, cwd=directorio)
    if codigo != 0:
        raise RuntimeError("Maven: " + salida[-300:])
    return next((directorio / "target").glob("*.war"))


# ------------------------------------------------------------------ Payara (TG.2.1 y TG.2.3)
def asadmin(*args, env=None):
    return correr([PAYARA / "bin" / "asadmin.bat", *args], timeout=400, env=env)


def entorno_mysql():
    archivo = Path.home() / ".aws" / "rds-arqg2-eurekabank-rest.txt"
    datos = dict(l.split("=", 1) for l in archivo.read_text(encoding="utf-8-sig").splitlines() if "=" in l)
    host = f"arqg2-mysql.c03ae0mmmpir.{REGION}.rds.amazonaws.com"
    return {**os.environ, "DB_USER": datos["USUARIO"], "DB_PASSWORD": datos["PASSWORD"],
            "DB_URL": f"jdbc:mysql://{host}:3306/eurekabank?sslMode=REQUIRED&fallbackToSystemKeyStore=false&serverTimezone=America/Guayaquil"}


def iniciar_java(tg):
    if not abierto(int(ADMIN)):
        # dominio nuevo cada vez: evita despliegues viejos atascados
        asadmin("delete-domain", DOMINIO)
        asadmin("create-domain", "--user", "admin", "--nopassword=true", "--portbase", "9100", DOMINIO)
        codigo, salida = asadmin("start-domain", DOMINIO, env=entorno_mysql())
        if codigo != 0:
            raise RuntimeError("Payara: " + salida[-300:])
    _, desplegadas = asadmin("--port", ADMIN, "list-applications")
    for parte in ("SERVIDOR", "CLIWEB"):
        war = maven(proyecto(f"TG.{tg}.", parte))
        if war.stem not in desplegadas:
            codigo, salida = asadmin("--port", ADMIN, "deploy", "--name", war.stem, "--contextroot", war.stem, war)
            if codigo != 0:
                raise RuntimeError("Despliegue: " + salida[-300:])


# ------------------------------------------------------------------ acciones
def servidor(tg, _):
    t = TRABAJOS[tg]
    if t["java"]:
        iniciar_java(tg)
        return f"TG.{tg}: servidor y web desplegados en Payara."
    if not abierto(t["puerto"]):
        oculto(["dotnet", "run", "--no-launch-profile", "--urls", f"http://0.0.0.0:{t['puerto']}"],
               carpeta_servidor(tg),
               os.environ.copy(), f"servidor_{tg}")
    return f"TG.{tg}: servidor arrancando en el puerto {t['puerto']} (tarda unos segundos)."


def web(tg, _):
    t = TRABAJOS[tg]
    if t["java"]:
        iniciar_java(tg)
    else:
        if not abierto(t["puerto_web"]):
            oculto(["dotnet", "run", "--no-launch-profile", "--urls", f"http://0.0.0.0:{t['puerto_web']}"],
                   proyecto(f"TG.{tg}.", "CLIWEB"), {**os.environ, "UrlServidor": t["url"]}, f"web_{tg}")
        for _i in range(60):
            if abierto(t["puerto_web"]):
                break
            threading.Event().wait(1)
    webbrowser.open(t["web"])
    return f"TG.{tg}: web abierta en {t['web']}"


def consola(tg, _):
    t = TRABAJOS[tg]
    d = proyecto(f"TG.{tg}.", "CLICON")
    if t["java"]:
        jar = d / "target" / (d.name + ".jar")
        ventana(["cmd", "/k", f"chcp 65001 >nul && {'' if jar.exists() else 'mvn -q -B package -DskipTests && '}java -jar target\\{d.name}.jar {t['url']}"], d)
    else:
        ventana(["cmd", "/k", f"chcp 65001 >nul && dotnet run -- {t['url']}"], d)
    return f"TG.{tg}: consola abierta (usuario MONSTER / Monster9)."


def escritorio(tg, _):
    t = TRABAJOS[tg]
    d = proyecto(f"TG.{tg}.", "CLIESC")
    if t["java"]:
        jar = d / "target" / (d.name + ".jar")
        oculto(["cmd", "/c", f"chcp 65001 >nul && {'' if jar.exists() else 'mvn -q -B package -DskipTests && '}java -jar target\\{d.name}.jar"], d, os.environ.copy(), f"escritorio_{tg}")
    else:
        oculto(["dotnet", "run"], d, os.environ.copy(), f"escritorio_{tg}")
    return f"TG.{tg}: escritorio abriendose. Servidor: {t['url']}"


def detener(tg, _):
    t = TRABAJOS[tg]
    if t["java"]:
        for parte in ("SERVIDOR", "CLIWEB"):
            asadmin("--port", ADMIN, "undeploy", maven(proyecto(f"TG.{tg}.", parte)).stem)
    else:
        matar_puerto(t["puerto"])
        matar_puerto(t["puerto_web"])
    return f"TG.{tg}: detenido."


def encender(nombre, _):
    instancia, puerto = BASES[nombre]
    estado = estado_bases().get(nombre)
    if estado == "stopped":
        aws("rds", "start-db-instance", "--db-instance-identifier", instancia)
    permitir(ip_publica(), "mi-equipo", [puerto])
    return f"{instancia}: encendiendo (puede tardar hasta 10 minutos). Su IP quedo autorizada."


def apagar(nombre, _):
    instancia, _p = BASES[nombre]
    estado_actual = estado_bases().get(nombre)
    if estado_actual == "available":
        aws("rds", "stop-db-instance", "--db-instance-identifier", instancia)
    elif estado_actual not in ("stopped", "stopping"):
        return f"{instancia} esta en '{estado_actual}': todavia NO se puede apagar. Intente cuando este en verde."
    return f"{instancia}: apagando."


def reglas():
    datos = json.loads(aws("ec2", "describe-security-groups", "--group-ids", GRUPO, "--query", "SecurityGroups[0].IpPermissions", "--output", "json"))
    return [{"puerto": r.get("FromPort"), "ip": x["CidrIp"], "nota": x.get("Description", "")} for r in datos for x in r.get("IpRanges", [])]


def validar_ip(texto):
    ip = ipaddress.ip_address(str(texto).strip())          # solo una direccion, nunca un rango
    if ip.version != 4 or not ip.is_global:
        raise ValueError("Se necesita la IP PUBLICA del companero (la que muestra checkip.amazonaws.com), no una 192.168.x o 10.x")
    return str(ip)


def permitir(ip, nota, puertos=(3306, 1433)):
    existentes = {(r["puerto"], r["ip"]) for r in reglas()}
    for p in puertos:
        if (p, ip + "/32") not in existentes:
            aws("ec2", "authorize-security-group-ingress", "--group-id", GRUPO, "--ip-permissions",
                f"IpProtocol=tcp,FromPort={p},ToPort={p},IpRanges=[{{CidrIp={ip}/32,Description={nota}}}]")


def agregar_ip(_, datos):
    ip = validar_ip(datos.get("ip", ""))
    nombre = "".join(c for c in datos.get("nombre", "companero") if c.isascii() and c.isalnum())[:20] or "companero"
    permitir(ip, "panel-" + nombre)
    return f"{ip} autorizada para MySQL y SQL Server ({nombre})."


def quitar_ips(_, __):
    quitadas = 0
    for r in reglas():
        if r["nota"].startswith("panel-") or r["nota"] == "mi-equipo":
            aws("ec2", "revoke-security-group-ingress", "--group-id", GRUPO, "--protocol", "tcp", "--port", str(r["puerto"]), "--cidr", r["ip"])
            quitadas += 1
    return f"{quitadas} reglas creadas por el panel eliminadas."


def apagar_todo(_, __):
    for tg, t in TRABAJOS.items():
        if not t["java"]:
            matar_puerto(t["puerto"])
            matar_puerto(t["puerto_web"])
    if abierto(int(ADMIN)):
        asadmin("stop-domain", DOMINIO)
    for nombre in BASES:              # una base que no se deja apagar no debe frenar lo demas
        try:
            apagar(nombre, None)
        except RuntimeError:
            pass
    quitar_ips(None, None)
    pendientes = [f"{BASES[n][0]} ({e})" for n, e in estado_bases().items() if e not in ("stopped", "stopping")]
    if pendientes:
        return "OJO, siguen ENCENDIDAS: " + ", ".join(pendientes) + ". Espere a que esten en verde y pulse Apagar."
    return "Todo detenido: servidores, bases en AWS y reglas de IP del panel."


def levantar_todo(_, __):
    for nombre in BASES:
        encender(nombre, None)
    if any(e != "available" for e in estado_bases().values()):
        return "Bases encendiendo. Cuando las dos esten en verde, pulse otra vez 'Levantar todo'."
    for tg in TRABAJOS:
        web(tg, None) if tg in ("2.1", "2.3") else (servidor(tg, None), web(tg, None))
    return "Los 4 servidores y sus webs estan arriba."


def estado_bases():
    salida = json.loads(aws("rds", "describe-db-instances", "--query", "DBInstances[].[DBInstanceIdentifier,DBInstanceStatus]", "--output", "json"))
    por_id = dict(salida)
    return {n: por_id.get(i, "no existe") for n, (i, _p) in BASES.items()}


def estado():
    desplegadas = asadmin("--port", ADMIN, "list-applications")[1] if abierto(int(ADMIN)) else ""
    trabajos = []
    for tg, t in TRABAJOS.items():
        if t["java"]:
            marca = "SOAP_NUBE" if tg == "2.1" else "RESTFUL"
            arriba = f"WS_EurekaBank_JAVA_{marca}" in desplegadas
            web_arriba = f"CLIWEB_EurekaBank_JAVA_{marca}" in desplegadas
        else:
            arriba, web_arriba = abierto(t["puerto"]), abierto(t["puerto_web"])
        trabajos.append({"tg": tg, "nombre": t["nombre"], "base": t["base"], "servidor": arriba, "web": web_arriba,
                         "red": t["url"].replace("localhost", ip_local()), "webRed": t["web"].replace("localhost", ip_local())})
    try:
        bases, lista, error = estado_bases(), reglas(), ""
    except Exception as e:
        bases, lista, error = {}, [], str(e)
    try:
        publica = ip_publica()
    except OSError:
        publica = "sin conexion"
    return {"trabajos": trabajos, "bases": bases, "reglas": lista, "ipLocal": ip_local(), "ipPublica": publica, "error": error}


ACCIONES = {"servidor": servidor, "web": web, "consola": consola, "escritorio": escritorio, "detener": detener,
            "encender": encender, "apagar": apagar, "agregar_ip": agregar_ip, "quitar_ips": quitar_ips,
            "apagar_todo": apagar_todo, "levantar_todo": levantar_todo}


class Peticiones(BaseHTTPRequestHandler):
    def log_message(self, *args):
        pass

    def responder(self, codigo, cuerpo, tipo="application/json"):
        datos = cuerpo.encode() if isinstance(cuerpo, str) else json.dumps(cuerpo).encode()
        self.send_response(codigo)
        self.send_header("Content-Type", tipo + "; charset=utf-8")
        self.send_header("Content-Length", str(len(datos)))
        self.end_headers()
        self.wfile.write(datos)

    def permitido(self):
        return self.headers.get("Host") in (f"127.0.0.1:{PUERTO}", f"localhost:{PUERTO}")

    def do_GET(self):
        if not self.permitido():
            return self.responder(403, {"mensaje": "Host no permitido"})
        if self.path == "/":
            pagina = (Path(__file__).parent / "panel.html").read_text(encoding="utf-8").replace("__TOKEN__", TOKEN)
            return self.responder(200, pagina, "text/html")
        if self.path == "/estado" and self.headers.get("X-Panel") == TOKEN:
            return self.responder(200, estado())
        self.responder(404, {"mensaje": "No existe"})

    def do_POST(self):
        if not self.permitido() or self.headers.get("X-Panel") != TOKEN:
            return self.responder(403, {"mensaje": "Pagina vencida: recargue el panel"})
        try:
            datos = json.loads(self.rfile.read(int(self.headers.get("Content-Length", 0))) or b"{}")
            accion = ACCIONES[datos["accion"]]
            self.responder(200, {"mensaje": accion(datos.get("objetivo"), datos)})
        except Exception as e:
            self.responder(500, {"mensaje": f"No se pudo: {e}"})


if __name__ == "__main__":
    url = f"http://127.0.0.1:{PUERTO}/"
    try:
        servidor_http = ThreadingHTTPServer(("127.0.0.1", PUERTO), Peticiones)
    except OSError:
        webbrowser.open(url)
        raise SystemExit("El panel ya esta abierto.")
    print("Panel Unidad 2 en", url, "- cierre esta ventana para salir.")
    threading.Timer(0.5, webbrowser.open, [url]).start()
    servidor_http.serve_forever()
