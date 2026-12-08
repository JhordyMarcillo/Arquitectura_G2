"""Cliente HTTP con sesion para probar EurekaBankMashup (cookies + token CSRF)."""
import http.cookiejar, re, urllib.parse, urllib.request, urllib.error, html
BASE = "http://localhost:8080/EurekaBankMashup"

class NoRedir(urllib.request.HTTPRedirectHandler):
    def redirect_request(self, *a, **k): return None

class Navegador:
    def __init__(self):
        self.jar = http.cookiejar.CookieJar()
        self.op = urllib.request.build_opener(urllib.request.HTTPCookieProcessor(self.jar), NoRedir)
        self.csrf = None
    def pedir(self, ruta, datos=None, seguir=True, metodo=None):
        url = ruta if ruta.startswith("http") else BASE + ruta
        cuerpo = urllib.parse.urlencode(datos).encode() if datos is not None else None
        req = urllib.request.Request(url, data=cuerpo, method=metodo)
        try:
            r = self.op.open(req, timeout=120); codigo, cab, txt = r.status, r.headers, r.read()
        except urllib.error.HTTPError as e:
            codigo, cab, txt = e.code, e.headers, e.read()
        txt = txt.decode("utf-8", "replace") if "image" not in (cab.get("Content-Type") or "") else txt
        if isinstance(txt, str):
            m = re.search(r'name="_csrf" value="([^"]+)"', txt)
            if m: self.csrf = m.group(1)
        if seguir and codigo in (301, 302, 303) and cab.get("Location"):
            return self.pedir(cab["Location"], None, True)
        return codigo, cab, txt
    def post(self, ruta, datos, seguir=True, csrf=True):
        d = dict(datos)
        if csrf: d["_csrf"] = self.csrf
        return self.pedir(ruta, d, seguir)
    def login(self, u, p):
        self.pedir("/login")
        return self.post("/login", {"username": u, "password": p})

def texto(h):
    h = re.sub(r"(?s)<script.*?</script>|<style.*?</style>", " ", h)
    return re.sub(r"\s+", " ", html.unescape(re.sub(r"<[^>]+>", " ", h))).strip()
