<c:set var="titulo" value="Historial de pagos" scope="request"/>
<c:set var="seccion" value="historial" scope="request"/>
<%@ include file="/WEB-INF/views/fragmentos/inicio.jspf" %>
<section class="encabezado-pagina">
    <div>
        <p class="ceja">Pagos QR</p>
        <h1>Historial de pagos</h1>
        <p class="sub">Pagos con código QR realizados desde sus cuentas.</p>
    </div>
    <a class="boton" href="${pageContext.request.contextPath}/pago/escanear">Nuevo pago</a>
</section>
<section class="tarjeta">
    <div class="tabla-desplazable">
        <table>
            <thead>
            <tr><th>Fecha</th><th>Referencia</th><th>Establecimiento</th><th>Cuenta</th><th class="num">Importe</th><th>Estado</th><th></th></tr>
            </thead>
            <tbody>
            <c:forEach var="p" items="${pagos}">
                <tr>
                    <td>${eb:fechaHora(p.fechaPago)}</td>
                    <td class="mono"><c:out value="${p.referencia}"/></td>
                    <td><c:out value="${p.establecimiento.nombre}"/></td>
                    <td class="mono"><c:out value="${p.cuentaOrigen.numeroCuenta}"/></td>
                    <td class="num">${p.moneda}&#160;${eb:dinero(p.importe)}</td>
                    <td><span class="estado estado-${fn:toLowerCase(p.estado)}"><c:out value="${p.estado}"/></span></td>
                    <td><a href="${pageContext.request.contextPath}/pago/comprobante?referencia=${fn:escapeXml(p.referencia)}">Comprobante</a></td>
                </tr>
            </c:forEach>
            <c:if test="${empty pagos}">
                <tr><td colspan="7">Todavía no ha realizado pagos con QR.</td></tr>
            </c:if>
            </tbody>
        </table>
    </div>
</section>
<%@ include file="/WEB-INF/views/fragmentos/fin.jspf" %>
