"""Pruebas funcionales de la API REST de EurekaBank (TG.1.4) contra el servidor en ejecucion.
Uso: python pruebas_api.py [url_base] [resultados.json]
Usuario de prueba: MONSTER / Monster9. Las operaciones de dinero usan importes pequenos."""
import json, sys, time, urllib.request, urllib.error, uuid

BASE = (sys.argv[1] if len(sys.argv) > 1 else "http://localhost:5080/api/eurekabank").rstrip("/")
SALIDA = sys.argv[2] if len(sys.argv) > 2 else "resultados_api.json"
BASICO = len(sys.argv) > 3 and sys.argv[3] == "basico"   # solo operaciones bancarias (servidor Java del TG.1.3)
QR_ANDES = "a3f15d8e-9a21-4e72-8d51-3c7f6b2a91d0"   # comercio que cobra en dolares
QR_MONSTER = "7c2e9b40-5d13-4f8a-9e6b-1a2b3c4d5e6f"  # comercio que cobra en soles
resultados, token = [], ""


def llamar(metodo, ruta, cuerpo=None, con_token=True):
    req = urllib.request.Request(BASE + ruta, method=metodo)
    if cuerpo is not None:
        req.data = json.dumps(cuerpo).encode()
        req.add_header("Content-Type", "application/json")
    if con_token == "inventado":
        req.add_header("Authorization", "Bearer token-que-no-existe")
    elif con_token and token:
        req.add_header("Authorization", "Bearer " + token)
    try:
        with urllib.request.urlopen(req, timeout=90) as r:
            crudo = r.read()
            tipo = r.headers.get("Content-Type", "")
            return r.status, (json.loads(crudo) if "json" in tipo else {"bytes": len(crudo), "tipo": tipo})
    except urllib.error.HTTPError as e:
        try:
            return e.code, json.loads(e.read())
        except Exception:
            return e.code, {}


def caso(nombre, esperado_http, esperado_codigo, metodo, ruta, cuerpo=None, con_token=True, resumen=None):
    t0 = time.time()
    http, j = llamar(metodo, ruta, cuerpo, con_token)
    codigo = j.get("codigo", "")
    ok = http == esperado_http and (esperado_codigo is None or codigo == esperado_codigo or j.get("estado") == esperado_codigo)
    resultados.append({"caso": nombre, "peticion": f"{metodo} {ruta}", "esperado": f"{esperado_http}" + (f" {esperado_codigo}" if esperado_codigo else ""),
                       "obtenido": f"{http} {codigo or j.get('tipo','')}".strip(), "mensaje": (resumen(j) if resumen else j.get("mensaje", ""))[:110], "ok": ok,
                       "ms": int((time.time() - t0) * 1000)})
    return http, j


