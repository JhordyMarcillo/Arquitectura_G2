<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Agencias · EurekaBank</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilos.css">
    <link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/mapa.css">
</head>
<body>
<jsp:include page="_cabecera.jsp"><jsp:param name="menu" value="agencias"/></jsp:include>
<main class="contenido ancho">
    <h1>Agencias y rutas</h1>
    <p class="sub">Agencias de EurekaBank (MySQL) sobre OpenStreetMap, con rutas alternativas calculadas por OSRM desde su ubicación.</p>

    <div class="mapa-layout">
        <aside class="panel">
            <section class="tarjeta">
                <h2>1. Su ubicación</h2>
                <button type="button" class="boton" id="btnUbicacion">Usar mi ubicación</button>
                <p class="apagado" id="estadoUbicacion">También puede hacer clic en el mapa para fijar un punto de partida.</p>
            </section>

            <section class="tarjeta">
                <h2>2. Agencia</h2>
                <select id="selAgencia" aria-label="Agencia de destino"><option value="">Cargando agencias…</option></select>
                <div id="detalleAgencia" class="detalle"></div>
            </section>

            <section class="tarjeta">
                <h2>3. Rutas</h2>
                <div class="botones">
                    <button type="button" class="boton" id="btnRutas" disabled>Calcular rutas</button>
                </div>
                <div class="filtros" role="group" aria-label="Criterio de la mejor ruta">
                    <label><input type="radio" name="criterio" value="tiempo" checked> Más rápida</label>
                    <label><input type="radio" name="criterio" value="distancia"> Más corta</label>
                </div>
                <ol id="listaRutas" class="rutas"></ol>
                <p class="apagado" id="estadoRutas"></p>
            </section>
        </aside>

        <section class="tarjeta mapa-contenedor">
            <div id="mapa" aria-label="Mapa de agencias"></div>
        </section>
    </div>

    <section class="tarjeta" id="seccionIndicaciones" hidden>
        <h2>Indicaciones de la ruta seleccionada</h2>
        <ol id="indicaciones" class="indicaciones"></ol>
    </section>
</main>

<script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>
<script>window.EUREKA_CTX = '${pageContext.request.contextPath}';</script>
<script src="${pageContext.request.contextPath}/js/mapa.js"></script>
</body>
</html>
