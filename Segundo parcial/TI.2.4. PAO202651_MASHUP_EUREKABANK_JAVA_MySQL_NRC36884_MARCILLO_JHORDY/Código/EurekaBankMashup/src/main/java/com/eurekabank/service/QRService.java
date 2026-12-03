package com.eurekabank.service;

import com.eurekabank.integration.QRGenerator;
import com.eurekabank.model.CodigoQR;
import com.eurekabank.repository.CodigoQRRepository;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Crea la imagen de los QR y valida el contenido leído por la cámara. */
public class QRService {

    private static final Pattern FORMATO = Pattern.compile(
            "^(?:EUREKABANK\\|PAY\\|)?([0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12})$");

    private final CodigoQRRepository repo = new CodigoQRRepository();
    private final QRGenerator generador = new QRGenerator();

    /**
     * Identifica al establecimiento a partir del contenido del QR (o del token escrito a mano).
     * El QR solo identifica al comercio: no autoriza ningún pago por sí mismo.
     */
    public CodigoQR identificar(String contenido) {
        String token = extraerToken(contenido);
        CodigoQR qr = repo.buscarPorToken(token)
                .orElseThrow(() -> new IllegalArgumentException("El código QR no pertenece a EurekaBank"));
        if (!qr.isVigente()) {
            throw new IllegalArgumentException("El código QR está inactivo o expirado");
        }
        if (!qr.getEstablecimiento().isActivo()) {
            throw new IllegalArgumentException("El establecimiento no está habilitado para recibir pagos");
        }
        return qr;
    }

    public static String extraerToken(String contenido) {
        if (contenido == null) {
            throw new IllegalArgumentException("Código QR vacío");
        }
        Matcher m = FORMATO.matcher(contenido.trim());
        if (!m.matches()) {
            throw new IllegalArgumentException("Formato de código QR no válido");
        }
        return m.group(1).toLowerCase();
    }

    public byte[] imagen(Long idQr, int tamano) {
        CodigoQR qr = repo.buscarPorId(idQr)
                .orElseThrow(() -> new IllegalArgumentException("El código QR no existe"));
        return generador.generarPng(qr.getContenido(), tamano);
    }
}
