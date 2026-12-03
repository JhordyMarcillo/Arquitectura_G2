<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Historial de pagos · EurekaBank</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilos.css">
</head>
<body>
<jsp:include page="_cabecera.jsp"><jsp:param name="menu" value="pagos"/></jsp:include>
<fmt:setLocale value="es_EC"/>
<main class="contenido">
    <h1>Historial de pagos QR</h1>
    <p class="sub">Pagos realizados a establecimientos comerciales.</p>
    <section class="tarjeta">
        <c:choose>
            <c:when test="${empty pagos}">
                <p class="apagado">Aún no ha realizado pagos. <a href="${pageContext.request.contextPath}/pago-qr">Pagar con QR →</a></p>
            </c:when>
            <c:otherwise>
                <table class="tabla">
                    <thead><tr><th>Fecha</th><th>Referencia</th><th>Establecimiento</th><th>Cuenta</th><th>Estado</th><th class="num">Importe</th></tr></thead>
                    <tbody>
                    <c:forEach var="p" items="${pagos}">
                        <tr>
                            <td><c:out value="${p.fechaPago.toString().replace('T', ' ')}"/></td>
                            <td><a href="${pageContext.request.contextPath}/pago/comprobante?ref=${p.referencia}"><c:out value="${p.referencia}"/></a></td>
                            <td><c:out value="${p.establecimiento.nombre}"/></td>
                            <td><c:out value="${p.cuentaOrigen.numeroCuenta}"/></td>
                            <td><span class="estado ok"><c:out value="${p.estado}"/></span></td>
                            <td class="num negativo">- <fmt:formatNumber value="${p.importe}" minFractionDigits="2" maxFractionDigits="2"/></td>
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
