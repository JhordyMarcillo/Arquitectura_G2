<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Conversión de monedas · EurekaBank</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilos.css">
</head>
<body>
<jsp:include page="_cabecera.jsp"><jsp:param name="menu" value="conversion"/></jsp:include>
<fmt:setLocale value="es_EC"/>
<main class="contenido">
    <h1>Conversión de monedas</h1>
    <p class="sub">Tasas de referencia de la API REST externa <strong>Frankfurter</strong>. La conversión es informativa: no modifica sus saldos.</p>

    <c:if test="${not empty error}"><div class="aviso aviso-error"><c:out value="${error}"/></div></c:if>

    <div class="dos-columnas">
        <form method="post" action="${pageContext.request.contextPath}/conversion" class="tarjeta">
            <h2>Convertir un importe</h2>
            <label>Importe
                <input type="number" name="importe" min="0" step="0.01" required value="<c:out value='${param.importe}'/>" placeholder="100.00">
            </label>
            <div class="fila">
                <label>De
                    <select name="origen">
                        <c:forEach var="m" items="${monedas}">
                            <option value="${m}" ${(empty origenSel and m == 'USD') or m == origenSel ? 'selected' : ''}>${m}</option>
                        </c:forEach>
                    </select>
                </label>
                <label>A
                    <select name="destino">
                        <c:forEach var="m" items="${monedas}">
                            <option value="${m}" ${(empty destinoSel and m == 'EUR') or m == destinoSel ? 'selected' : ''}>${m}</option>
                        </c:forEach>
                    </select>
                </label>
            </div>
            <button type="submit" class="boton">Convertir</button>
        </form>

        <form method="post" action="${pageContext.request.contextPath}/conversion" class="tarjeta">
            <h2>Convertir el saldo de una cuenta</h2>
            <label>Cuenta
                <select name="idCuenta">
                    <c:forEach var="cta" items="${cuentas}">
                        <option value="${cta.idCuenta}"><c:out value="${cta.numeroCuenta}"/> · <c:out value="${cta.moneda}"/> <fmt:formatNumber value="${cta.saldo}" minFractionDigits="2" maxFractionDigits="2"/></option>
                    </c:forEach>
                </select>
            </label>
            <label>Moneda de destino
                <select name="destino">
                    <c:forEach var="m" items="${monedas}">
                        <option value="${m}" ${m == 'EUR' ? 'selected' : ''}>${m}</option>
                    </c:forEach>
                </select>
            </label>
            <button type="submit" class="boton">Ver equivalente</button>
        </form>
    </div>

    <c:if test="${not empty conversion}">
        <section class="tarjeta resultado">
            <h2>Resultado</h2>
            <c:if test="${not empty cuentaConvertida}">
                <p>Saldo de la cuenta <strong><c:out value="${cuentaConvertida.numeroCuenta}"/></strong></p>
            </c:if>
            <p class="monto">
                <c:out value="${conversion.monedaOrigen}"/> <fmt:formatNumber value="${conversion.importe}" minFractionDigits="2" maxFractionDigits="2"/>
                = <c:out value="${conversion.monedaDestino}"/> <fmt:formatNumber value="${conversion.resultado}" minFractionDigits="2" maxFractionDigits="2"/>
            </p>
            <p class="apagado">Tasa 1 <c:out value="${conversion.monedaOrigen}"/> = <fmt:formatNumber value="${conversion.tasa}" maxFractionDigits="6"/> <c:out value="${conversion.monedaDestino}"/>
                <c:if test="${not empty conversion.fechaTasa}"> · referencia del <c:out value="${conversion.fechaTasa}"/></c:if>
                · Fuente: api.frankfurter.dev</p>
        </section>
    </c:if>
</main>
</body>
</html>
