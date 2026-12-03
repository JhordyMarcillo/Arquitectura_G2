<c:set var="titulo" value="Comprobante" scope="request"/>
<c:set var="seccion" value="historial" scope="request"/>
<%@ include file="/WEB-INF/views/fragmentos/inicio.jspf" %>
<section class="comprobante tarjeta">
    <header>
        <img src="${pageContext.request.contextPath}/img/logo.svg" alt="" width="46" height="46">
        <div>
            <h1>EurekaBank</h1>
            <p>Comprobante electrónico de pago</p>
        </div>
        <span class="estado estado-confirmado"><c:out value="${pago.estado}"/></span>
    </header>
    <p class="importe-grande">${pago.moneda}&#160;${eb:dinero(pago.importe)}</p>
    <dl class="datos datos-comprobante">
        <dt>Referencia</dt><dd class="mono"><c:out value="${pago.referencia}"/></dd>
        <dt>Tipo de operación</dt><dd>Pago QR</dd>
        <dt>Cliente</dt><dd><c:out value="${pago.cliente.nombreCompleto}"/></dd>
        <dt>Establecimiento</dt><dd><c:out value="${pago.establecimiento.nombre}"/> (RUC <c:out value="${pago.establecimiento.ruc}"/>)</dd>
        <dt>Cuenta de origen</dt><dd class="mono"><c:out value="${pago.cuentaOrigen.numeroCuenta}"/></dd>
        <dt>Fecha</dt><dd>${eb:fechaHora(pago.fechaPago)}</dd>
    </dl>
    <footer class="botones no-imprimir">
        <button class="boton" type="button" onclick="window.print()">Imprimir</button>
        <a class="boton boton-claro" href="${pageContext.request.contextPath}/pago/historial">Ver historial de pagos</a>
        <a class="boton boton-claro" href="${pageContext.request.contextPath}/dashboard">Ir al inicio</a>
    </footer>
</section>
<%@ include file="/WEB-INF/views/fragmentos/fin.jspf" %>
