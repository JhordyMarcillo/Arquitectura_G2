<c:set var="titulo" value="Establecimientos y QR" scope="request"/>
<c:set var="seccion" value="admin" scope="request"/>
<%@ include file="/WEB-INF/views/fragmentos/inicio.jspf" %>
<section class="encabezado-pagina">
    <div>
        <p class="ceja">Administrador</p>
        <h1>Establecimientos y códigos QR</h1>
        <p class="sub">Registre comercios con su cuenta receptora y genere el QR que imprimirán en su local.</p>
    </div>
</section>

<section class="rejilla rejilla-2">
    <form class="tarjeta" method="post" action="${pageContext.request.contextPath}/admin/establecimientos">
        <h2>Registrar establecimiento</h2>
        <input type="hidden" name="_csrf" value="${csrf}">
        <input type="hidden" name="accion" value="registrar">
        <label for="nombre">Nombre comercial</label>
        <input id="nombre" name="nombre" required maxlength="120">
        <div class="dos-columnas">
            <div><label for="ruc">RUC (13 dígitos)</label><input id="ruc" name="ruc" required pattern="\d{13}" maxlength="13"></div>
            <div><label for="numeroCuenta">Cuenta receptora</label><input id="numeroCuenta" name="numeroCuenta" required maxlength="30"></div>
        </div>
        <label for="direccion">Dirección</label>
        <input id="direccion" name="direccion" maxlength="200">
        <div class="dos-columnas">
            <div><label for="telefono">Teléfono</label><input id="telefono" name="telefono" maxlength="20"></div>
            <div><label for="correo">Correo</label><input id="correo" name="correo" type="email" maxlength="120"></div>
        </div>
        <button type="submit" class="boton boton-bloque">Registrar</button>
    </form>

    <form class="tarjeta" method="post" action="${pageContext.request.contextPath}/admin/establecimientos">
        <h2>Generar código QR</h2>
        <input type="hidden" name="_csrf" value="${csrf}">
        <input type="hidden" name="accion" value="generarQR">
        <label for="idEstablecimiento">Establecimiento</label>
        <select id="idEstablecimiento" name="idEstablecimiento" required>
            <c:forEach var="e" items="${establecimientos}">
                <c:if test="${e.estado == 'ACTIVO'}">
                    <option value="${e.idEstablecimiento}"><c:out value="${e.nombre}"/></option>
                </c:if>
            </c:forEach>
        </select>
        <label for="diasVigencia">Vigencia en días (vacío = sin expiración)</label>
        <input id="diasVigencia" name="diasVigencia" type="number" min="1" max="3650">
        <button type="submit" class="boton boton-bloque">Generar QR</button>
        <p class="nota">El QR contiene solo <span class="mono">EUREKABANK|PAY|token</span>: ningún dato bancario.</p>
    </form>
</section>

<section class="tarjeta">
    <h2>Establecimientos registrados</h2>
    <div class="tabla-desplazable">
        <table>
            <thead><tr><th>Nombre</th><th>RUC</th><th>Dirección</th><th>Cuenta receptora</th><th class="num">Saldo</th><th>Estado</th></tr></thead>
            <tbody>
            <c:forEach var="e" items="${establecimientos}">
                <tr>
                    <td><c:out value="${e.nombre}"/></td>
                    <td class="mono"><c:out value="${e.ruc}"/></td>
                    <td><c:out value="${e.direccion}"/></td>
                    <td class="mono"><c:out value="${e.cuentaReceptora.numeroCuenta}"/></td>
                    <td class="num">${e.cuentaReceptora.moneda}&#160;${eb:dinero(e.cuentaReceptora.saldo)}</td>
                    <td><span class="estado estado-${fn:toLowerCase(e.estado)}"><c:out value="${e.estado}"/></span></td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
</section>

<section class="tarjeta">
    <h2>Códigos QR</h2>
    <div class="rejilla rejilla-qr">
        <c:forEach var="q" items="${codigos}">
            <figure class="qr-tarjeta">
                <c:choose>
                    <c:when test="${q.estado == 'ACTIVO'}">
                        <img src="${pageContext.request.contextPath}/qr/imagen?id=${q.idQR}" alt="QR de ${fn:escapeXml(q.establecimiento.nombre)}" width="150" height="150" loading="lazy">
                    </c:when>
                    <c:otherwise><div class="qr-vacio">QR inactivo</div></c:otherwise>
                </c:choose>
                <figcaption>
                    <strong>#${q.idQR} · <c:out value="${q.establecimiento.nombre}"/></strong>
                    <span class="mono token"><c:out value="${q.token}"/></span>
                    <span>Estado: <c:out value="${q.estado}"/><c:if test="${q.expirado}"> · <b class="negativo">expirado</b></c:if></span>
                    <span>Expira: ${empty q.fechaExpiracion ? 'sin expiración' : eb:fechaHora(q.fechaExpiracion)}</span>
                    <c:if test="${q.estado == 'ACTIVO'}">
                        <a href="${pageContext.request.contextPath}/qr/imagen?id=${q.idQR}&amp;descargar=1">Descargar PNG</a>
                    </c:if>
                </figcaption>
            </figure>
        </c:forEach>
    </div>
</section>
<%@ include file="/WEB-INF/views/fragmentos/fin.jspf" %>
