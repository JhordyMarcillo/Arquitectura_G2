<c:set var="titulo" value="Acceso" scope="request"/>
<%@ include file="/WEB-INF/views/fragmentos/inicio.jspf" %>
<section class="acceso">
    <div class="acceso-portada">
        <h1>EurekaBank</h1>
        <p>Su banca en línea y la información financiera del mundo, en un solo lugar.</p>
        <ul class="lista-check">
            <li>Saldos y movimientos desde MySQL en Amazon RDS</li>
            <li>Equivalencias en otras monedas con la API Frankfurter</li>
            <li>Pagos con código QR a comercios</li>
            <li>Agencias cercanas y la mejor ruta para llegar</li>
        </ul>
    </div>
    <form class="tarjeta acceso-formulario" method="post" action="${pageContext.request.contextPath}/login" autocomplete="off">
        <h2>Acceso al sistema</h2>
        <input type="hidden" name="_csrf" value="${csrf}">
        <c:if test="${not empty error}">
            <div class="alerta alerta-error" role="alert"><c:out value="${error}"/></div>
        </c:if>
        <label for="username">Usuario</label>
        <input id="username" type="text" name="username" value="<c:out value='${username}'/>" required maxlength="50" autofocus>
        <label for="password">Contraseña</label>
        <input id="password" type="password" name="password" required maxlength="100">
        <button type="submit" class="boton boton-bloque">Iniciar sesión</button>
        <p class="nota">¿Busca una agencia? <a href="${pageContext.request.contextPath}/agencias">Ver el mapa de agencias</a></p>
    </form>
</section>
<%@ include file="/WEB-INF/views/fragmentos/fin.jspf" %>
