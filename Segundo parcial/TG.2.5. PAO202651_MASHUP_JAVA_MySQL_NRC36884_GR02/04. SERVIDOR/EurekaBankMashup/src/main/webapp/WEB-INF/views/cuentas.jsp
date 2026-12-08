<c:set var="titulo" value="Mis cuentas" scope="request"/>
<c:set var="seccion" value="cuentas" scope="request"/>
<%@ include file="/WEB-INF/views/fragmentos/inicio.jspf" %>
<section class="encabezado-pagina">
    <div>
        <p class="ceja">Gestión de cuentas</p>
        <h1>Mis cuentas bancarias</h1>
        <p class="sub">Registre depósitos y retiros. Cada operación queda en el historial de la cuenta.</p>
    </div>
</section>

<section class="rejilla rejilla-cuentas">
    <c:forEach var="cuenta" items="${cuentas}">
        <article class="tarjeta cuenta ${cuenta.estado != 'ACTIVA' ? 'cuenta-inactiva' : ''}">
            <header class="cuenta-cabecera">
                <div>
                    <p class="ceja"><c:out value="${cuenta.tipo}"/></p>
                    <h2><c:out value="${cuenta.numeroCuenta}"/></h2>
                </div>
                <span class="estado estado-${fn:toLowerCase(cuenta.estado)}"><c:out value="${cuenta.estado}"/></span>
            </header>
            <p class="saldo"><small>Saldo disponible</small>${cuenta.moneda}&#160;${eb:dinero(cuenta.saldo)}</p>
            <form class="operacion" method="post" action="${pageContext.request.contextPath}/movimientos">
                <input type="hidden" name="_csrf" value="${csrf}">
                <input type="hidden" name="idCuenta" value="${cuenta.idCuenta}">
                <label>Valor (${cuenta.moneda})
                    <input type="number" name="valor" step="0.01" placeholder="0,00" required>
                </label>
                <div class="botones">
                    <button class="boton" type="submit" name="tipo" value="DEPOSITO">Depositar</button>
                    <button class="boton boton-secundario" type="submit" name="tipo" value="RETIRO">Retirar</button>
                </div>
            </form>
            <footer class="cuenta-pie">
                <a href="${pageContext.request.contextPath}/movimientos?idCuenta=${cuenta.idCuenta}">Ver movimientos</a>
                <a href="${pageContext.request.contextPath}/conversion?importe=${cuenta.saldo}&amp;origen=${cuenta.moneda}">Convertir saldo</a>
            </footer>
        </article>
    </c:forEach>
</section>
<%@ include file="/WEB-INF/views/fragmentos/fin.jspf" %>