# ---- seguridad
caso("Login con credenciales correctas", 200, "200", "POST", "/login", {"usuario": "MONSTER", "clave": "Monster9"}, False)
_, j = llamar("POST", "/login", {"usuario": "MONSTER", "clave": "Monster9"}, False)
token = j.get("token", "")
caso("Login con clave incorrecta", 401, "AUTH-003", "POST", "/login", {"usuario": "MONSTER", "clave": "mala"}, False)
caso("Consulta sin token", 401, "AUTH-001", "GET", "/cuentas", None, False)
caso("Consulta con token inventado", 401, "AUTH-001", "GET", "/cuentas", None, "inventado")
# ---- operaciones bancarias
caso("Listar cuentas", 200, "200", "GET", "/cuentas", resumen=lambda j: f"{len(j.get('cuentas', []))} cuentas")
caso("Movimientos de una cuenta", 200, "200", "GET", "/cuentas/00100001/movimientos", resumen=lambda j: f"{len(j.get('movimientos', []))} movimientos, saldo {j.get('saldo')}")
caso("Movimientos de cuenta inexistente", 404, "CTA-001", "GET", "/cuentas/99999999/movimientos")
caso("Deposito de 10", 200, "200", "POST", "/depositos", {"cuenta": "00100001", "importe": 10}, resumen=lambda j: f"saldo {j.get('saldo')}")
caso("Retiro con clave incorrecta", 401, "CTA-003", "POST", "/retiros", {"cuenta": "00100001", "clave": "000000", "importe": 5})
caso("Retiro con saldo insuficiente", 409, "CTA-004", "POST", "/retiros", {"cuenta": "00100001", "clave": "123456", "importe": 99999})
caso("Retiro de 5", 200, "200", "POST", "/retiros", {"cuenta": "00100001", "clave": "123456", "importe": 5}, resumen=lambda j: f"saldo {j.get('saldo')}")
caso("Transferencia entre monedas distintas", 409, "CTA-005", "POST", "/transferencias", {"cuentaOrigen": "00100001", "claveOrigen": "123456", "cuentaDestino": "00100002", "importe": 3})
caso("Transferencia de 3", 200, "200", "POST", "/transferencias", {"cuentaOrigen": "00100001", "claveOrigen": "123456", "cuentaDestino": "00200001", "importe": 3}, resumen=lambda j: f"saldo origen {j.get('saldo')}")
def mashup():
    # ---- conversion
    caso("Monedas disponibles", 200, "200", "GET", "/conversion/monedas", resumen=lambda j: ", ".join(j.get("monedas", [])))
    caso("Tasa USD a PEN", 200, "200", "GET", "/conversion/tasa?de=USD&a=PEN", resumen=lambda j: f"1 USD = {j.get('tasa')} PEN ({j.get('fecha')})")
    caso("Convertir 100 USD a EUR", 200, "200", "POST", "/conversion", {"de": "USD", "a": "EUR", "monto": 100}, resumen=lambda j: f"100 USD = {j.get('resultado')} EUR")
    caso("Convertir el saldo de una cuenta", 200, "200", "GET", "/cuentas/00100002/conversion?a=PEN", resumen=lambda j: f"{j.get('monto')} USD = {j.get('resultado')} PEN")
    caso("Moneda no soportada", 400, "DATA-001", "GET", "/conversion/tasa?de=XXX&a=PEN")
    caso("Monto negativo", 400, "DATA-001", "POST", "/conversion", {"de": "USD", "a": "EUR", "monto": -5})
    # ---- QR y pagos
    caso("Listar comercios", 200, "200", "GET", "/comercios", resumen=lambda j: ", ".join(c["nombre"] for c in j.get("comercios", [])))
    caso("Identificar comercio por QR", 200, "200", "GET", f"/qr/{QR_ANDES}", resumen=lambda j: j.get("comercio", {}).get("nombre", ""))
    caso("Imagen PNG del QR", 200, None, "GET", f"/qr/{QR_ANDES}/imagen", resumen=lambda j: f"{j.get('bytes')} bytes {j.get('tipo')}")
    caso("QR mal formado", 400, "QR-002", "GET", "/qr/abc")
    caso("QR inexistente", 404, "QR-001", "GET", "/qr/11111111-1111-1111-1111-111111111111")
    clave = "prueba-" + uuid.uuid4().hex[:12]
    pago = {"codigo": "EUREKABANK|PAY|" + QR_ANDES, "cuentaOrigen": "00100002", "claveOrigen": "123456", "importe": 25.5, "claveIdempotencia": clave}
    _, jp = caso("Pago con QR de 25.50 (dolares)", 200, "200", "POST", "/pagos/qr", pago, resumen=lambda j: f"{j.get('pago', {}).get('referencia')} saldo {j.get('saldo')}")
    caso("Reenvio con la misma clave (idempotencia)", 200, "200", "POST", "/pagos/qr", pago, resumen=lambda j: f"repetido={j.get('repetido')} {j.get('pago', {}).get('referencia')}")
    caso("Pago a comercio en otra moneda", 409, "CTA-005", "POST", "/pagos/qr", {**pago, "cuentaOrigen": "00100001", "claveIdempotencia": clave + "a"})
    caso("Pago con clave de cuenta incorrecta", 401, "CTA-003", "POST", "/pagos/qr", {**pago, "claveOrigen": "000000", "claveIdempotencia": clave + "b"})
    caso("Pago con saldo insuficiente", 409, "CTA-004", "POST", "/pagos/qr", {**pago, "importe": 9000, "claveIdempotencia": clave + "c"})
    caso("Pago con importe cero", 400, "DATA-001", "POST", "/pagos/qr", {**pago, "importe": 0, "claveIdempotencia": clave + "d"})
    caso("Historial de pagos de una cuenta", 200, "200", "GET", "/pagos?cuenta=00100002", resumen=lambda j: f"{len(j.get('pagos', []))} pago(s)")
    ref = (jp.get("pago") or {}).get("referencia", "PQR-0")
    caso("Comprobante por referencia", 200, "200", "GET", f"/pagos/{ref}", resumen=lambda j: f"{j.get('pago', {}).get('comercio')} {j.get('pago', {}).get('importe')}")
    caso("Comprobante inexistente", 404, "QR-003", "GET", "/pagos/PQR-0")
    # ---- agencias y rutas
    caso("Listar agencias activas", 200, "200", "GET", "/agencias", resumen=lambda j: f"{len(j.get('agencias', []))} agencias: " + ", ".join(a['codigo'] for a in j.get('agencias', [])))
    caso("Rutas hasta la agencia AGE001", 200, "200", "GET", "/agencias/AGE001/rutas?latitud=-0.2105&longitud=-78.4912",
         resumen=lambda j: f"{len(j.get('rutas', []))} rutas; mas rapida: " + str([r['numero'] for r in j.get('rutas', []) if r['masRapida']]) + ", mas corta: " + str([r['numero'] for r in j.get('rutas', []) if r['masCorta']]))
    caso("Rutas a una agencia inactiva", 404, "AGE-001", "GET", "/agencias/AGE006/rutas?latitud=-0.2&longitud=-78.4")
    caso("Coordenadas de origen invalidas", 400, "DATA-001", "GET", "/agencias/AGE001/rutas?latitud=200&longitud=0")



if not BASICO:
    mashup()

ok = sum(1 for r in resultados if r["ok"])
json.dump({"base": BASE, "total": len(resultados), "correctas": ok, "resultados": resultados}, open(SALIDA, "w", encoding="utf-8"), ensure_ascii=False, indent=1)
for r in resultados:
    print(("OK  " if r["ok"] else "FALLA"), r["caso"], "->", r["obtenido"], "|", r["mensaje"])
print(f"\n{ok}/{len(resultados)} pruebas correctas")
sys.exit(0 if ok == len(resultados) else 1)
