<%@ page isErrorPage="true" %>
<c:set var="titulo" value="Aviso" scope="request"/>
<c:set var="codigo" value="${requestScope['jakarta.servlet.error.status_code']}"/>
<%@ include file="/WEB-INF/views/fragmentos/inicio.jspf" %>
<section class="tarjeta centrada">
    <c:choose>
        <c:when test="${codigo == 403}">
            <h1>Acceso denegado</h1>
            <p>No tiene permiso para ver este recurso o la solicitud expiró. Vuelva a intentarlo desde el menú.</p>
        </c:when>
        <c:when test="${codigo == 404}">
            <h1>Página no encontrada</h1>
            <p>El recurso solicitado no existe.</p>
        </c:when>
        <c:when test="${codigo == 400}">
            <h1>Solicitud no válida</h1>
            <p>Los datos enviados no son correctos.</p>
        </c:when>
        <c:otherwise>
            <h1>Ocurrió un problema</h1>
            <p>No pudimos completar la operación. Intente nuevamente en unos minutos.</p>
        </c:otherwise>
    </c:choose>
    <a class="boton" href="${pageContext.request.contextPath}/dashboard">Ir al inicio</a>
</section>
<%@ include file="/WEB-INF/views/fragmentos/fin.jspf" %>
