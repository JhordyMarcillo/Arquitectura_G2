<%@ include file="fragmentos/inicio.jspf" %>
<c:if test="${not empty error}"><div class="alerta error"><span><c:out value="${error}" /></span></div></c:if>
<div class="rejilla-2">
    <div>
        <div class="tarjeta" style="margin-bottom:20px">
            <div id="lector" class="lector"></div>
            <button type="button" class="boton secundario" id="btnCamara">Escanear con la camara</button>
            <span id="estadoCamara" class="secundario"></span>
            <form method="get" style="margin-top:14px">
                <div class="campo"><label>Codigo del QR</label><input name="codigo" value="<c:out value='${codigo}' />" placeholder="EUREKABANK|PAY|..." /></div>
                <button class="boton primario">Identificar</button>
            </form>
        </div>
        <form method="post" class="tarjeta">
            <p><c:out value="${empty comercio ? 'Primero identifique un comercio.' : comercio}" /></p>
            <input type="hidden" name="codigo" value="<c:out value='${codigo}' />" />
            <input type="hidden" name="claveIdempotencia" value="${clavePago}" />
            <div class="campo"><label>Cuenta de origen</label><input name="cuenta" value="<c:out value='${cuenta}' />" maxlength="8" pattern="\d{8}" required /></div>
            <div class="campo"><label>Clave de la cuenta</label><input name="clave" type="password" maxlength="6" required /></div>
            <div class="campo"><label>Importe</label><input name="importe" inputmode="decimal" required /></div>
            <button class="boton primario ancho" ${empty comercio ? 'disabled' : ''}>Pagar</button>
        </form>
    </div>
    <div>
        <c:if test="${not empty pago}">
            <div class="tarjeta" style="margin-bottom:20px"><h2>${pago.mensaje}</h2><p>Referencia: <strong>${pago.referencia}</strong></p>
                <p><c:out value="${pago.comercio}" /> · ${pago.importe}</p><p>Nuevo saldo: ${pago.saldo}</p><p>${pago.fecha}</p></div>
        </c:if>
        <div class="tarjeta"><div class="comercios">
            <c:forEach var="co" items="${comercios}">
                <div class="comercio"><img src="qr-imagen?codigo=${co.token}" width="140" height="140" alt="QR" />
                    <strong><c:out value="${co.nombre}" /></strong><span class="secundario">${co.moneda}</span>
                    <a class="boton secundario" href="pago-qr?codigo=${co.token}">Pagar a este comercio</a></div>
            </c:forEach>
        </div></div>
    </div>
</div>
<script src="https://unpkg.com/html5-qrcode@2.3.8/html5-qrcode.min.js"></script>
<script>
    document.getElementById('btnCamara').addEventListener('click', async function () {
        const estado = document.getElementById('estadoCamara');
        if (!window.isSecureContext) { estado.textContent = 'La camara solo funciona en HTTPS o localhost.'; return; }
        try {
            const lector = new Html5Qrcode('lector');
            await lector.start({ facingMode: 'environment' }, { fps: 10, qrbox: 220 },
                function (texto) { window.location.href = 'pago-qr?codigo=' + encodeURIComponent(texto); });
        } catch (e) { estado.textContent = 'No se pudo abrir la camara.'; }
    });
</script>
<%@ include file="fragmentos/fin.jspf" %>
