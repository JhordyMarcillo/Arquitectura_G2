<c:set var="titulo" value="Inicio" scope="request"/>
<c:set var="seccion" value="inicio" scope="request"/>
<%@ include file="/WEB-INF/views/fragmentos/inicio.jspf" %>
<section class="encabezado-pagina">
    <div>
        <p class="ceja">Panel principal</p>
        <h1>Hola, <c:out value="${cliente.nombre}"/></h1>
        <p class="sub">Sus datos bancarios vienen de MySQL en Amazon RDS; las tasas de cambio, del servicio REST Frankfurter.</p>
    </div>
</section>

<section class="rejilla rejilla-2">
    <article class="tarjeta">
        <h2>Datos del cliente</h2>
        <dl class="datos">
            <dt>Cliente</dt><dd><c:out value="${cliente.nombreCompleto}"/></dd>
            <dt>Identificación</dt><dd><c:out value="${cliente.identificacion}"/></dd>
            <dt>Correo</dt><dd><c:out value="${cliente.correo}"/></dd>
            <dt>Teléfono</dt><dd><c:out value="${cliente.telefono}"/></dd>
        </dl>
    </article>
    <article class="tarjeta accesos">
        <h2>¿Qué desea hacer?</h2>
        <a class="acceso-rapido" href="${pageContext.request.contextPath}/cuentas">Depósitos y retiros</a>
        <a class="acceso-rapido" href="${pageContext.request.contextPath}/conversion">Convertir monedas</a>
        <a class="acceso-rapido" href="${pageContext.request.contextPath}/pago/escanear">Pagar con código QR</a>
        <a class="acceso-rapido" href="${pageContext.request.contextPath}/agencias">Encontrar una agencia</a>
    </article>
</section>

<section class="tarjeta">
    <div class="titulo-con-accion">
        <h2>Mis saldos y su equivalente</h2>
        <form method="get" action="${pageContext.request.contextPath}/dashboard" class="en-linea">
            <label for="moneda">Ver equivalente en</label>
            <select id="moneda" name="moneda" onchange="this.form.submit()">
                <c:forEach var="m" items="${monedas}">
                    <option value="${m}" ${m == moneda ? 'selected' : ''}>${m}</option>
                </c:forEach>
            </select>
            <noscript><button class="boton" type="submit">Ver</button></noscript>
        </form>
    </div>
    <div class="tabla-desplazable">
        <table>
            <thead>
            <tr>
                <th>Número de cuenta</th><th>Tipo</th><th>Estado</th>
                <th class="num">Saldo (MySQL)</th><th class="num">Tasa (API)</th>
                <th class="num">Saldo equivalente</th><th>Fecha de la tasa</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="f" items="${filas}">
                <tr>
                    <td><a href="${pageContext.request.contextPath}/movimientos?idCuenta=${f.cuenta().idCuenta}"><c:out value="${f.cuenta().numeroCuenta}"/></a></td>
                    <td><c:out value="${f.cuenta().tipo}"/></td>
                    <td><span class="estado estado-${fn:toLowerCase(f.cuenta().estado)}"><c:out value="${f.cuenta().estado}"/></span></td>
                    <td class="num">${f.cuenta().moneda}&#160;${eb:dinero(f.cuenta().saldo)}</td>
                    <c:choose>
                        <c:when test="${not empty f.conversion()}">
                            <td class="num">${eb:tasa(f.conversion().tasa().tasa())}</td>
                            <td class="num destacado">${moneda}&#160;${eb:dinero(f.conversion().resultado())}</td>
                            <td>${eb:fecha(f.conversion().tasa().fecha())} <small class="fuente"><c:out value="${f.conversion().tasa().fuente()}"/></small></td>
                        </c:when>
                        <c:otherwise>
                            <td colspan="3" class="aviso-celda"><c:out value="${f.aviso()}"/></td>
                        </c:otherwise>
                    </c:choose>
                </tr>
            </c:forEach>
            <c:if test="${empty filas}">
                <tr><td colspan="7">No tiene cuentas registradas.</td></tr>
            </c:if>
            </tbody>
        </table>
    </div>
    <p class="nota">La conversión es informativa: usa tasas de referencia y no modifica sus saldos.</p>
</section>
<%@ include file="/WEB-INF/views/fragmentos/fin.jspf" %>
