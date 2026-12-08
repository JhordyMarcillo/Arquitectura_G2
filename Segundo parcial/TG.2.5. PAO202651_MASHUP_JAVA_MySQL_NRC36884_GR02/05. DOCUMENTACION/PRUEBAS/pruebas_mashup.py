"""Pruebas funcionales del Mashup EurekaBank (matrices de la guia) contra Payara + RDS.
Requiere la base recien cargada (crear_bdd_nube.ps1 -Recrear). Guarda resultados en pruebas_mashup.json"""
import json, os, re, subprocess, sys, time, urllib.parse
sys.path.insert(0, os.path.dirname(__file__))
from cliente_mashup import Navegador, texto, BASE

PROP = os.path.expanduser(r"~\.eurekabank\mashup.properties")
MYSQL = r"C:\Program Files\MySQL\MySQL Workbench 8.0 CE\mysql.exe"
HOST = "gpcaceres-mysql.clkk8o82un0n.us-east-2.rds.amazonaws.com"
CLAVE_ADMIN = [l.split("=", 1)[1].strip() for l in open(os.path.expanduser(r"~\.aws\rds-gpcaceres-credenciales.txt")) if l.strip().upper().startswith("PASSWORD")][0]
TOKENS = {"valido": "2d4659ba-0c3e-45e0-b9f5-beedaf72d656", "expirado": "04fb8171-89f5-4a61-873e-43de59b655c6",
          "inactivo": "94e0ab40-0da8-476a-a6f8-3f18aaa6dd97", "comercio_inactivo": "c7555a76-f525-4085-83c3-8ef3c9065e1e",
          "rollback": "2ae4aefc-9792-4398-b470-e872a25a99c7", "inexistente": "11111111-2222-4333-8444-555555555555"}
resultados = []


def sql(consulta):
    env = dict(os.environ, MYSQL_PWD=CLAVE_ADMIN)
    r = subprocess.run([MYSQL, "-h", HOST, "-u", "admin", "--ssl-mode=REQUIRED", "--default-character-set=utf8mb4", "-N", "-B",
                        "eurekabank_db", "-e", consulta], capture_output=True, env=env)
    return r.stdout.decode("utf-8").replace(chr(13), "").strip()


def saldo(numero):
    return sql(f"SELECT saldo FROM cuentas WHERE numero_cuenta='{numero}'")


def registrar(codigo, escenario, esperado, obtenido, ok):
    resultados.append({"codigo": codigo, "escenario": escenario, "esperado": esperado, "obtenido": obtenido, "ok": bool(ok)})
    print(("OK  " if ok else "FALLA ") + f"{codigo:7} {escenario:45} -> {obtenido}")


def alerta(html):
    m = re.search(r'class="alerta alerta-(\w+)"[^>]*>(.*?)</div>', html, re.S)
    return (m.group(1), texto(m.group(2))) if m else (None, "")


def fx_url(valor):
    lineas = [l for l in open(PROP, encoding="ascii").read().splitlines() if not l.startswith("fx.url")]
    if valor:
        lineas.append("fx.url=" + valor.replace(":", "\\:"))
    open(PROP, "w", encoding="ascii").write("\n".join(lineas) + "\n")
    time.sleep(1.2)


# ---------------------------------------------------------------- conexion y autenticacion
n = Navegador()
c, _, h = n.pedir("/dashboard", seguir=False)
registrar("SEG01", "Panel sin iniciar sesión", "Redirige al login", f"HTTP {c} -> {_.get('Location', '')[-6:]}", c == 302 and "/login" in _.get("Location", ""))
c, _, h = n.login("gcaceres", "clave-equivocada")
registrar("SEG02", "Clave incorrecta", "Mensaje genérico", texto(re.search(r'alerta-error[^>]*>(.*?)</div>', h, re.S).group(1)), "incorrectos" in h)
c, _, h = n.login("gcaceres", "Eureka2026!")
t = texto(h)
registrar("BD01", "Conectar con MySQL en AWS y consultar clientes", "Se recupera el cliente", "Hola, Germán" if "Hola, Germán" in t else t[:60], "Hola, Germán" in t)
c, _, h = n.pedir("/cuentas")
registrar("BD02", "Consultar cuentas", "4 cuentas del cliente", f"{h.count('class=\"tarjeta cuenta')} cuentas", h.count('class="tarjeta cuenta') == 4)

