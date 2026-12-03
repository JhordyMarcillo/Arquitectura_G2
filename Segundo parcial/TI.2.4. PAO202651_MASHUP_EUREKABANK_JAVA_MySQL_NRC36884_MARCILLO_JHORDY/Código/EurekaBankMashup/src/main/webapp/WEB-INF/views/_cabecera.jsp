<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<fmt:setLocale value="es_EC"/>
<header class="barra">
    <a class="marca" href="${pageContext.request.contextPath}/dashboard">
        <span class="logo">E</span> EurekaBank <small>Mashup</small>
    </a>
    <nav>
        <a href="${pageContext.request.contextPath}/dashboard" class="${param.menu == 'inicio' ? 'activo' : ''}">Inicio</a>
        <a href="${pageContext.request.contextPath}/cuentas" class="${param.menu == 'cuentas' ? 'activo' : ''}">Cuentas</a>
        <a href="${pageContext.request.contextPath}/conversion" class="${param.menu == 'conversion' ? 'activo' : ''}">Conversión</a>
        <a href="${pageContext.request.contextPath}/pago-qr" class="${param.menu == 'qr' ? 'activo' : ''}">Pagar con QR</a>
        <a href="${pageContext.request.contextPath}/pagos/historial" class="${param.menu == 'pagos' ? 'activo' : ''}">Mis pagos</a>
        <a href="${pageContext.request.contextPath}/agencias" class="${param.menu == 'agencias' ? 'activo' : ''}">Agencias</a>
    </nav>
    <div class="usuario">
        <span><c:out value="${sessionScope.clienteNombre}"/></span>
        <form method="post" action="${pageContext.request.contextPath}/logout">
            <button type="submit" class="boton boton-claro">Salir</button>
        </form>
    </div>
</header>
<c:if test="${not empty sessionScope.flashTexto}">
    <div class="aviso aviso-${sessionScope.flashTipo}"><c:out value="${sessionScope.flashTexto}"/></div>
    <c:remove var="flashTexto" scope="session"/>
    <c:remove var="flashTipo" scope="session"/>
</c:if>
