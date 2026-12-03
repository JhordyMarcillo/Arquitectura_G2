<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Establecimientos afiliados · EurekaBank</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilos.css">
</head>
<body>
<jsp:include page="_cabecera.jsp"><jsp:param name="menu" value="qr"/></jsp:include>
<main class="contenido">
    <h1>Establecimientos afiliados</h1>
    <p class="sub">Cada comercio tiene un código QR generado con ZXing. El QR contiene solo un identificador aleatorio, no datos bancarios.</p>
    <div class="cuentas">
        <c:forEach var="q" items="${codigos}">
            <article class="tarjeta qr">
                <h2><c:out value="${q.establecimiento.nombre}"/></h2>
                <p class="apagado">RUC <c:out value="${q.establecimiento.ruc}"/> · <c:out value="${q.establecimiento.direccion}"/></p>
                <img src="${pageContext.request.contextPath}/qr/imagen?id=${q.idQr}" alt="Código QR de ${q.establecimiento.nombre}" width="220" height="220">
                <code><c:out value="${q.contenido}"/></code>
                <form method="post" action="${pageContext.request.contextPath}/pago/qr">
                    <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                    <input type="hidden" name="codigo" value="${q.contenido}">
                    <button type="submit" class="boton">Pagar a este comercio</button>
                </form>
            </article>
        </c:forEach>
    </div>
</main>
</body>
</html>
