<c:set var="titulo" value="Pago no realizado" scope="request"/>
<c:set var="seccion" value="pago" scope="request"/>
<%@ include file="/WEB-INF/views/fragmentos/inicio.jspf" %>
<section class="tarjeta centrada">
    <h1>No se pudo continuar con el pago</h1>
    <c:if test="${empty mensaje}">
        <p>La solicitud de pago no es válida o ya no está disponible.</p>
    </c:if>
    <p class="nota">No se realizó ningún débito a su cuenta.</p>
    <div class="botones">
        <a class="boton" href="${pageContext.request.contextPath}/pago/escanear">Intentar de nuevo</a>
        <a class="boton boton-claro" href="${pageContext.request.contextPath}/dashboard">Ir al inicio</a>
    </div>
</section>
<%@ include file="/WEB-INF/views/fragmentos/fin.jspf" %>
