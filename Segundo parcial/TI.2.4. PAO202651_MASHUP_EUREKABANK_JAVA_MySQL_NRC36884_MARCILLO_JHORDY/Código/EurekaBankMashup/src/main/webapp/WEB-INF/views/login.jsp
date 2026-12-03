<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Acceso EurekaBank</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilos.css">
</head>
<body class="pagina-login">
<main class="login-container">
    <div class="login-marca">
        <span class="logo grande">E</span>
        <h1>EurekaBank</h1>
        <p>Banca en línea · Mashup Web</p>
    </div>
    <form method="post" action="${pageContext.request.contextPath}/login" class="tarjeta login-form" autocomplete="off">
        <h2>Iniciar sesión</h2>
        <c:if test="${not empty error}">
            <div class="aviso aviso-error"><c:out value="${error}"/></div>
        </c:if>
        <c:if test="${param.salida == '1'}">
            <div class="aviso aviso-exito">Sesión cerrada correctamente.</div>
        </c:if>
        <label for="username">Usuario</label>
        <input type="text" id="username" name="username" value="<c:out value='${username}'/>" required maxlength="50" autofocus>
        <label for="password">Contraseña</label>
        <input type="password" id="password" name="password" required maxlength="100">
        <button type="submit" class="boton">Ingresar</button>
        <p class="nota">Prototipo académico: no procesa dinero real.</p>
    </form>
</main>
</body>
</html>
