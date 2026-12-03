<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Movimientos · EurekaBank</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilos.css">
</head>
<body>
<jsp:include page="_cabecera.jsp"><jsp:param name="menu" value="cuentas"/></jsp:include>
<fmt:setLocale value="es_EC"/>
<main class="contenido">
    <p><a href="${pageContext.request.contextPath}/cuentas">← Mis cuentas</a></p>
    <h1>Movimientos de la cuenta <c:out value="${cuenta.numeroCuenta}"/></h1>
    <p class="sub"><c:out value="${cuenta.tipo}"/> · Saldo actual
        <strong><c:out value="${cuenta.moneda}"/> <fmt:formatNumber value="${cuenta.saldo}" minFractionDigits="2" maxFractionDigits="2"/></strong></p>

    <section class="tarjeta">
        <c:choose>
            <c:when test="${empty movimientos}"><p class="apagado">La cuenta no tiene movimientos.</p></c:when>
            <c:otherwise>
                <table class="tabla">
                    <thead><tr><th>Fecha</th><th>Tipo</th><th>Descripción</th><th class="num">Valor</th><th class="num">Saldo resultante</th></tr></thead>
                    <tbody>
                    <c:forEach var="m" items="${movimientos}">
                        <tr>
                            <td><c:out value="${m.fecha.toString().replace('T', ' ')}"/></td>
                            <td><c:out value="${m.tipo}"/></td>
                            <td><c:out value="${m.descripcion}"/></td>
                            <td class="num ${m.ingreso ? 'positivo' : 'negativo'}">${m.ingreso ? '+' : '-'} <fmt:formatNumber value="${m.valor}" minFractionDigits="2" maxFractionDigits="2"/></td>
                            <td class="num"><fmt:formatNumber value="${m.saldoResultante}" minFractionDigits="2" maxFractionDigits="2"/></td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </c:otherwise>
        </c:choose>
    </section>
</main>
</body>
</html>
