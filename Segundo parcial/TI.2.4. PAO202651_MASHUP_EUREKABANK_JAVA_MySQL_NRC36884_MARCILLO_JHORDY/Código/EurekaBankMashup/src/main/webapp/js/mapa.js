/*
 * Mashup de agencias EurekaBank (Parte 3):
 *  - Agencias desde MySQL a través del servicio REST interno /api/agencias
 *  - Mapa de Leaflet con cartografía de OpenStreetMap
 *  - Ubicación del cliente con la Geolocation API del navegador
 *  - Rutas alternativas con OSRM; se elige la más rápida o la más corta
 */
(function () {
    'use strict';

    const CTX = window.EUREKA_CTX || '';
    const OSRM = 'https://router.project-osrm.org/route/v1/driving/';
    const QUITO = [-0.1807, -78.4678];
    const COLORES = ['#1a3260', '#1f8a4c', '#c1242a', '#e08a00'];

    const estadoUbicacion = document.getElementById('estadoUbicacion');
    const selAgencia = document.getElementById('selAgencia');
    const detalle = document.getElementById('detalleAgencia');
    const btnRutas = document.getElementById('btnRutas');
    const listaRutas = document.getElementById('listaRutas');
    const estadoRutas = document.getElementById('estadoRutas');
    const seccionIndicaciones = document.getElementById('seccionIndicaciones');
    const indicaciones = document.getElementById('indicaciones');

    let agencias = [];
    let marcadores = {};
    let origen = null;
    let marcadorOrigen = null;
    let rutas = [];
    let capasRutas = [];

    // ---------------- Mapa ----------------
    const mapa = L.map('mapa').setView(QUITO, 12);
    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
        maxZoom: 19,
        attribution: '&copy; colaboradores de <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> · rutas OSRM'
    }).addTo(mapa);

    const iconoYo = L.divIcon({className: '', html: '<div class="marcador-yo"></div>', iconSize: [18, 18], iconAnchor: [9, 9]});

    function texto(valor) {
        const d = document.createElement('div');
        d.textContent = valor == null ? '' : String(valor);
        return d.innerHTML;
    }

    // ---------------- Ubicación del cliente ----------------
    function fijarOrigen(lat, lon, descripcion) {
        origen = {lat: lat, lon: lon};
        if (marcadorOrigen) {
            marcadorOrigen.setLatLng([lat, lon]);
        } else {
            marcadorOrigen = L.marker([lat, lon], {icon: iconoYo, title: 'Su ubicación'}).addTo(mapa)
                .bindPopup('Su ubicación');
        }
        estadoUbicacion.textContent = descripcion;
        limpiarRutas();
        actualizarBoton();
    }

    // Si el navegador no entrega la ubicación, se usa un punto de referencia para que las rutas
    // se puedan calcular igual; el usuario puede moverlo con un clic en el mapa.
    function usarReferencia(motivo) {
        fijarOrigen(QUITO[0], QUITO[1], motivo +
            ' Se usa como partida el centro de Quito; haga clic en el mapa para cambiarla.');
    }

    function obtenerUbicacion() {
        if (!('geolocation' in navigator)) {
            usarReferencia('Este navegador no permite obtener la ubicación.');
            return;
        }
        if (!window.isSecureContext) {
            usarReferencia('El navegador solo comparte la ubicación en páginas HTTPS o localhost.');
            return;
        }
        estadoUbicacion.textContent = 'Obteniendo su ubicación…';
        const exito = function (pos) {
            fijarOrigen(pos.coords.latitude, pos.coords.longitude,
                'Ubicación obtenida (precisión aproximada: ' + Math.round(pos.coords.accuracy) + ' m).');
            mapa.setView([pos.coords.latitude, pos.coords.longitude], 13);
        };
        const fallo = function (err) {
            if (err.code === 1) {
                usarReferencia('Permiso de ubicación denegado (puede activarlo en el candado de la barra de direcciones).');
            } else {
                usarReferencia(err.code === 3 ? 'Se agotó el tiempo para obtener la ubicación.' : 'Ubicación no disponible.');
            }
        };
        // Primero con GPS; si falla por tiempo o disponibilidad, se reintenta con la ubicación aproximada.
        navigator.geolocation.getCurrentPosition(exito, function (err) {
            if (err.code === 1) { fallo(err); return; }
            navigator.geolocation.getCurrentPosition(exito, fallo,
                {enableHighAccuracy: false, timeout: 15000, maximumAge: 300000});
        }, {enableHighAccuracy: true, timeout: 8000, maximumAge: 60000});
    }

    document.getElementById('btnUbicacion').addEventListener('click', obtenerUbicacion);
    mapa.on('click', function (e) {
        fijarOrigen(e.latlng.lat, e.latlng.lng, 'Punto de partida fijado en el mapa.');
    });

    // ---------------- Agencias (MySQL -> /api/agencias) ----------------
    function cargarAgencias() {
        fetch(CTX + '/api/agencias', {headers: {'Accept': 'application/json'}})
            .then(function (r) {
                if (!r.ok) throw new Error('HTTP ' + r.status);
                return r.json();
            })
            .then(function (datos) {
                agencias = datos;
                selAgencia.innerHTML = '<option value="">Seleccione una agencia</option>';
                const limites = [];
                datos.forEach(function (a) {
                    const op = document.createElement('option');
                    op.value = a.id;
                    op.textContent = a.nombre + ' (' + a.ciudad + ')';
                    selAgencia.appendChild(op);

                    const m = L.marker([a.latitud, a.longitud], {title: a.nombre}).addTo(mapa)
                        .bindPopup('<strong>' + texto(a.nombre) + '</strong><br>' + texto(a.direccion) +
                            '<br>' + texto(a.horario));
                    m.on('click', function () { seleccionarAgencia(a.id); });
                    marcadores[a.id] = m;
                    limites.push([a.latitud, a.longitud]);
                });
                if (limites.length) mapa.fitBounds(limites, {padding: [40, 40]});
            })
            .catch(function (e) {
                selAgencia.innerHTML = '<option value="">No se pudieron cargar las agencias</option>';
                detalle.textContent = 'Error al consultar /api/agencias: ' + e.message;
            });
    }

    function agenciaSeleccionada() {
        const id = Number(selAgencia.value);
        return agencias.find(function (a) { return a.id === id; }) || null;
    }

    function seleccionarAgencia(id) {
        selAgencia.value = String(id);
        mostrarAgencia();
    }

    function mostrarAgencia() {
        const a = agenciaSeleccionada();
        limpiarRutas();
        actualizarBoton();
        if (!a) {
            detalle.innerHTML = '';
            return;
        }
        detalle.innerHTML =
            '<p><strong>' + texto(a.nombre) + '</strong> · ' + texto(a.codigo) + '</p>' +
            '<p>' + texto(a.direccion) + ', ' + texto(a.ciudad) + ' (' + texto(a.provincia) + ')</p>' +
            '<p>Tel. ' + texto(a.telefono) + ' · ' + texto(a.correo) + '</p>' +
            '<p>Horario: ' + texto(a.horario) + '</p>' +
            '<p>Servicios: ' + texto(a.servicios) + '</p>';
        marcadores[a.id].openPopup();
        mapa.panTo([a.latitud, a.longitud]);
    }

    selAgencia.addEventListener('change', mostrarAgencia);

    function actualizarBoton() {
        btnRutas.disabled = !(origen && agenciaSeleccionada());
        if (!origen) estadoRutas.textContent = 'Primero indique su ubicación.';
        else if (!agenciaSeleccionada()) estadoRutas.textContent = 'Seleccione una agencia.';
        else estadoRutas.textContent = '';
    }

    // ---------------- Rutas (OSRM) ----------------
    function limpiarRutas() {
        capasRutas.forEach(function (c) { mapa.removeLayer(c); });
        capasRutas = [];
        rutas = [];
        listaRutas.innerHTML = '';
        seccionIndicaciones.hidden = true;
    }

    function formatoDistancia(m) {
        return m >= 1000 ? (m / 1000).toFixed(1).replace('.', ',') + ' km' : Math.round(m) + ' m';
    }

    function formatoTiempo(s) {
        const min = Math.round(s / 60);
        return min >= 60 ? Math.floor(min / 60) + ' h ' + (min % 60) + ' min' : min + ' min';
    }

    function calcularRutas() {
        const a = agenciaSeleccionada();
        if (!origen || !a) return;
        limpiarRutas();
        btnRutas.disabled = true;
        estadoRutas.textContent = 'Consultando rutas en OSRM…';
        consultarOsrm([[origen.lon, origen.lat], [a.longitud, a.latitud]], true)
            .then(function (principales) {
                if (principales.length >= 2) return principales;
                // El servidor público de OSRM a veces no devuelve alternativas: se piden variantes
                // que pasan por un punto desviado a cada lado del trayecto directo.
                const desvios = puntosDesvio(origen, a);
                return Promise.all(desvios.map(function (p) {
                    return consultarOsrm([[origen.lon, origen.lat], p, [a.longitud, a.latitud]], false)
                        .catch(function () { return []; });
                })).then(function (variantes) {
                    return principales.concat(variantes.flat());
                });
            })
            .then(function (encontradas) {
                rutas = sinDuplicados(encontradas).slice(0, COLORES.length);
                if (!rutas.length) throw new Error('OSRM no encontró una ruta');
                dibujarRutas();
                estadoRutas.textContent = rutas.length === 1
                    ? 'OSRM encontró una sola ruta para este trayecto.'
                    : rutas.length + ' rutas alternativas calculadas con OSRM.';
            })
            .catch(function (e) {
                estadoRutas.textContent = 'No se pudieron calcular las rutas: ' + e.message;
            })
            .finally(function () { btnRutas.disabled = !(origen && agenciaSeleccionada()); });
    }

    // OSRM recibe las coordenadas como longitud,latitud
    function consultarOsrm(puntos, alternativas) {
        const url = OSRM + puntos.map(function (p) { return p[0] + ',' + p[1]; }).join(';') +
            '?alternatives=' + alternativas + '&overview=full&geometries=geojson&steps=true';
        return fetch(url)
            .then(function (r) {
                if (!r.ok) throw new Error('HTTP ' + r.status);
                return r.json();
            })
            .then(function (datos) {
                if (datos.code !== 'Ok' || !datos.routes) throw new Error('OSRM: ' + datos.code);
                return datos.routes;
            });
    }

    function puntosDesvio(o, d) {
        const mLat = (o.lat + d.latitud) / 2, mLon = (o.lon + d.longitud) / 2;
        const dLat = d.latitud - o.lat, dLon = d.longitud - o.lon;
        const largo = Math.sqrt(dLat * dLat + dLon * dLon) || 1;
        const k = Math.max(0.006, largo * 0.25); // desvío proporcional al trayecto (mín. ~650 m)
        return [1, -1].map(function (lado) {
            return [mLon + lado * (-dLat / largo) * k, mLat + lado * (dLon / largo) * k];
        });
    }

    function sinDuplicados(lista) {
        const vistas = [];
        return lista.filter(function (r) {
            const repetida = vistas.some(function (v) {
                return Math.abs(v.distance - r.distance) < 50 && Math.abs(v.duration - r.duration) < 30;
            });
            if (!repetida) vistas.push(r);
            return !repetida;
        });
    }

    function indiceMejor(criterio) {
        let mejor = 0;
        rutas.forEach(function (r, i) {
            const valor = criterio === 'distancia' ? r.distance : r.duration;
            const actual = criterio === 'distancia' ? rutas[mejor].distance : rutas[mejor].duration;
            if (valor < actual) mejor = i;
        });
        return mejor;
    }

    function dibujarRutas() {
        const rapida = indiceMejor('tiempo');
        const corta = indiceMejor('distancia');
        listaRutas.innerHTML = '';
        capasRutas = rutas.map(function (r, i) {
            const capa = L.geoJSON(r.geometry, {style: {color: COLORES[i], weight: 5, opacity: 0.45}}).addTo(mapa);
            capa.on('click', function () { seleccionarRuta(i); });

            const li = document.createElement('li');
            li.style.setProperty('--color-ruta', COLORES[i]);
            li.dataset.indice = i;
            li.innerHTML = '<strong>Ruta ' + (i + 1) + '</strong> · ' + formatoDistancia(r.distance) +
                ' · ' + formatoTiempo(r.duration) +
                '<div class="etiquetas">' +
                (i === rapida ? '<span class="etiqueta">Más rápida</span>' : '') +
                (i === corta ? '<span class="etiqueta corta">Más corta</span>' : '') +
                '</div>';
            li.addEventListener('click', function () { seleccionarRuta(i); });
            listaRutas.appendChild(li);
            return capa;
        });
        const criterio = document.querySelector('input[name=criterio]:checked').value;
        seleccionarRuta(indiceMejor(criterio));
    }

    function seleccionarRuta(i) {
        capasRutas.forEach(function (c, j) {
            c.setStyle({weight: j === i ? 8 : 5, opacity: j === i ? 0.95 : 0.35});
            if (j === i) c.bringToFront();
        });
        Array.prototype.forEach.call(listaRutas.children, function (li) {
            li.classList.toggle('seleccionada', Number(li.dataset.indice) === i);
        });
        mapa.fitBounds(capasRutas[i].getBounds(), {padding: [40, 40]});
        mostrarIndicaciones(rutas[i]);
    }

    function mostrarIndicaciones(ruta) {
        indicaciones.innerHTML = '';
        const pasos = ruta.legs.flatMap(function (leg) { return leg.steps; });
        pasos.forEach(function (p) {
            const li = document.createElement('li');
            li.textContent = describirPaso(p) + (p.distance > 0 ? ' (' + formatoDistancia(p.distance) + ')' : '');
            indicaciones.appendChild(li);
        });
        seccionIndicaciones.hidden = pasos.length === 0;
    }

    const GIROS = {
        'left': 'a la izquierda', 'right': 'a la derecha', 'straight': 'recto',
        'slight left': 'ligeramente a la izquierda', 'slight right': 'ligeramente a la derecha',
        'sharp left': 'cerrado a la izquierda', 'sharp right': 'cerrado a la derecha', 'uturn': 'en U'
    };

    function describirPaso(p) {
        const via = p.name ? ' por ' + p.name : '';
        const giro = GIROS[p.maneuver.modifier] || '';
        switch (p.maneuver.type) {
            case 'depart': return 'Salga' + via;
            case 'arrive': return 'Llegó a la agencia';
            case 'turn': case 'end of road': return 'Gire ' + giro + via;
            case 'roundabout': case 'rotary': return 'En la redondel, tome la salida ' + (p.maneuver.exit || '') + via;
            case 'merge': return 'Incorpórese' + via;
            case 'fork': return 'En la bifurcación, siga ' + giro + via;
            case 'continue': case 'new name': return 'Continúe' + (giro ? ' ' + giro : '') + via;
            default: return 'Continúe' + via;
        }
    }

    btnRutas.addEventListener('click', calcularRutas);
    document.querySelectorAll('input[name=criterio]').forEach(function (r) {
        r.addEventListener('change', function () { if (rutas.length) seleccionarRuta(indiceMejor(this.value)); });
    });

    cargarAgencias();
    actualizarBoton();
})();