# ---------------------------------------------------------------- operaciones bancarias (cuenta 22000010001, id 1)
registrar("CP01", "Consultar saldo", "USD 2.500", saldo("22000010001"), saldo("22000010001") == "2500.00")
casos = [("CP02", "Depositar USD 500", 1, "DEPOSITO", "500", "USD 3.000", "3000.00"),
         ("CP03", "Retirar USD 300", 1, "RETIRO", "300", "USD 2.700", "2700.00"),
         ("CP04", "Retirar más del saldo (USD 5.000)", 1, "RETIRO", "5000", "Operación rechazada", "2700.00"),
         ("CP05", "Depositar valor negativo (-100)", 1, "DEPOSITO", "-100", "Operación rechazada", "2700.00"),
         ("CP06", "Retirar valor cero", 1, "RETIRO", "0", "Operación rechazada", "2700.00"),
         ("CP07", "Operar cuenta inexistente", 999, "DEPOSITO", "10", "Operación rechazada", None),
         ("CP08", "Operar cuenta inactiva", 4, "DEPOSITO", "10", "Operación rechazada", None)]
for codigo, nombre, idc, tipo, valor, esperado, saldo_esperado in casos:
    c, _, h = n.post("/movimientos", {"idCuenta": idc, "tipo": tipo, "valor": valor})
    tipo_alerta, msg = alerta(h)
    actual = saldo("22000010001")
    ok = (tipo_alerta == "exito") if saldo_esperado and "rechazada" not in esperado else (tipo_alerta == "error")
    if saldo_esperado:
        ok = ok and actual == saldo_esperado
    registrar(codigo, nombre, esperado, msg + (f" (saldo {actual})" if saldo_esperado else ""), ok)
c, _, h = n.post("/movimientos", {"idCuenta": 5, "tipo": "RETIRO", "valor": "10"}, seguir=False)
registrar("SEG03", "Retirar de la cuenta de otro cliente", "HTTP 403", f"HTTP {c}", c == 403)
c, _, h = n.pedir("/movimientos?idCuenta=1")
registrar("RF10", "Historial de la cuenta", "Apertura, depósito y retiro", f"{h.count('<tr>') - 1} movimientos", h.count("<tr>") - 1 == 3)
c, _, h = n.post("/movimientos", {"idCuenta": 1, "tipo": "RETIRO", "valor": "1"}, csrf=False, seguir=False)
registrar("SEG04", "POST sin token CSRF", "HTTP 403", f"HTTP {c}", c == 403)

# ---------------------------------------------------------------- servicio REST externo
def convertir(importe, o, d):
    c, _, h = n.post("/conversion", {"importe": importe, "origen": o, "destino": d})
    m = re.search(r'class="importe-grande">(.*?)</p>', h)
    e = re.search(r'alerta-error" role="alert">(.*?)</div>', h, re.S)
    tasa = re.search(r"<dt>Tasa</dt><dd>(.*?)</dd>", h)
    fecha = re.search(r"<dt>Fecha de referencia</dt><dd>(.*?)</dd>", h)
    return (texto(m.group(1)) if m else None, texto(e.group(1)) if e else None,
            texto(tasa.group(1)) if tasa else None, fecha.group(1) if fecha else None)

