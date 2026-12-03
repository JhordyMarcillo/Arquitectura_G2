<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Confirmar pago · EurekaBank</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilos.css">
</head>
<body>
<jsp:include page="_cabecera.jsp"><jsp:param name="menu" value="qr"/></jsp:include>
<fmt:setLocale value="es_EC"/>
<main class="contenido estrecho">
    <h1>Pago a establecimiento</h1>
    <section class="tarjeta comercio">
        <h3>Establecimiento identificado</h3>
        <p class="monto"><c:out value="${comercio.nombre}"/></p>
        <p class="apagado">RUC <c:out value="${comercio.ruc}"/> · <c:out value="${comercio.direccion}"/></p>
    </section>

    <form method="post" action="${pageContext.request.contextPath}/pago/confirmar" class="tarjeta" id="formPago">
        <input type="hidden" name="csrf" value="${sessionScope.csrf}">
        <input type="hidden" name="token" value="${qr.token}">
        <input type="hidden" name="claveIdempotencia" value="${claveIdempotencia}">

        <div id="pasoDatos">
            <h2>Datos del pago</h2>
            <label>Importe (USD)
                <input type="number" name="importe" id="importe" min="0.01" max="10000" step="0.01" required placeholder="45.50">
            </label>
            <label>Cuenta de origen
                <select name="idCuenta" id="idCuenta" required>
                    <c:forEach var="cta" items="${cuentas}">
                        <option value="${cta.idCuenta}" data-texto="${cta.tipo} ${cta.numeroCuenta}">
                            <c:out value="${cta.tipo}"/> · <c:out value="${cta.numeroCuenta}"/> · saldo USD <fmt:formatNumber value="${cta.saldo}" minFractionDigits="2" maxFractionDigits="2"/>
                        </option>
                    </c:forEach>
                </select>
            </label>
            <div class="botones">
                <button type="button" class="boton" id="btnRevisar">Continuar</button>
                <a class="boton boton-secundario" href="${pageContext.request.contextPath}/pago-qr">Cancelar</a>
            </div>
        </div>

        <div id="pasoConfirmar" hidden>
            <h2>Confirme el pago</h2>
            <table class="tabla">
                <tr><th>Establecimiento</th><td><c:out value="${comercio.nombre}"/></td></tr>
                <tr><th>Cuenta de origen</th><td id="resCuenta"></td></tr>
                <tr><th>Importe</th><td class="monto" id="resImporte"></td></tr>
            </table>
            <p class="apagado">Al confirmar se debitará el importe de su cuenta y se acreditará al establecimiento.</p>
            <div class="botones">
                <button type="submit" class="boton" id="btnPagar">Confirmar pago</button>
                <button type="button" class="boton boton-secundario" id="btnVolver">Modificar</button>
            </div>
        </div>
    </form>
</main>
<script>
    (function () {
        const datos = document.getElementById('pasoDatos');
        const confirmar = document.getElementById('pasoConfirmar');
        const importe = document.getElementById('importe');
        const cuenta = document.getElementById('idCuenta');
        document.getElementById('btnRevisar').addEventListener('click', function () {
            if (!importe.reportValidity() || !cuenta.reportValidity()) return;
            document.getElementById('resCuenta').textContent = cuenta.selectedOptions[0].dataset.texto;
            document.getElementById('resImporte').textContent = 'USD ' + Number(importe.value).toFixed(2);
            datos.hidden = true;
            confirmar.hidden = false;
        });
        document.getElementById('btnVolver').addEventListener('click', function () {
            confirmar.hidden = true;
            datos.hidden = false;
        });
        document.getElementById('formPago').addEventListener('submit', function () {
            document.getElementById('btnPagar').disabled = true; // evita doble envío
        });
    })();
</script>
</body>
</html>
