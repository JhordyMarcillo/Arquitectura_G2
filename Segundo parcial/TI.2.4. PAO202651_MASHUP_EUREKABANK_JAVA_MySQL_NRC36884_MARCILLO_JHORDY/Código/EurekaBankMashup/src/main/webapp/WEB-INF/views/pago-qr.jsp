<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Pagar con QR · EurekaBank</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilos.css">
    <script src="https://unpkg.com/html5-qrcode@2.3.8/html5-qrcode.min.js"></script>
</head>
<body>
<jsp:include page="_cabecera.jsp"><jsp:param name="menu" value="qr"/></jsp:include>
<main class="contenido">
    <h1>Pagar mediante código QR</h1>
    <p class="sub">Escanee el código del establecimiento con la cámara o escríbalo. El código solo identifica al comercio: el pago se autoriza en el siguiente paso.</p>

    <c:if test="${not empty error}"><div class="aviso aviso-error"><c:out value="${error}"/></div></c:if>

    <div class="dos-columnas">
        <section class="tarjeta">
            <h2>1. Escanear con la cámara</h2>
            <div id="lector" class="lector-qr"></div>
            <div class="botones">
                <button type="button" class="boton" id="btnIniciar">Activar cámara</button>
                <button type="button" class="boton boton-secundario" id="btnDetener" disabled>Detener</button>
            </div>
            <p class="apagado" id="estadoCamara">La cámara necesita su permiso y una conexión segura (localhost o HTTPS).</p>
        </section>

        <form method="post" action="${pageContext.request.contextPath}/pago/qr" class="tarjeta" id="formCodigo">
            <h2>2. O ingresar el código</h2>
            <input type="hidden" name="csrf" value="${sessionScope.csrf}">
            <label>Código del establecimiento
                <input type="text" name="codigo" id="codigo" required maxlength="80"
                       placeholder="EUREKABANK|PAY|xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx">
            </label>
            <button type="submit" class="boton">Identificar establecimiento</button>
            <p class="apagado">¿No tiene un código a mano? Vea los <a href="${pageContext.request.contextPath}/establecimientos">establecimientos afiliados y sus QR</a>.</p>
        </form>
    </div>
</main>
<script>
    (function () {
        const btnIniciar = document.getElementById('btnIniciar');
        const btnDetener = document.getElementById('btnDetener');
        const estado = document.getElementById('estadoCamara');
        let lector = null;

        function procesarQR(texto) {
            document.getElementById('codigo').value = texto;
            detener();
            document.getElementById('formCodigo').submit();
        }

        function detener() {
            if (lector) {
                lector.stop().catch(() => {}).finally(() => { lector.clear(); lector = null; });
            }
            btnIniciar.disabled = false;
            btnDetener.disabled = true;
        }

        btnIniciar.addEventListener('click', function () {
            if (typeof Html5Qrcode === 'undefined') {
                estado.textContent = 'No se pudo cargar el lector de QR. Escriba el código manualmente.';
                return;
            }
            lector = new Html5Qrcode('lector');
            lector.start({facingMode: 'environment'}, {fps: 10, qrbox: 230}, procesarQR, () => {})
                .then(() => { btnIniciar.disabled = true; btnDetener.disabled = false; estado.textContent = 'Apunte la cámara al código QR.'; })
                .catch(err => { estado.textContent = 'No se pudo usar la cámara: ' + err; lector = null; });
        });
        btnDetener.addEventListener('click', detener);
    })();
</script>
</body>
</html>
