<%@ include file="fragmentos/inicio.jspf" %>
<c:if test="${not empty error}"><div class="alerta error"><span><c:out value="${error}" /></span></div></c:if>
<link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css" />
<link rel="stylesheet" href="${pageContext.request.contextPath}/recursos/css/mapa.css" />
<div class="mapa-layout">
    <aside class="panel">
        <section class="tarjeta"><h2>1. Su ubicacion</h2><button type="button" class="boton primario ancho" id="btnUbicacion">Usar mi ubicacion</button>
            <p class="apagado" id="estadoUbicacion">Tambien puede hacer clic en el mapa.</p></section>
        <section class="tarjeta"><h2>2. Agencia</h2><select id="selAgencia"></select><div id="detalleAgencia" class="detalle-agencia"></div></section>
        <section class="tarjeta"><h2>3. Rutas</h2><button type="button" class="boton primario ancho" id="btnRutas" disabled>Calcular rutas</button>
            <div class="filtros"><label><input type="radio" name="criterio" value="tiempo" checked /> Mas rapida</label>
                <label><input type="radio" name="criterio" value="distancia" /> Mas corta</label></div>
            <ol id="listaRutas" class="rutas"></ol><p class="apagado" id="estadoRutas"></p></section>
    </aside>
    <section class="tarjeta mapa-contenedor"><div id="mapa"></div></section>
</div>
<section class="tarjeta" id="seccionIndicaciones" hidden><h2>Indicaciones</h2><ol id="indicaciones" class="indicaciones"></ol></section>
<script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>
<script>window.URL_AGENCIAS = 'agencias-json'; window.URL_RUTAS = 'rutas-json?v=1';</script>
<script src="${pageContext.request.contextPath}/recursos/js/mapa.js"></script>
<%@ include file="fragmentos/fin.jspf" %>
