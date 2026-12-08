<c:set var="titulo" value="Conversión monetaria" scope="request"/>
<c:set var="seccion" value="conversion" scope="request"/>
<%@ include file="/WEB-INF/views/fragmentos/inicio.jspf" %>
<section class="encabezado-pagina">
    <div>
        <p class="ceja">Mashup · API REST externa</p>
        <h1>Conversor monetario</h1>
        <p class="sub">Las tasas se consultan en <strong>Frankfurter</strong> (api.frankfurter.dev) desde el servidor de EurekaBank.</p>
    </div>
</section>

<section class="rejilla rejilla-2">
    <form class="tarjeta" method="post" action="${pageContext.request.contextPath}/conversion">
        <h2>Datos</h2>
        <input type="hidden" name="_csrf" value="${csrf}">
        <label for="importe">Importe</label>
        <input id="importe" type="number" name="importe" min="0" step="0.01" value="<c:out value='${importe}'/>" required>
        <div class="dos-columnas">
            <div>
                <label for="origen">Moneda de origen</label>
                <select id="origen" name="origen">
                    <c:forEach var="m" items="${monedas}">
                        <option value="${m}" ${m == (empty origen ? 'USD' : origen) ? 'selected' : ''}>${m}</option>
                    </c:forEach>
                </select>
            </div>
            <div>
                <label for="destino">Moneda de destino</label>
                <select id="destino" name="destino">
                    <c:forEach var="m" items="${monedas}">
                        <option value="${m}" ${m == (empty destino ? 'EUR' : destino) ? 'selected' : ''}>${m}</option>
                    </c:forEach>
                </select>
            </div>
        </div>
        <button type="submit" class="boton boton-bloque">Convertir</button>
    </form>

    <article class="tarjeta resultado">
        <h2>Resultado</h2>
        <c:choose>
            <c:when test="${not empty error}">
                <div class="alerta alerta-error" role="alert"><c:out value="${error}"/></div>
                <p class="nota">EurekaBank sigue funcionando; solo la conversión depende del servicio externo.</p>
            </c:when>
            <c:when test="${not empty conversion}">
                <p class="importe-grande">${conversion.monedaDestino()}&#160;${eb:dinero(conversion.resultado())}</p>
                <dl class="datos">
                    <dt>Importe</dt><dd>${conversion.monedaOrigen()}&#160;${eb:dinero(conversion.importe())}</dd>
                    <dt>Tasa</dt><dd>1 ${conversion.monedaOrigen()} = ${eb:tasa(conversion.tasa().tasa())}&#160;${conversion.monedaDestino()}</dd>
                    <dt>Fecha de referencia</dt><dd>${eb:fecha(conversion.tasa().fecha())}</dd>
                    <dt>Fuente</dt><dd><c:out value="${conversion.tasa().fuente()}"/></dd>
                </dl>
            </c:when>
            <c:otherwise>
                <p class="nota">Ingrese un importe y elija las monedas.</p>
            </c:otherwise>
        </c:choose>
    </article>
</section>
<%@ include file="/WEB-INF/views/fragmentos/fin.jspf" %>