r, e, tasa, f = convertir("1", "USD", "EUR"); registrar("API01", "Consultar USD a EUR", "Obtener tasa", tasa, tasa and "EUR" in tasa)
r, e, tasa, f = convertir("1", "EUR", "USD"); registrar("API02", "Consultar EUR a USD", "Obtener tasa", tasa, tasa and "USD" in tasa)
r, e, tasa, f = convertir("100", "USD", "EUR"); registrar("API03", "Convertir USD 100 a EUR", "Importe convertido", f"{r} ({tasa}, {f})", r and r.startswith("EUR"))
r, e, tasa, f = convertir("100", "USD", "XYZ"); registrar("API04", "Moneda no admitida (XYZ)", "Error controlado", e, e and "no está admitida" in e)
fx_url("http://127.0.0.1:9/v2")
r, e, tasa, f = convertir("100", "USD", "CHF"); registrar("API05", "API no disponible", "Informa que no está disponible", e, e and "no está disponible" in e)
c, _, h = n.pedir("/dashboard?moneda=JPY"); t = texto(h)
registrar("INT03", "MySQL + API no disponible", "Saldo y aviso", "USD 2.700,00 + 'No fue posible obtener la tasa'" if "No fue posible obtener la tasa" in t and "2.700,00" in t else t[:80],
          "No fue posible obtener la tasa" in t and "2.700,00" in t)
fx_url(None)
r, e, tasa, f = convertir("100", "USD", "USD"); registrar("API06", "Monedas iguales", "Importe original", r, r == "USD 100,00")
c, _, h = n.pedir("/dashboard?moneda=EUR"); t = texto(h)
fila = re.search(r"22000010001 AHORROS ACTIVA USD 2\.700,00 ([\d,]+) EUR ([\d\.,]+) (\d\d/\d\d/\d{4})", t)
registrar("INT01", "MySQL + Frankfurter: saldo y tasa", "Saldo y tasa", f"USD 2.700,00 · tasa {fila.group(1)}" if fila else t[:80], bool(fila))
registrar("INT02", "Saldo convertido", "Saldo equivalente", f"EUR {fila.group(2)}" if fila else "-", bool(fila))
registrar("INT04", "Fecha de referencia de la tasa", "Fecha mostrada", fila.group(3) if fila else "-", bool(fila))

# ---------------------------------------------------------------- pagos QR
def identificar(token):
    c, cab, h = n.pedir("/pago/qr?token=" + token)
    return c, h

def pagar(token, idCuenta, importe):
    c, h = identificar(token)
    clave = re.search(r'name="claveIdempotencia" value="([^"]+)"', h)
    if not clave:
        return None, h, None
    datos = {"token": token, "claveIdempotencia": clave.group(1), "idCuenta": idCuenta, "importe": importe}
    c, cab, h = n.post("/pago/confirmar", datos)
    return c, h, datos

c, h = identificar(TOKENS["valido"]); registrar("QR01", "QR válido", "Identifica el comercio", "Supermercado Los Andes" if "Supermercado Los Andes" in h else alerta(h)[1], "Supermercado Los Andes" in h)
for codigo, nombre, clave in [("QR02", "QR inexistente", "inexistente"), ("QR03", "QR inactivo", "inactivo"), ("QR04", "QR expirado", "expirado")]:
    c, h = identificar(TOKENS[clave]); tipo_a, msg = alerta(h); registrar(codigo, nombre, "Rechaza el código", msg, tipo_a == "error")
