// Lectura del QR del comercio con la camara (biblioteca html5-qrcode).
// El QR de EurekaBank contiene: EUREKABANK|PAY|<token UUID>
(function () {
    const base = document.currentScript.dataset.base;
    const mensaje = document.getElementById('mensaje');

    /** Devuelve el token si el texto tiene el formato de EurekaBank; si no, null. */
    function extraerToken(texto) {
        const valor = (texto || '').trim();
        const partes = valor.split('|');
        if (partes.length === 3) {
            return partes[0] === 'EUREKABANK' && partes[1] === 'PAY' ? partes[2] : null;
        }
        // Tambien se acepta el token solo (ingreso manual)
        return /^[0-9a-fA-F-]{36}$/.test(valor) ? valor : null;
    }

    function irAConfirmacion(token) {
        window.location.href = base + '/pago/qr?token=' + encodeURIComponent(token.toLowerCase());
    }

    let leido = false;
    function alLeer(texto) {
        if (leido) {
            return;
        }
        const token = extraerToken(texto);
        if (!token) {
            mensaje.textContent = 'El código leído no pertenece a EurekaBank.';
            return;
        }
        leido = true;
        mensaje.textContent = 'Código leído. Identificando al establecimiento...';
        if (scanner) {
            scanner.clear().catch(() => {});
        }
        irAConfirmacion(token);
    }

    let scanner = null;
    if (window.Html5QrcodeScanner) {
        scanner = new Html5QrcodeScanner('reader', { fps: 10, qrbox: { width: 250, height: 250 } }, false);
        scanner.render(alLeer, () => {});
    } else {
        mensaje.textContent = 'No se pudo cargar el lector de QR. Use el ingreso manual.';
    }

    document.getElementById('formManual').addEventListener('submit', function (evento) {
        evento.preventDefault();
        const token = extraerToken(document.getElementById('tokenManual').value);
        if (!token) {
            mensaje.textContent = 'El token ingresado no tiene el formato de EurekaBank.';
            document.getElementById('tokenManual').focus();
            return;
        }
        irAConfirmacion(token);
    });
})();
