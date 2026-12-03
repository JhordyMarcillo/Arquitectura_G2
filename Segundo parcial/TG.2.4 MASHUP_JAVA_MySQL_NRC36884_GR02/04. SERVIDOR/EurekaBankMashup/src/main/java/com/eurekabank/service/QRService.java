package com.eurekabank.service;

import com.eurekabank.config.JpaUtil;
import com.eurekabank.integration.QRGenerator;
import com.eurekabank.model.CodigoQR;
import com.eurekabank.model.Establecimiento;
import com.eurekabank.repository.EstablecimientoRepository;
import jakarta.persistence.EntityManager;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.regex.Pattern;

/** Genera, valida y dibuja los codigos QR de los comercios. */
public class QRService {

    private static final Pattern FORMATO_TOKEN = Pattern.compile(
            "[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}");

    private final QRGenerator generador = new QRGenerator();

    public static boolean tokenConFormatoValido(String token) {
        return token != null && FORMATO_TOKEN.matcher(token).matches();
    }

    /** Crea un token UUID nuevo para el comercio. diasVigencia null = sin expiracion. */
    public CodigoQR generarCodigo(Long idEstablecimiento, Integer diasVigencia) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            EstablecimientoRepository repositorio = new EstablecimientoRepository(em);
            Establecimiento establecimiento = repositorio.buscarPorId(idEstablecimiento);
            if (establecimiento == null || !establecimiento.estaActivo()) {
                throw new NegocioException("Establecimiento no disponible");
            }
            CodigoQR qr = new CodigoQR();
            qr.setEstablecimiento(establecimiento);
            qr.setToken(UUID.randomUUID().toString());
            qr.setEstado(CodigoQR.ACTIVO);
            if (diasVigencia != null && diasVigencia > 0) {
                qr.setFechaExpiracion(LocalDateTime.now().plusDays(diasVigencia));
            }
            repositorio.guardar(qr);
            em.getTransaction().commit();
            return qr;
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    /**
     * Identifica al comercio a partir del token leido del QR (RN02, RN03 y RN04).
     * Identificar al comercio NO autoriza el pago: el cliente todavia debe confirmarlo.
     */
    public CodigoQR identificarComercio(String token) {
        if (!tokenConFormatoValido(token)) {
            throw new NegocioException("El código QR no tiene el formato de EurekaBank");
        }
        EntityManager em = JpaUtil.getEntityManager();
        try {
            CodigoQR qr = new EstablecimientoRepository(em).buscarCodigoPorToken(token);
            validarParaPago(qr);
            return qr;
        } finally {
            em.close();
        }
    }

    /** Reglas comunes a la identificacion y al procesamiento del pago. */
    static void validarParaPago(CodigoQR qr) {
        if (qr == null) {
            throw new NegocioException("El código QR no está registrado en EurekaBank");
        }
        if (!CodigoQR.ACTIVO.equals(qr.getEstado())) {
            throw new NegocioException("El código QR está inactivo");
        }
        if (qr.isExpirado()) {
            throw new NegocioException("El código QR expiró");
        }
        if (!qr.getEstablecimiento().estaActivo()) {
            throw new NegocioException("El establecimiento no está habilitado para recibir pagos");
        }
    }

    /** Imagen PNG del QR (solo si sigue activo). */
    public byte[] imagen(Long idQR) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            CodigoQR qr = new EstablecimientoRepository(em).buscarCodigo(idQR);
            if (qr == null || !CodigoQR.ACTIVO.equals(qr.getEstado())) {
                return null;
            }
            return generador.generarQR(qr.getContenido());
        } finally {
            em.close();
        }
    }

    public List<CodigoQR> listarCodigos() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return new EstablecimientoRepository(em).listarCodigos();
        } finally {
            em.close();
        }
    }
}
