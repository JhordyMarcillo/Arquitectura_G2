<c:set var="titulo" value="Movimientos" scope="request"/>
<c:set var="seccion" value="cuentas" scope="request"/>
<%@ include file="/WEB-INF/views/fragmentos/inicio.jspf" %>
<section class="encabezado-pagina">
    <div>
        <p class="ceja">Historial · <c:out value="${cuenta.tipo}"/></p>
        <h1>Cuenta <c:out value="${cuenta.numeroCuenta}"/></h1>
        <p class="sub">Saldo actual: <strong>${cuenta.moneda}&#160;${eb:dinero(cuenta.saldo)}</strong> ·
            Estado: <span class="estado estado-${fn:toLowerCase(cuenta.estado)}"><c:out value="${cuenta.estado}"/></span></p>
    </div>
    <a class="boton boton-claro" href="${pageContext.request.contextPath}/cuentas">Volver a mis cuentas</a>
</section>

<section class="tarjeta">
    <div class="tabla-desplazable">
        <table>
            <thead>
            <tr><th>Fecha</th><th>Tipo</th><th>Descripción</th><th class="num">Valor</th><th class="num">Saldo resultante</th></tr>
            </thead>
            <tbody>
            <c:forEach var="m" items="${movimientos}">
                <tr>
                    <td>${eb:fechaHora(m.fecha)}</td>
                    <td><span class="tipo ${m.ingreso ? 'tipo-ingreso' : 'tipo-egreso'}">${eb:etiqueta(m.tipo)}</span></td>
                    <td><c:out value="${m.descripcion}"/></td>
                    <td class="num ${m.ingreso ? 'positivo' : 'negativo'}">${m.ingreso ? '+' : '−'}&#160;${eb:dinero(m.valor)}</td>
                    <td class="num">${eb:dinero(m.saldoResultante)}</td>
                </tr>
            </c:forEach>
            <c:if test="${empty movimientos}">
                <tr><td colspan="5">La cuenta no tiene movimientos.</td></tr>
            </c:if>
            </tbody>
        </table>
    </div>
</section>
<%@ include file="/WEB-INF/views/fragmentos/fin.jspf" %>
