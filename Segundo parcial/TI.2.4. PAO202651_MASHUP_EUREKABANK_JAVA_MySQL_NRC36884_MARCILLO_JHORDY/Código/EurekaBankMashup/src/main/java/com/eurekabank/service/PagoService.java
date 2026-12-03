package com.eurekabank.service;

import com.eurekabank.config.JpaUtil;
import com.eurekabank.model.Cliente;
import com.eurekabank.model.CodigoQR;
import com.eurekabank.model.Cuenta;
import com.eurekabank.model.Establecimiento;
import com.eurekabank.model.Movimiento;
import com.eurekabank.model.Pago;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceException;
import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

/**
 * Procesa un pago QR como una transacción ACID: o se debita al cliente, se acredita al comercio
 * y se registran el pago y los dos movimientos, o no cambia nada.
 */
public class PagoService {

    private static final DateTimeFormatter FORMATO_REF = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private static final SecureRandom AZAR = new SecureRandom();

    /** @return referencia del pago aprobado (la misma si se repite la clave de idempotencia). */
    public String pagar(Long idCliente, String tokenQr, Long idCuentaOrigen, BigDecimal valor, String claveIdempotencia) {
        BigDecimal importe = CuentaService.validarValor(valor);
        if (claveIdempotencia == null || !claveIdempotencia.matches("[A-Za-z0-9-]{16,64}")) {
            throw new IllegalArgumentException("Solicitud de pago inválida");
        }
        Optional<String> previo = buscarPorClave(claveIdempotencia);
        if (previo.isPresent()) {
            return previo.get(); // el formulario se envió dos veces: no se cobra de nuevo
        }

        EntityManager em = JpaUtil.getEntityManager();
        try {
            em.getTransaction().begin();

            CodigoQR qr = em.createQuery(
                    "SELECT q FROM CodigoQR q JOIN FETCH q.establecimiento WHERE q.token = :t", CodigoQR.class)
                    .setParameter("t", tokenQr)
                    .getResultStream().findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("El código QR no existe"));
            if (!qr.isVigente()) {
                throw new IllegalArgumentException("El código QR está inactivo o expirado");
            }
            Establecimiento comercio = qr.getEstablecimiento();
            if (!comercio.isActivo()) {
                throw new IllegalArgumentException("El establecimiento no está habilitado");
            }
            Long idCuentaDestino = comercio.getCuentaReceptora().getIdCuenta();
            if (idCuentaDestino.equals(idCuentaOrigen)) {
                throw new IllegalArgumentException("La cuenta de origen no puede ser la del comercio");
            }

            // Bloqueo en orden fijo (id menor primero) para evitar interbloqueos
            Cuenta origen;
            Cuenta destino;
            if (idCuentaOrigen < idCuentaDestino) {
                origen = em.find(Cuenta.class, idCuentaOrigen, LockModeType.PESSIMISTIC_WRITE);
                destino = em.find(Cuenta.class, idCuentaDestino, LockModeType.PESSIMISTIC_WRITE);
            } else {
                destino = em.find(Cuenta.class, idCuentaDestino, LockModeType.PESSIMISTIC_WRITE);
                origen = em.find(Cuenta.class, idCuentaOrigen, LockModeType.PESSIMISTIC_WRITE);
            }
            CuentaService.validarCuenta(origen);
            CuentaService.validarCuenta(destino);
            if (!origen.getCliente().getIdCliente().equals(idCliente)) {
                throw new SecurityException("La cuenta no pertenece al cliente autenticado");
            }
            if (!origen.getMoneda().equals(destino.getMoneda())) {
                throw new IllegalArgumentException("Las cuentas manejan monedas distintas");
            }
            if (origen.getSaldo().compareTo(importe) < 0) {
                throw new IllegalArgumentException("Saldo insuficiente");
            }

            BigDecimal saldoOrigen = origen.getSaldo().subtract(importe);
            BigDecimal saldoDestino = destino.getSaldo().add(importe);
            origen.setSaldo(saldoOrigen);
            destino.setSaldo(saldoDestino);

            LocalDateTime ahora = LocalDateTime.now();
            String referencia = "PQR-" + ahora.format(FORMATO_REF) + "-" + String.format("%04d", AZAR.nextInt(10000));

            Pago pago = new Pago();
            pago.setReferencia(referencia);
            pago.setCliente(em.getReference(Cliente.class, idCliente));
            pago.setCuentaOrigen(origen);
            pago.setEstablecimiento(comercio);
            pago.setCodigoQR(qr);
            pago.setImporte(importe);
            pago.setMoneda(origen.getMoneda());
            pago.setEstado("APROBADO");
            pago.setClaveIdempotencia(claveIdempotencia);
            pago.setFechaPago(ahora);
            em.persist(pago);

            em.persist(movimiento(origen, "PAGO_QR_SALIDA", importe, saldoOrigen,
                    "Pago QR a " + comercio.getNombre() + " (" + referencia + ")", ahora));
            em.persist(movimiento(destino, "PAGO_QR_ENTRADA", importe, saldoDestino,
                    "Cobro QR " + referencia, ahora));

            em.getTransaction().commit();
            return referencia;
        } catch (PersistenceException e) {
            rollback(em);
            // Otra petición con la misma clave ganó la carrera: se devuelve ese pago
            return buscarPorClave(claveIdempotencia).orElseThrow(() -> e);
        } catch (RuntimeException e) {
            rollback(em);
            throw e;
        } finally {
            em.close();
        }
    }

    private static Movimiento movimiento(Cuenta cuenta, String tipo, BigDecimal valor, BigDecimal saldo,
                                         String descripcion, LocalDateTime fecha) {
        Movimiento m = new Movimiento();
        m.setCuenta(cuenta);
        m.setTipo(tipo);
        m.setValor(valor);
        m.setSaldoResultante(saldo);
        m.setDescripcion(descripcion.length() > 255 ? descripcion.substring(0, 255) : descripcion);
        m.setFecha(fecha);
        return m;
    }

    private Optional<String> buscarPorClave(String clave) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery("SELECT p.referencia FROM Pago p WHERE p.claveIdempotencia = :k", String.class)
                    .setParameter("k", clave)
                    .getResultStream().findFirst();
        } finally {
            em.close();
        }
    }

    private static void rollback(EntityManager em) {
        if (em.getTransaction().isActive()) {
            em.getTransaction().rollback();
        }
    }
}
