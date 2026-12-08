<c:set var="titulo" value="Localizar agencias" scope="request"/>
<c:set var="seccion" value="agencias" scope="request"/>
<c:set var="usaMapa" value="${true}" scope="request"/>
<%@ include file="/WEB-INF/views/fragmentos/inicio.jspf" %>
<section class="encabezado-pagina">
    <div>
        <p class="ceja">Mashup · Leaflet + OpenStreetMap + OSRM</p>
        <h1>Localización de agencias bancarias</h1>
        <p class="sub">Las agencias vienen de MySQL en la nube; el mapa, de OpenStreetMap; y las rutas, del servicio OSRM.</p>
    </div>
</section>

<div class="mapa-contenedor">
    <section class="panel tarjeta">
        <h2>1. Su ubicación</h2>
        <button id="btnUbicacion" class="boton boton-bloque" type="button">Obtener mi ubicación actual</button>
        <p id="estadoUbicacion" class="nota" role="status">Esperando ubicación del cliente... También puede hacer clic en el mapa para marcarla.</p>

        <h2>2. Agencia</h2>
        <label for="agencia">Seleccione una agencia</label>
        <select id="agencia">
            <option value="">Seleccione una agencia</option>
        </select>
        <div id="datosAgencia" class="datos-agencia"></div>

        <h2>3. Ruta</h2>
        <label for="criterio">Criterio para seleccionar la ruta</label>
        <select id="criterio">
            <option value="tiempo">Ruta más rápida</option>
            <option value="distancia">Ruta más corta</option>
            <option value="equilibrada">Equilibrada (tiempo y distancia)</option>
        </select>
        <button id="btnRutas" class="boton boton-bloque" type="button">Calcular rutas</button>
        <div id="resultadosRutas" class="rutas"></div>
        <details id="instrucciones" class="instrucciones" hidden>
            <summary>Instrucciones de la ruta seleccionada</summary>
            <ol id="listaPasos"></ol>
        </details>
    </section>
    <section class="mapa tarjeta">
        <div id="map" aria-label="Mapa de agencias EurekaBank"></div>
    </section>
</div>

<script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>
<script src="${pageContext.request.contextPath}/js/mapa.js" data-api="${pageContext.request.contextPath}/api/agencias"></script>
<%@ include file="/WEB-INF/views/fragmentos/fin.jspf" %>
