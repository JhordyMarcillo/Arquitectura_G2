<c:set var="titulo" value="Confirmar pago" scope="request"/>
<c:set var="seccion" value="pago" scope="request"/>
<%@ include file="/WEB-INF/views/fragmentos/inicio.jspf" %>
<section class="encabezado-pagina">
    <div>
        <p class="ceja">Pagos QR · Paso 2 de 2</p>
        <h1>Confirmar pago</h1>
        <p class="sub">Revise el establecimiento y el importe antes de confirmar.</p>
    </div>
</section>

<section class="rejilla rejilla-2">
    <article class="tarjeta comercio">
        <p class="ceja">Pagará a</p>
        <h2><c:out value="${establecimiento.nombre}"/></h2>
        <dl class="datos">
            <dt>RUC</dt><dd><c:out value="${establecimiento.ruc}"/></dd>
            <dt>Dirección</dt><dd><c:out value="${establecimiento.direccion}"/></dd>
            <dt>Teléfono</dt><dd><c:out value="${establecimiento.telefono}"/></dd>
        </dl>
        <p class="nota">Verifique que el nombre coincida con el del local donde está comprando.</p>
    </article>

    <form class="tarjeta" method="post" action="${pageContext.request.contextPath}/pago/confirmar">
        <input type="hidden" name="_csrf" value="${csrf}">
        <input type="hidden" name="token" value="<c:out value='${token}'/>">
        <input type="hidden" name="claveIdempotencia" value="<c:out value='${claveIdempotencia}'/>">

        <label for="idCuenta">Cuenta de origen</label>
        <select id="idCuenta" name="idCuenta" required>
            <c:forEach var="cuenta" items="${cuentas}">
                <option value="${cuenta.idCuenta}">
                    <c:out value="${cuenta.numeroCuenta}"/> · <c:out value="${cuenta.tipo}"/> · ${cuenta.moneda}&#160;${eb:dinero(cuenta.saldo)}
                </option>
            </c:forEach>
        </select>

        <label for="importe">Importe a pagar (USD)</label>
        <input id="importe" type="number" name="importe" min="0.01" max="9999999999999.99" step="0.01" required placeholder="45,50">

        <div class="alerta alerta-aviso">Revise el establecimiento y el importe antes de confirmar. El pago se debita al instante.</div>
        <div class="botones">
            <button type="submit" class="boton">Confirmar pago</button>
            <a class="boton boton-claro" href="${pageContext.request.contextPath}/pago/escanear">Cancelar</a>
        </div>
    </form>
</section>
<%@ include file="/WEB-INF/views/fragmentos/fin.jspf" %>
