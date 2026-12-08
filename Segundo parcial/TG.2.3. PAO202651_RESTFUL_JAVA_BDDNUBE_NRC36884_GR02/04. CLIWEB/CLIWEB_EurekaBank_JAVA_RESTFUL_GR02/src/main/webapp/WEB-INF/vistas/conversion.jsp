<%@ include file="fragmentos/inicio.jspf" %>
<c:if test="${not empty error}"><div class="alerta error"><span><c:out value="${error}" /></span></div></c:if>
<div class="rejilla-2">
    <div>
        <form method="post" class="tarjeta" style="margin-bottom:20px">
            <div class="campo"><label>Monto</label><input name="monto" inputmode="decimal" required /></div>
            <div class="campo"><label>De</label><select name="de"><c:forEach var="m" items="${monedas}"><option ${m == de ? 'selected' : ''}>${m}</option></c:forEach></select></div>
            <div class="campo"><label>A</label><select name="a"><c:forEach var="m" items="${monedas}"><option ${m == a ? 'selected' : ''}>${m}</option></c:forEach></select></div>
            <button class="boton primario ancho">Convertir importe</button>
        </form>
        <form method="post" class="tarjeta">
            <input type="hidden" name="modo" value="saldo" />
            <div class="campo"><label>Cuenta</label><input name="cuenta" maxlength="8" pattern="\d{8}" required /></div>
            <div class="campo"><label>Convertir su saldo a</label><select name="a"><c:forEach var="m" items="${monedas}"><option ${m == a ? 'selected' : ''}>${m}</option></c:forEach></select></div>
            <button class="boton primario ancho">Convertir saldo</button>
        </form>
    </div>
    <div class="tarjeta">
        <c:choose>
            <c:when test="${not empty r}"><h2>${r.monto} ${r.de} = ${r.resultado} ${r.a}</h2><p>Tasa: 1 ${r.de} = ${r.tasa} ${r.a}</p><p>Fecha: ${r.fecha} · Fuente: Frankfurter</p></c:when>
            <c:otherwise><p class="secundario">El resultado aparecera aqui.</p></c:otherwise>
        </c:choose>
    </div>
</div>
<%@ include file="fragmentos/fin.jspf" %>
