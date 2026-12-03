<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Mis cuentas · EurekaBank</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilos.css">
</head>
<body>
<jsp:include page="_cabecera.jsp"><jsp:param name="menu" value="cuentas"/></jsp:include>
<fmt:setLocale value="es_EC"/>
<main class="contenido">
    <h1>Mis cuentas</h1>
    <p class="sub">Depósitos y retiros simulados. Cada operación se guarda en MySQL dentro de una transacción.</p>

    <div class="cuentas">
        <c:forEach var="cta" items="${cuentas}">
            <article class="tarjeta cuenta">
                <header>
                    <div>
                        <h3><c:out value="${cta.tipo}"/></h3>
                        <small>N.º <c:out value="${cta.numeroCuenta}"/></small>
                    </div>
                    <span class="estado ${cta.activa ? 'ok' : 'off'}"><c:out value="${cta.estado}"/></span>
                </header>
                <p class="monto"><c:out value="${cta.moneda}"/> <fmt:formatNumber value="${cta.saldo}" minFractionDigits="2" maxFractionDigits="2"/></p>
                <c:if test="${cta.activa}">
                    <form method="post" action="${pageContext.request.contextPath}/movimientos" class="operacion">
                        <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                        <input type="hidden" name="idCuenta" value="${cta.idCuenta}">
                        <label>Valor (USD)
                            <input type="number" name="valor" min="0.01" max="10000" step="0.01" required placeholder="0.00">
                        </label>
                        <div class="botones">
                            <button type="submit" name="tipo" value="DEPOSITO" class="boton">Depositar</button>
                            <button type="submit" name="tipo" value="RETIRO" class="boton boton-secundario">Retirar</button>
                        </div>
                    </form>
                </c:if>
                <a class="enlace" href="${pageContext.request.contextPath}/movimientos/lista?idCuenta=${cta.idCuenta}">Ver movimientos →</a>
            </article>
        </c:forEach>
    </div>
</main>
</body>
</html>