antes_cli, antes_com = saldo("22000010002"), saldo("99000012345")
c, h, datos = pagar(TOKENS["valido"], 2, "-45.50"); tipo_a, msg = alerta(h)
registrar("QR06", "Importe negativo", "Rechaza el pago", msg, tipo_a == "error" and saldo("22000010002") == antes_cli)
c, h, datos = pagar(TOKENS["valido"], 5, "45.50")
registrar("QR08", "Cuenta ajena", "Rechaza la operación", f"HTTP {c}", c == 403)
c, h, datos = pagar(TOKENS["valido"], 2, "5000"); tipo_a, msg = alerta(h)
registrar("QR10", "Saldo insuficiente", "Rechaza el pago", msg, tipo_a == "error" and "Saldo insuficiente" in msg)
c, h, datos = pagar(TOKENS["valido"], 3, "45.50"); tipo_a, msg = alerta(h)
registrar("QR12", "Monedas diferentes (cuenta en EUR)", "Rechaza el pago", msg, tipo_a == "error" and "monedas" in msg.lower())
c, h = identificar(TOKENS["comercio_inactivo"]); tipo_a, msg = alerta(h)
registrar("QR11", "Comercio inactivo", "Rechaza el pago", msg, tipo_a == "error")
c, h, datos = pagar(TOKENS["valido"], 2, "45.50"); t = texto(h)
ref = re.search(r"EB-[0-9A-F-]+", t)
registrar("QR05", "Importe válido", "Permite continuar", "Confirmación mostrada", datos is not None)
registrar("QR07", "Cuenta propia", "Valida la operación", "Cuenta 22000010002 aceptada", ref is not None)
registrar("QR09", "Saldo suficiente", "Procesa el pago", f"Comprobante {ref.group(0) if ref else '-'}", ref is not None and "CONFIRMADO" in t)
despues_cli, despues_com = saldo("22000010002"), saldo("99000012345")
registrar("QR-INT", "Prueba integral del pago (USD 45,50)", "800,00→754,50 y 1.000,00→1.045,50",
          f"{antes_cli}→{despues_cli} y {antes_com}→{despues_com}", (despues_cli, despues_com) == ("754.50", "1045.50"))
c, cab, h = n.post("/pago/confirmar", datos); tipo_a, msg = alerta(h)
pagos = sql("SELECT COUNT(*) FROM pagos")
registrar("QR13", "Repetir la misma solicitud", "Evita duplicar el pago", f"{msg} · pagos en BD: {pagos} · saldo {saldo('22000010002')}",
          pagos == "1" and saldo("22000010002") == "754.50")
antes = saldo("22000010001")
c, h, d2 = pagar(TOKENS["rollback"], 1, "45.50"); tipo_a, msg = alerta(h)
registrar("QR14", "Error durante el crédito", "Revierte también el débito", f"{msg} · saldo {antes}→{saldo('22000010001')}",
          tipo_a == "error" and saldo("22000010001") == antes and sql("SELECT COUNT(*) FROM pagos") == "1")
c, _, h = n.pedir("/pago/historial")
registrar("QR15", "Consultar historial", "Muestra los pagos", f"{h.count('Supermercado Los Andes')} pago(s)", ref and ref.group(0) in h)
otro = Navegador(); otro.login("dcepeda", "Eureka2026!")
c, _, h = otro.pedir("/pago/comprobante?referencia=" + urllib.parse.quote(ref.group(0)), seguir=False)
registrar("QR16", "Consultar comprobante ajeno", "Deniega el acceso", f"HTTP {c}", c == 403)

# ---------------------------------------------------------------- consistencia en MySQL
mov = sql("SELECT tipo, valor, saldo_resultante FROM movimientos WHERE tipo IN ('PAGO_QR_SALIDA','PAGO_QR_ENTRADA') ORDER BY id_movimiento")
registrar("ACID", "Un débito y un crédito por el mismo importe", "2 movimientos de 45,50", mov.replace("\n", " | ").replace("\t", " "),
          sorted(l.split("\t")[:2] for l in mov.splitlines()) == [["PAGO_QR_ENTRADA", "45.50"], ["PAGO_QR_SALIDA", "45.50"]])

# ---------------------------------------------------------------- administrador y seguridad
c, _, h = n.pedir("/admin/establecimientos", seguir=False); registrar("SEG05", "Cliente entra al módulo de administración", "HTTP 403", f"HTTP {c}", c == 403)
c, _, h = n.pedir("/qr/imagen?id=1", seguir=False); registrar("SEG06", "Cliente pide la imagen QR", "HTTP 403", f"HTTP {c}", c == 403)
adm = Navegador(); c, _, h = adm.login("admin", "Admin2026!")
registrar("ADM01", "Inicio de sesión del administrador", "Módulo de establecimientos", "Establecimientos y códigos QR" if "Establecimientos y códigos QR" in h else "-", "Establecimientos y códigos QR" in h)
c, _, h = adm.post("/admin/establecimientos", {"accion": "registrar", "nombre": "Panadería La Espiga", "ruc": "1799999999004",
                                               "direccion": "Av. Luis Cordero y Calle 8, Sangolquí", "telefono": "022345681",
                                               "correo": "pagos@laespiga.example", "numeroCuenta": "99000042345"})
