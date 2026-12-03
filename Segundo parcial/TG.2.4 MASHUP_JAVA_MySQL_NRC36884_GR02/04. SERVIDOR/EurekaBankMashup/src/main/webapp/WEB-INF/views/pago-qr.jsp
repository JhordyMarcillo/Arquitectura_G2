<c:set var="titulo" value="Pagar con QR" scope="request"/>
<c:set var="seccion" value="pago" scope="request"/>
<%@ include file="/WEB-INF/views/fragmentos/inicio.jspf" %>
<section class="encabezado-pagina">
    <div>
        <p class="ceja">Pagos QR</p>
        <h1>Pagar en un establecimiento</h1>
        <p class="sub">Escanee el código QR del comercio. Antes de pagar verá quién recibe el dinero y podrá confirmar.</p>
    </div>
</section>

<section class="rejilla rejilla-2">
    <article class="tarjeta">
        <h2>Escanear con la cámara</h2>
        <p class="nota">Coloque el código QR del establecimiento frente a la cámara. También puede elegir una imagen del QR.</p>
        <div id="reader" class="lector-qr"></div>
        <p id="mensaje" class="nota" role="status"></p>
    </article>
    <form id="formManual" class="tarjeta" method="get" action="${pageContext.request.contextPath}/pago/qr">
        <h2>Ingresar el código manualmente</h2>
        <label for="tokenManual">Token del QR</label>
        <input id="tokenManual" name="token" type="text" placeholder="a3f15d8e-9a21-4e72-8d51-3c7f6b2a91d0"
               required maxlength="60" autocomplete="off">
        <button type="submit" class="boton boton-bloque">Buscar establecimiento</button>
        <p class="nota">El QR solo identifica al comercio; no contiene números de cuenta ni autoriza pagos por sí mismo.</p>
    </form>
</section>

<script src="https://unpkg.com/html5-qrcode@2.3.8/html5-qrcode.min.js"></script>
<script src="${pageContext.request.contextPath}/js/pago-qr.js" data-base="${pageContext.request.contextPath}"></script>
<%@ include file="/WEB-INF/views/fragmentos/fin.jspf" %>
