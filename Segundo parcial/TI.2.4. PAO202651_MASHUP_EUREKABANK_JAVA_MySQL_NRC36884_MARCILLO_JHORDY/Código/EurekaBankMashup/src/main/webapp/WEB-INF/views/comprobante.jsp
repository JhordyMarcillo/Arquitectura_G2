<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Comprobante <c:out value="${pago.referencia}"/> · EurekaBank</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilos.css">
</head>
<body>
<jsp:include page="_cabecera.jsp"><jsp:param name="menu" value="pagos"/></jsp:include>
<fmt:setLocale value="es_EC"/>
<main class="contenido estrecho">
    <section class="tarjeta comprobante">
        <div class="sello">✓</div>
        <h1>Pago aprobado</h1>
        <p class="monto">USD <fmt:formatNumber value="${pago.importe}" minFractionDigits="2" maxFractionDigits="2"/></p>
        <table class="tabla">
            <tr><th>Referencia</th><td><c:out value="${pago.referencia}"/></td></tr>
            <tr><th>Fecha</th><td><c:out value="${pago.fechaPago.toString().replace('T', ' ')}"/></td></tr>
            <tr><th>Cliente</th><td><c:out value="${pago.cliente.nombreCompleto}"/></td></tr>
            <tr><th>Cuenta de origen</th><td><c:out value="${pago.cuentaOrigen.numeroCuenta}"/></td></tr>
            <tr><th>Establecimiento</th><td><c:out value="${pago.establecimiento.nombre}"/></td></tr>
            <tr><th>RUC</th><td><c:out value="${pago.establecimiento.ruc}"/></td></tr>
            <tr><th>Estado</th><td><span class="estado ok"><c:out value="${pago.estado}"/></span></td></tr>
        </table>
        <p class="apagado">Comprobante electrónico de un pago simulado de EurekaBank (prototipo académico).</p>
        <div class="botones no-imprimir">
            <button type="button" class="boton" onclick="window.print()">Imprimir</button>
            <a class="boton boton-secundario" href="${pageContext.request.contextPath}/pagos/historial">Historial de pagos</a>
        </div>
    </section>
</main>
</body>
</html>
