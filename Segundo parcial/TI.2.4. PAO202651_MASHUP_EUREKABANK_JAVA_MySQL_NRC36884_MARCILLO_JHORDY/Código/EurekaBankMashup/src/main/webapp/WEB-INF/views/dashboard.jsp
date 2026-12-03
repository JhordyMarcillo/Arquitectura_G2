<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Panel · EurekaBank</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilos.css">
</head>
<body>
<jsp:include page="_cabecera.jsp"><jsp:param name="menu" value="inicio"/></jsp:include>
<fmt:setLocale value="es_EC"/>
<main class="contenido">
    <h1>Hola, <c:out value="${cliente.nombre}"/></h1>
    <p class="sub">Identificación <c:out value="${cliente.identificacion}"/> · <c:out value="${cliente.correo}"/></p>

    <section class="resumen">
        <article class="tarjeta destacado">
            <h3>Saldo total</h3>
            <p class="monto">USD <fmt:formatNumber value="${totalUsd}" minFractionDigits="2" maxFractionDigits="2"/></p>
            <small>Base de datos MySQL de EurekaBank</small>
        </article>
        <article class="tarjeta externo">
            <h3>Equivalente en euros</h3>
            <c:choose>
                <c:when test="${not empty tasaEur}">
                    <p class="monto">EUR <fmt:formatNumber value="${totalEur}" minFractionDigits="2" maxFractionDigits="2"/></p>
                    <small>Tasa USD→EUR <fmt:formatNumber value="${tasaEur.tasa()}" maxFractionDigits="5"/>
                        del <c:out value="${tasaEur.fecha()}"/> · API Frankfurter</small>
                </c:when>
                <c:otherwise>
                    <p class="monto apagado">No disponible</p>
                    <small><c:out value="${tasaError}"/></small>
                </c:otherwise>
            </c:choose>
        </article>
        <article class="tarjeta">
            <h3>Cuentas</h3>
            <p class="monto">${cuentas.size()}</p>
            <small><a href="${pageContext.request.contextPath}/cuentas">Ver y operar mis cuentas →</a></small>
        </article>
    </section>

    <section class="tarjeta">
        <h2>Mis cuentas</h2>
        <table class="tabla">
            <thead><tr><th>Número</th><th>Tipo</th><th>Estado</th><th class="num">Saldo</th><th></th></tr></thead>
            <tbody>
            <c:forEach var="cta" items="${cuentas}">
                <tr>
                    <td><c:out value="${cta.numeroCuenta}"/></td>
                    <td><c:out value="${cta.tipo}"/></td>
                    <td><span class="estado ${cta.activa ? 'ok' : 'off'}"><c:out value="${cta.estado}"/></span></td>
                    <td class="num"><c:out value="${cta.moneda}"/> <fmt:formatNumber value="${cta.saldo}" minFractionDigits="2" maxFractionDigits="2"/></td>
                    <td><a href="${pageContext.request.contextPath}/movimientos/lista?idCuenta=${cta.idCuenta}">Movimientos</a></td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </section>

    <section class="tarjeta">
        <h2>Últimos movimientos</h2>
        <c:choose>
            <c:when test="${empty ultimos}"><p class="apagado">Todavía no hay movimientos.</p></c:when>
            <c:otherwise>
                <table class="tabla">
                    <thead><tr><th>Fecha</th><th>Cuenta</th><th>Tipo</th><th>Descripción</th><th class="num">Valor</th></tr></thead>
                    <tbody>
                    <c:forEach var="m" items="${ultimos}">
                        <tr>
                            <td><c:out value="${m.fecha.toString().replace('T', ' ')}"/></td>
                            <td><c:out value="${m.cuenta.numeroCuenta}"/></td>
                            <td><c:out value="${m.tipo}"/></td>
                            <td><c:out value="${m.descripcion}"/></td>
                            <td class="num ${m.ingreso ? 'positivo' : 'negativo'}">${m.ingreso ? '+' : '-'} <fmt:formatNumber value="${m.valor}" minFractionDigits="2" maxFractionDigits="2"/></td>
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