registrar("RF11", "Registrar establecimiento", "Comercio registrado", alerta(h)[1], alerta(h)[0] == "exito")
c, _, h = adm.post("/admin/establecimientos", {"accion": "registrar", "nombre": "Duplicado", "ruc": "1799999999004", "numeroCuenta": "99000042345"})
registrar("RF11b", "Registrar RUC repetido", "Rechazado", alerta(h)[1], alerta(h)[0] == "error")
id_espiga = sql("SELECT id_establecimiento FROM establecimientos WHERE ruc='1799999999004'")
c, _, h = adm.post("/admin/establecimientos", {"accion": "generarQR", "idEstablecimiento": id_espiga, "diasVigencia": "30"})
registrar("RF12", "Generar QR del nuevo comercio", "Token UUID guardado", alerta(h)[1], alerta(h)[0] == "exito")
id_qr = sql("SELECT MAX(id_qr) FROM codigos_qr")
c, cab, png = adm.pedir(f"/qr/imagen?id={id_qr}")
registrar("RF12b", "Imagen PNG del QR", "image/png", f"{cab.get('Content-Type')} · {len(png)} bytes", c == 200 and png[:4] == b"\x89PNG")
open(os.path.join(os.path.dirname(__file__), "qr_espiga.png"), "wb").write(png)
bloqueo = Navegador()
for i in range(5):
    bloqueo.login("usuario.inexistente", "x")
c, _, h = bloqueo.login("usuario.inexistente", "x")
registrar("SEG07", "Seis intentos fallidos seguidos", "Bloqueo temporal", alerta(h)[1] or texto(re.search(r'alerta-error[^>]*>(.*?)</div>', h, re.S).group(1)), "Demasiados intentos" in h)

# ---------------------------------------------------------------- agencias (servicio REST)
publico = Navegador()
c, _, h = publico.pedir("/api/agencias"); agencias = json.loads(h)
codigos = [a["codigo"] for a in agencias]
registrar("MAP02", "Consultar agencias", "Agencias activas", f"{len(agencias)} agencias: {', '.join(codigos)}", len(agencias) == 7)
registrar("MAP04", "Agencia inactiva", "No aparece", "AGE008 ausente" if "AGE008" not in codigos else "AGE008 presente", "AGE008" not in codigos)
registrar("MAP12", "Agencia sin coordenadas válidas", "Se excluye", "AGE009 excluida" if "AGE009" not in codigos else "presente", "AGE009" not in codigos)
sql("INSERT INTO agencias (codigo,nombre,direccion,ciudad,provincia,telefono,correo,latitud,longitud,horario,servicios,estado) VALUES "
    "('AGE010','Agencia EurekaBank San Luis','Centro Comercial San Luis Shopping','Sangolquí','Pichincha','022345690','sanluis@eurekabank.example',"
    "-0.3091000,-78.4479000,'Lunes a domingo 10:00-19:00','Cajeros, depósitos, retiros','ACTIVA')")
c, _, h = publico.pedir("/api/agencias"); codigos = [a["codigo"] for a in json.loads(h)]
registrar("MAP03", "Registrar una nueva agencia", "Aparece al consultar", "AGE010 visible" if "AGE010" in codigos else "-", "AGE010" in codigos)
sql("DELETE FROM agencias WHERE codigo='AGE010'")

json.dump(resultados, open(os.path.join(os.path.dirname(__file__), "pruebas_mashup.json"), "w", encoding="utf-8"), ensure_ascii=False, indent=1)
print(f"\n{sum(r['ok'] for r in resultados)}/{len(resultados)} pruebas correctas")
