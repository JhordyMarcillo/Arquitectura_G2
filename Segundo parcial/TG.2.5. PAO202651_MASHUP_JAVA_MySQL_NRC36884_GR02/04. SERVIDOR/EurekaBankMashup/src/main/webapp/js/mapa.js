// Localizador de agencias EurekaBank.
// Integra tres fuentes: Geolocation API del navegador, el servicio REST /api/agencias
// (MySQL en AWS) y el servicio de rutas OSRM. El mapa se dibuja con Leaflet + OpenStreetMap.
(function () {
    const API_AGENCIAS = document.currentScript.dataset.api;
    const OSRM = 'https://router.project-osrm.org/route/v1/driving/';

    // ===== 1. Mapa (centro inicial: Quito; no es la ubicacion del cliente) =====
    const mapa = L.map('map').setView([-0.180653, -78.467834], 12);
    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
        maxZoom: 19,
        attribution: '&copy; OpenStreetMap contributors · Rutas: OSRM'
    }).addTo(mapa);

    const iconoCliente = L.divIcon({ className: '', html: '<div style="width:18px;height:18px;border-radius:50%;background:#1d5a99;border:3px solid #fff;box-shadow:0 0 0 2px #1d5a99"></div>', iconSize: [18, 18] });

    let ubicacionCliente = null;
    let marcadorCliente = null;
    let agencias = [];
    const marcadores = {};
    let rutas = [];
    let lineas = [];
    let indiceSeleccionado = -1;

    const estado = document.getElementById('estadoUbicacion');
    const combo = document.getElementById('agencia');
    const resultados = document.getElementById('resultadosRutas');

    // ===== 2. Ubicacion del cliente =====
    function fijarUbicacion(latitud, longitud, texto) {
        ubicacionCliente = [latitud, longitud];
        if (marcadorCliente) {
            mapa.removeLayer(marcadorCliente);
        }
        marcadorCliente = L.marker(ubicacionCliente, { icon: iconoCliente }).addTo(mapa).bindPopup('<b>Mi ubicación</b>');
        estado.textContent = texto + ' (' + latitud.toFixed(5) + ', ' + longitud.toFixed(5) + ')';
        limpiarRutas();
    }

    document.getElementById('btnUbicacion').addEventListener('click', function () {
        if (!navigator.geolocation) {
            estado.textContent = 'Su navegador no permite obtener la ubicación. Haga clic en el mapa para marcarla.';
            return;
        }
        estado.textContent = 'Solicitando permiso de ubicación...';
        navigator.geolocation.getCurrentPosition(function (posicion) {
            fijarUbicacion(posicion.coords.latitude, posicion.coords.longitude, 'Ubicación obtenida');
            mapa.setView(ubicacionCliente, 14);
        }, function (error) {
            const motivos = {
                1: 'Permiso de ubicación denegado.',
                2: 'No fue posible determinar la ubicación.',
                3: 'Se agotó el tiempo para obtener la ubicación.'
            };
            estado.textContent = (motivos[error.code] || 'No se obtuvo la ubicación.')
                + ' Puede hacer clic en el mapa para marcarla manualmente.';
        }, { enableHighAccuracy: true, timeout: 15000, maximumAge: 0 });
    });

    // Alternativa manual cuando el cliente no autoriza la geolocalizacion
    mapa.on('click', function (evento) {
        fijarUbicacion(evento.latlng.lat, evento.latlng.lng, 'Ubicación marcada en el mapa');
    });

    // ===== 3. Agencias desde MySQL (via el servicio REST de EurekaBank) =====
    async function cargarAgencias() {
        try {
            const respuesta = await fetch(API_AGENCIAS, { headers: { 'Accept': 'application/json' } });
            if (!respuesta.ok) {
                throw new Error('HTTP ' + respuesta.status);
            }
            agencias = await respuesta.json();
            const grupo = [];
            agencias.forEach(function (a) {
                const opcion = document.createElement('option');
                opcion.value = a.idAgencia;
                opcion.textContent = a.nombre + ' · ' + a.ciudad;
                combo.appendChild(opcion);

                const posicion = [Number(a.latitud), Number(a.longitud)];
                grupo.push(posicion);
                marcadores[a.idAgencia] = L.marker(posicion).addTo(mapa)
                    .bindPopup('<b>' + escapar(a.nombre) + '</b><br>' + escapar(a.direccion) + '<br>' + escapar(a.horario || ''));
            });
            if (grupo.length) {
                mapa.fitBounds(grupo, { padding: [30, 30], maxZoom: 12 });
            }
        } catch (e) {
            resultados.innerHTML = '<p class="error-mapa">No fue posible cargar las agencias.</p>';
        }
    }

    function agenciaSeleccionada() {
        return agencias.find(a => String(a.idAgencia) === combo.value);
    }

    combo.addEventListener('change', function () {
        const a = agenciaSeleccionada();
        const datos = document.getElementById('datosAgencia');
        limpiarRutas();
        if (!a) {
            datos.textContent = '';
            return;
        }
        datos.innerHTML = '<strong>' + escapar(a.nombre) + '</strong><br>'
            + escapar(a.direccion) + ', ' + escapar(a.ciudad) + '<br>'
            + 'Teléfono: ' + escapar(a.telefono || '-') + '<br>'
            + 'Horario: ' + escapar(a.horario || '-') + '<br>'
            + 'Servicios: ' + escapar(a.servicios || '-');
        marcadores[a.idAgencia].openPopup();
        mapa.setView([a.latitud, a.longitud], 14);
    });

    // ===== 4. Rutas alternativas con OSRM (orden longitud,latitud) =====
    document.getElementById('btnRutas').addEventListener('click', async function () {
        if (!ubicacionCliente) {
            alert('Primero obtenga su ubicación actual o márquela en el mapa.');
            return;
        }
        const a = agenciaSeleccionada();
        if (!a) {
            alert('Seleccione una agencia bancaria.');
            return;
        }
        const coordenadas = ubicacionCliente[1] + ',' + ubicacionCliente[0] + ';' + a.longitud + ',' + a.latitud;
        const url = OSRM + coordenadas + '?alternatives=true&overview=full&geometries=geojson&steps=true';
        limpiarRutas();
        resultados.innerHTML = '<p class="nota">Calculando rutas...</p>';
        try {
            const respuesta = await fetch(url);
            if (!respuesta.ok) {
                throw new Error('Error de comunicación con OSRM');
            }
            const datos = await respuesta.json();
            if (datos.code !== 'Ok' || !datos.routes || datos.routes.length === 0) {
                throw new Error('No se encontraron rutas disponibles.');
            }
            rutas = datos.routes;
            mostrarRutas();
        } catch (e) {
            resultados.innerHTML = '<p class="error-mapa">El servicio de rutas no está disponible en este momento. '
                + 'Intente más tarde; el resto de EurekaBank sigue funcionando.</p>';
        }
    });

    document.getElementById('criterio').addEventListener('change', function () {
        if (rutas.length) {
            seleccionarRuta(seleccionarMejorRuta());
        }
    });

    function indiceMasRapida() {
        return rutas.reduce((mejor, r, i) => r.duration < rutas[mejor].duration ? i : mejor, 0);
    }

    function indiceMasCorta() {
        return rutas.reduce((mejor, r, i) => r.distance < rutas[mejor].distance ? i : mejor, 0);
    }

    /** Elige la ruta segun el criterio: tiempo, distancia o equilibrada (suma normalizada). */
    function seleccionarMejorRuta() {
        const criterio = document.getElementById('criterio').value;
        if (criterio === 'tiempo') {
            return indiceMasRapida();
        }
        if (criterio === 'distancia') {
            return indiceMasCorta();
        }
        const minT = Math.min(...rutas.map(r => r.duration));
        const minD = Math.min(...rutas.map(r => r.distance));
        let mejor = 0;
        let puntajeMejor = Infinity;
        rutas.forEach(function (r, i) {
            const puntaje = r.duration / minT + r.distance / minD;
            if (puntaje < puntajeMejor) {
                puntajeMejor = puntaje;
                mejor = i;
            }
        });
        return mejor;
    }

    function mostrarRutas() {
        resultados.innerHTML = '';
        const rapida = indiceMasRapida();
        const corta = indiceMasCorta();
        rutas.forEach(function (ruta, i) {
            const tarjeta = document.createElement('div');
            tarjeta.className = 'ruta';
            tarjeta.id = 'ruta-' + i;

            const titulo = document.createElement('h3');
            titulo.textContent = 'Ruta ' + (i + 1);
            const distancia = document.createElement('p');
            distancia.textContent = 'Distancia: ' + (ruta.distance / 1000).toFixed(1) + ' km';
            const tiempo = document.createElement('p');
            tiempo.textContent = 'Tiempo estimado: ' + Math.round(ruta.duration / 60) + ' min';
            const insignias = document.createElement('div');
            insignias.className = 'insignias';
            if (i === rapida) {
                insignias.innerHTML += '<span class="insignia">Más rápida</span>';
            }
            if (i === corta) {
                insignias.innerHTML += '<span class="insignia insignia-corta">Más corta</span>';
            }
            const boton = document.createElement('button');
            boton.type = 'button';
            boton.className = 'boton boton-claro';
            boton.textContent = 'Ver';
            boton.addEventListener('click', () => seleccionarRuta(i));

            tarjeta.append(titulo, distancia, tiempo, insignias, boton);
            resultados.appendChild(tarjeta);
        });
        if (rutas.length === 1) {
            const nota = document.createElement('p');
            nota.className = 'nota';
            nota.textContent = 'OSRM encontró una sola ruta para este trayecto.';
            resultados.appendChild(nota);
        }
        seleccionarRuta(seleccionarMejorRuta());
    }

    /** Dibuja todas las rutas en gris y resalta la seleccionada. */
    function seleccionarRuta(indice) {
        indiceSeleccionado = indice;
        lineas.forEach(linea => mapa.removeLayer(linea));
        lineas = [];
        rutas.forEach(function (ruta, i) {
            if (i !== indice) {
                lineas.push(L.geoJSON(ruta.geometry, { style: { color: '#8a99ab', weight: 5, opacity: 0.6, dashArray: '6 8' } }).addTo(mapa));
            }
        });
        const elegida = L.geoJSON(rutas[indice].geometry, { style: { color: '#0066cc', weight: 7, opacity: 0.9 } }).addTo(mapa);
        lineas.push(elegida);
        mapa.fitBounds(elegida.getBounds(), { padding: [40, 40] });

        document.querySelectorAll('.ruta').forEach(t => t.classList.remove('ruta-seleccionada'));
        const tarjeta = document.getElementById('ruta-' + indice);
        if (tarjeta) {
            tarjeta.classList.add('ruta-seleccionada');
        }
        estado.textContent = 'Ruta ' + (indice + 1) + ' seleccionada: '
            + (rutas[indice].distance / 1000).toFixed(1) + ' km, ' + Math.round(rutas[indice].duration / 60) + ' min.';
        mostrarInstrucciones(rutas[indice]);
    }

    // ===== 5. Instrucciones de navegacion (steps=true) =====
    const GIROS = { left: 'a la izquierda', right: 'a la derecha', 'slight left': 'levemente a la izquierda',
        'slight right': 'levemente a la derecha', 'sharp left': 'cerrado a la izquierda',
        'sharp right': 'cerrado a la derecha', straight: 'recto', uturn: 'en U' };

    function textoPaso(paso) {
        const m = paso.maneuver || {};
        const via = paso.name ? ' por ' + paso.name : '';
        const giro = GIROS[m.modifier] || '';
        switch (m.type) {
            case 'depart': return 'Salga' + via;
            case 'arrive': return 'Llegó a la agencia';
            case 'roundabout':
            case 'rotary': return 'En el redondel tome la salida ' + (m.exit || '') + via;
            case 'turn':
            case 'end of road':
            case 'fork': return 'Gire ' + giro + via;
            case 'merge': return 'Incorpórese' + via;
            default: return (giro ? 'Continúe ' + giro : 'Continúe') + via;
        }
    }

    function mostrarInstrucciones(ruta) {
        const lista = document.getElementById('listaPasos');
        lista.innerHTML = '';
        (ruta.legs || []).forEach(function (tramo) {
            (tramo.steps || []).forEach(function (paso) {
                const item = document.createElement('li');
                item.textContent = textoPaso(paso) + ' (' + Math.round(paso.distance) + ' m)';
                lista.appendChild(item);
            });
        });
        document.getElementById('instrucciones').hidden = lista.children.length === 0;
    }

    function limpiarRutas() {
        lineas.forEach(linea => mapa.removeLayer(linea));
        lineas = [];
        rutas = [];
        indiceSeleccionado = -1;
        resultados.innerHTML = '';
        document.getElementById('instrucciones').hidden = true;
    }

    function escapar(texto) {
        return String(texto).replace(/[&<>"']/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
    }

    document.addEventListener('DOMContentLoaded', cargarAgencias);
    if (document.readyState !== 'loading') {
        cargarAgencias();
    }
})();
