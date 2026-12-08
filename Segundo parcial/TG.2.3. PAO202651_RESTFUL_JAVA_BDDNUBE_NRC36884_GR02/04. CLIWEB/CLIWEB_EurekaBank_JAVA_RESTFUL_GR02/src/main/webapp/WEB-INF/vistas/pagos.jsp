<%@ include file="fragmentos/inicio.jspf" %>
<c:if test="${not empty error}"><div class="alerta error"><span><c:out value="${error}" /></span></div></c:if>
<form method="get" class="tarjeta" style="margin-bottom:20px">
    <div class="campo"><label>Cuenta (opcional)</label><input name="cuenta" value="<c:out value='${cuenta}' />" maxlength="8" /></div>
    <button class="boton primario">Consultar</button>
</form>
<div class="tarjeta sin-relleno">
    <table class="datos">
        <thead><tr><th>REFERENCIA</th><th>FECHA</th><th>COMERCIO</th><th>CUENTA</th><th>IMPORTE</th><th>ESTADO</th></tr></thead>
        <tbody><c:forEach var="p" items="${pagos}"><tr><td>${p.referencia}</td><td>${p.fecha}</td><td><c:out value="${p.comercio}" /></td><td>${p.cuenta}</td><td>${p.importe}</td><td>${p.estado}</td></tr></c:forEach></tbody>
    </table>
</div>
<%@ include file="fragmentos/fin.jspf" %>
