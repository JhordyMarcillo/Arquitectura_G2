/*
 * Agencias EurekaBank: mapa de Leaflet con cartografia de OpenStreetMap.
 * Las agencias y las rutas (OSRM) las entrega el servidor REST a traves del servidor web;
 * aqui solo se dibujan, y la ubicacion sale de la Geolocation API del navegador.
 */
(function () {
    'use strict';
    const QUITO = [-0.1807, -78.4678];
    const COLORES = ['#1d4ed8', '#059669', '#dc2626', '#d97706'];

    const estadoUbicacion = document.getElementById('estadoUbicacion');
    const selAgencia = document.getElementById('selAgencia');
    const detalle = document.getElementById('detalleAgencia');
    const btnRutas = document.getElementById('btnRutas');
    const listaRutas = document.getElementById('listaRutas');
    const estadoRutas = document.getElementById('estadoRutas');
    const seccionIndicaciones = document.getElementById('seccionIndicaciones');
    const indicaciones = document.getElementById('indicaciones');

    let agencias = [], marcadores = {}, origen = null, marcadorOrigen = null, rutas = [], capasRutas = [];

    const mapa = L.map('mapa').setView(QUITO, 12);
    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
        maxZoom: 19,
        attribution: '&copy; colaboradores de <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> · rutas OSRM'
    }).addTo(mapa);
    const iconoYo = L.divIcon({className: '', html: '<div class="marcador-yo"></div>', iconSize: [18, 18], iconAnchor: [9, 9]});

    function texto(v) { const d = document.createElement('div'); d.textContent = v == null ? '' : String(v); return d.innerHTML; }

    function fijarOrigen(lat, lon, descripcion) {
        origen = {lat: lat, lon: lon};
        if (marcadorOrigen) marcadorOrigen.setLatLng([lat, lon]);
        else marcadorOrigen = L.marker([lat, lon], {icon: iconoYo, title: 'Su ubicacion'}).addTo(mapa).bindPopup('Su ubicacion');
        estadoUbicacion.textContent = descripcion;
        limpiarRutas();
        actualizarBoton();
    }

    // Si el navegador no entrega la ubicacion, se parte del centro de Quito para poder calcular igual
    function usarReferencia(motivo) {
        fijarOrigen(QUITO[0], QUITO[1], motivo + ' Se usa como partida el centro de Quito; haga clic en el mapa para cambiarla.');
    }

    function obtenerUbicacion() {
        if (!('geolocation' in navigator)) { usarReferencia('Este navegador no permite obtener la ubicacion.'); return; }
        if (!window.isSecureContext) { usarReferencia('El navegador solo comparte la ubicacion en paginas HTTPS o localhost.'); return; }
        estadoUbicacion.textContent = 'Obteniendo su ubicacion...';
        const exito = function (pos) {
            fijarOrigen(pos.coords.latitude, pos.coords.longitude, 'Ubicacion obtenida (precision aproximada: ' + Math.round(pos.coords.accuracy) + ' m).');
            mapa.setView([pos.coords.latitude, pos.coords.longitude], 13);
        };
        const fallo = function (err) {
            usarReferencia(err.code === 1 ? 'Permiso de ubicacion denegado.' : err.code === 3 ? 'Se agoto el tiempo para obtener la ubicacion.' : 'Ubicacion no disponible.');
        };
        navigator.geolocation.getCurrentPosition(exito, function (err) {
            if (err.code === 1) { fallo(err); return; }
            navigator.geolocation.getCurrentPosition(exito, fallo, {enableHighAccuracy: false, timeout: 15000, maximumAge: 300000});
        }, {enableHighAccuracy: true, timeout: 8000, maximumAge: 60000});
    }

    document.getElementById('btnUbicacion').addEventListener('click', obtenerUbicacion);
    mapa.on('click', function (e) {
        const lat = e.latlng.lat, lon = e.latlng.lng;
        if (modoClic() === 'llegada') fijarDestino(lat, lon);
        else if (modoClic() === 'posicion' && enRecorrido) actualizarAvance(lat, lon);
        else fijarOrigen(lat, lon, 'Punto de partida fijado en el mapa.');
    });

    function cargarAgencias() {
        fetch(window.URL_AGENCIAS, {headers: {'Accept': 'application/json'}})
            .then(function (r) { if (!r.ok) throw new Error('HTTP ' + r.status); return r.json(); })
            .then(function (datos) {
                agencias = datos;
                selAgencia.innerHTML = '<option value="">Seleccione una agencia</option>';
                const limites = [];
                datos.forEach(function (a) {
                    const op = document.createElement('option');
                    op.value = a.codigo; op.textContent = a.nombre + ' (' + a.ciudad + ')'; selAgencia.appendChild(op);
                    const m = L.marker([a.latitud, a.longitud], {title: a.nombre}).addTo(mapa)
                        .bindPopup('<strong>' + texto(a.nombre) + '</strong><br>' + texto(a.direccion) + '<br>' + texto(a.horario));
                    m.on('click', function () { selAgencia.value = a.codigo; mostrarAgencia(); });
                    marcadores[a.codigo] = m; limites.push([a.latitud, a.longitud]);
                });
                const libre = document.createElement('option');
                libre.value = 'PUNTO'; libre.textContent = 'Otro destino (clic en el mapa)'; selAgencia.appendChild(libre);
                if (limites.length) mapa.fitBounds(limites, {padding: [40, 40]});
            })
            .catch(function (e) {
                selAgencia.innerHTML = '<option value="">No se pudieron cargar las agencias</option>';
                detalle.textContent = 'Error al consultar las agencias: ' + e.message;
            });
    }

    function agenciaSeleccionada() {
        if (selAgencia.value === 'PUNTO') {
            return destino ? {codigo: 'PUNTO:' + destino.lat.toFixed(6) + ',' + destino.lon.toFixed(6)} : null;
        }
        return agencias.find(function (a) { return a.codigo === selAgencia.value; }) || null;
    }

    function mostrarAgencia() {
        const a = agenciaSeleccionada();
        limpiarRutas(); actualizarBoton();
        if (selAgencia.value === 'PUNTO') {
            detalle.innerHTML = destino ? '<p><strong>Destino elegido en el mapa</strong></p>' : '<p>Elija "Llegada" y haga clic en el mapa.</p>';
            return;
        }
        if (!a) { detalle.innerHTML = ''; return; }
        detalle.innerHTML = '<p><strong>' + texto(a.nombre) + '</strong> · ' + texto(a.codigo) + '</p>' +
            '<p>' + texto(a.direccion) + ', ' + texto(a.ciudad) + ' (' + texto(a.provincia) + ')</p>' +
            '<p>Tel. ' + texto(a.telefono) + ' · ' + texto(a.correo) + '</p>' +
            '<p>Horario: ' + texto(a.horario) + '</p><p>Servicios: ' + texto(a.servicios) + '</p>';
        marcadores[a.codigo].openPopup(); mapa.panTo([a.latitud, a.longitud]);
    }
    selAgencia.addEventListener('change', mostrarAgencia);

    function actualizarBoton() {
        btnRutas.disabled = !(origen && agenciaSeleccionada());
        if (!origen) estadoRutas.textContent = 'Primero indique su ubicacion.';
        else if (!agenciaSeleccionada()) estadoRutas.textContent = 'Seleccione una agencia o marque el punto de llegada.';
        else estadoRutas.textContent = '';
    }

    function limpiarRutas() {
        if (enRecorrido) detenerRecorrido();
        if (typeof btnRecorrido !== 'undefined') btnRecorrido.disabled = true;
        capasRutas.forEach(function (c) { mapa.removeLayer(c); });
        capasRutas = []; rutas = []; listaRutas.innerHTML = ''; seccionIndicaciones.hidden = true;
    }

    const km = function (m) { return m >= 1000 ? (m / 1000).toFixed(1).replace('.', ',') + ' km' : Math.round(m) + ' m'; };
    const tiempo = function (s) { const min = Math.round(s / 60); return min >= 60 ? Math.floor(min / 60) + ' h ' + (min % 60) + ' min' : min + ' min'; };

    function calcularRutas() {
        const a = agenciaSeleccionada();
        if (!origen || !a) return;
        limpiarRutas(); btnRutas.disabled = true; estadoRutas.textContent = 'Calculando rutas...';
        const url = window.URL_RUTAS + '&codigo=' + encodeURIComponent(a.codigo) + '&latitud=' + origen.lat + '&longitud=' + origen.lon;
        fetch(url, {headers: {'Accept': 'application/json'}})
            .then(function (r) { return r.json().then(function (j) { if (!r.ok) throw new Error(j.mensaje || ('HTTP ' + r.status)); return j; }); })
            .then(function (datos) {
                if (!datos.length) throw new Error('No hay rutas para este trayecto');
                rutas = datos; dibujarRutas();
                estadoRutas.textContent = rutas.length === 1 ? 'Se encontro una sola ruta.' : rutas.length + ' rutas alternativas calculadas con OSRM.';
            })
            .catch(function (e) { estadoRutas.textContent = 'No se pudieron calcular las rutas: ' + e.message; })
            .finally(function () { btnRutas.disabled = !(origen && agenciaSeleccionada()); });
    }

    function indiceMejor(criterio) {
        const i = rutas.findIndex(function (r) { return criterio === 'distancia' ? r.masCorta : r.masRapida; });
        return i < 0 ? 0 : i;
    }

    function dibujarRutas() {
        listaRutas.innerHTML = '';
        capasRutas = rutas.map(function (r, i) {
            const capa = L.polyline(r.trazado.map(function (p) { return [p.latitud, p.longitud]; }), {color: COLORES[i % COLORES.length], weight: 5, opacity: 0.45}).addTo(mapa);
            capa.on('click', function () { seleccionarRuta(i); });
            const li = document.createElement('li');
            li.style.setProperty('--color-ruta', COLORES[i % COLORES.length]); li.dataset.indice = i;
            li.innerHTML = '<strong>Ruta ' + r.numero + '</strong> · ' + km(r.distanciaMetros) + ' · ' + tiempo(r.duracionSegundos) +
                '<div class="etiquetas">' + (r.masRapida ? '<span class="etiqueta">Mas rapida</span>' : '') +
                (r.masCorta ? '<span class="etiqueta corta">Mas corta</span>' : '') + '</div>';
            li.addEventListener('click', function () { seleccionarRuta(i); });
            listaRutas.appendChild(li);
            return capa;
        });
        seleccionarRuta(indiceMejor(document.querySelector('input[name=criterio]:checked').value));
    }

    function seleccionarRuta(i) {
        rutaActual = i; btnRecorrido.disabled = false;
        capasRutas.forEach(function (c, j) { c.setStyle({weight: j === i ? 8 : 5, opacity: j === i ? 0.95 : 0.35}); if (j === i) c.bringToFront(); });
        Array.prototype.forEach.call(listaRutas.children, function (li) { li.classList.toggle('seleccionada', Number(li.dataset.indice) === i); });
        mapa.fitBounds(capasRutas[i].getBounds(), {padding: [40, 40]});
        indicaciones.innerHTML = '';
        rutas[i].indicaciones.forEach(function (t) { const li = document.createElement('li'); li.textContent = t; indicaciones.appendChild(li); });
        seccionIndicaciones.hidden = rutas[i].indicaciones.length === 0;
    }

    btnRutas.addEventListener('click', calcularRutas);
    document.querySelectorAll('input[name=criterio]').forEach(function (r) {
        r.addEventListener('change', function () { if (rutas.length) seleccionarRuta(indiceMejor(this.value)); });
    });
    // ---- Partida y llegada libres, y avance del recorrido ----
    let destino = null, marcadorDestino = null, marcadorActual = null, vigilancia = null, enRecorrido = false, rutaActual = 0;

    const panel = document.createElement('div');
    panel.style.margin = '8px 0';
    panel.innerHTML = '<div>El clic en el mapa fija: ' +
        '<label><input type="radio" name="modoClic" value="partida" checked> Partida</label> ' +
        '<label><input type="radio" name="modoClic" value="llegada"> Llegada</label> ' +
        '<label><input type="radio" name="modoClic" value="posicion"> Mi posicion (simular avance)</label></div>' +
        '<button type="button" id="btnRecorrido" disabled>Iniciar recorrido</button> ' +
        '<strong id="estadoAvance"></strong>';
    btnRutas.parentNode.insertBefore(panel, btnRutas);
    const btnRecorrido = panel.querySelector('#btnRecorrido');
    const estadoAvance = panel.querySelector('#estadoAvance');
    const modoClic = function () { return panel.querySelector('input[name=modoClic]:checked').value; };

    function fijarDestino(lat, lon) {
        destino = {lat: lat, lon: lon};
        if (marcadorDestino) marcadorDestino.setLatLng([lat, lon]);
        else marcadorDestino = L.marker([lat, lon], {title: 'Destino elegido'}).addTo(mapa).bindPopup('Destino elegido');
        selAgencia.value = 'PUNTO';
        mostrarAgencia();
    }

    function metros(a, b) { return mapa.distance(a, b); }

    // Metros que faltan por la ruta desde el punto del trazado mas cercano a la posicion
    function faltante(pos, trazado) {
        const k = Math.cos(pos[0] * Math.PI / 180);
        let mejor = null;
        for (let i = 0; i + 1 < trazado.length; i++) {
            const a = trazado[i], b = trazado[i + 1];
            const dx = (b[1] - a[1]) * k, dy = b[0] - a[0], largo = dx * dx + dy * dy;
            const t = largo ? Math.max(0, Math.min(1, ((pos[1] - a[1]) * k * dx + (pos[0] - a[0]) * dy) / largo)) : 0;
            const p = [a[0] + t * (b[0] - a[0]), a[1] + t * (b[1] - a[1])];
            const d = metros(pos, p);
            if (!mejor || d < mejor.separacion) mejor = {separacion: d, i: i, p: p};
        }
        if (!mejor) return null;
        let resto = metros(mejor.p, trazado[mejor.i + 1]);
        for (let j = mejor.i + 1; j + 1 < trazado.length; j++) resto += metros(trazado[j], trazado[j + 1]);
        return {metros: resto, separacion: mejor.separacion};
    }

    function actualizarAvance(lat, lon) {
        const r = rutas[rutaActual];
        if (!enRecorrido || !r) return;
        if (marcadorActual) marcadorActual.setLatLng([lat, lon]);
        else marcadorActual = L.circleMarker([lat, lon], {radius: 8, color: '#fff', weight: 3, fillColor: '#16a34a', fillOpacity: 1}).addTo(mapa);
        const f = faltante([lat, lon], r.trazado);
        if (!f) return;
        const fin = r.trazado[r.trazado.length - 1];
        if (metros([lat, lon], fin) < 40) { estadoAvance.textContent = 'Ha llegado a su destino.'; return; }
        const total = f.metros + f.separacion;
        const segundos = r.distanciaMetros ? r.duracionSegundos * total / r.distanciaMetros : 0;
        estadoAvance.textContent = 'Faltan ' + km(total) + ' (aprox. ' + tiempo(segundos) + ')' +
            (f.separacion > 200 ? ' · esta a ' + km(f.separacion) + ' de la ruta' : '');
    }

    function detenerRecorrido() {
        if (vigilancia !== null) navigator.geolocation.clearWatch(vigilancia);
        vigilancia = null; enRecorrido = false;
        if (marcadorActual) { mapa.removeLayer(marcadorActual); marcadorActual = null; }
        btnRecorrido.textContent = 'Iniciar recorrido'; estadoAvance.textContent = '';
    }

    btnRecorrido.addEventListener('click', function () {
        if (enRecorrido) { detenerRecorrido(); return; }
        enRecorrido = true;
        btnRecorrido.textContent = 'Detener recorrido';
        actualizarAvance(origen.lat, origen.lon);
        if ('geolocation' in navigator && window.isSecureContext) {
            vigilancia = navigator.geolocation.watchPosition(function (p) {
                actualizarAvance(p.coords.latitude, p.coords.longitude);
            }, function () { }, {enableHighAccuracy: true, maximumAge: 5000});
        } else {
            panel.querySelector('input[value=posicion]').checked = true;
        }
    });

    cargarAgencias(); actualizarBoton();
})();
