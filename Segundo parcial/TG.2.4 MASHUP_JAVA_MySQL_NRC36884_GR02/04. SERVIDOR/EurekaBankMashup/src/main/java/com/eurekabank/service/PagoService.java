package com.eurekabank.service;

import com.eurekabank.config.JpaUtil;
import com.eurekabank.model.Cliente;
import com.eurekabank.model.CodigoQR;
import com.eurekabank.model.Cuenta;
import com.eurekabank.model.Establecimiento;
import com.eurekabank.model.Movimiento;
import com.eurekabank.model.Pago;
import com.eurekabank.repository.CuentaRepository;
import com.eurekabank.repository.EstablecimientoRepository;
import com.eurekabank.repository.MovimientoRepository;
import com.eurekabank.repository.PagoRepository;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Procesa los pagos QR en UNA sola transaccion (ACID): el debito al cliente, el
 * credito al comercio, el registro del pago y los dos movimientos se confirman
 * juntos o no se confirma ninguno.
 */
public class PagoService {

    public String procesarPago(Long idCliente, Long idCuentaOrigen, String tokenQR,
                               BigDecimal importe, String claveIdempotencia) {
        validarImporte(importe);                                            // RN08
        if (idCliente == null || idCuentaOrigen == null || tokenQR == null || claveIdempotencia == null) {
            throw new NegocioException("Datos del pago incompletos");
        }

        EntityManager em = JpaUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            PagoRepository pagos = new PagoRepository(em);
            CuentaRepository cuentas = new CuentaRepository(em);
            MovimientoRepository movimientos = new MovimientoRepository(em);

            // 1. RN11: la misma solicitud no se procesa dos veces
            if (pagos.buscarPorClave(claveIdempotencia) != null) {
                throw new NegocioException("La solicitud ya fue procesada");
            }

            // 2. RN02-RN04: QR registrado, activo, vigente y comercio activo
            CodigoQR qr = new EstablecimientoRepository(em).buscarCodigoPorToken(tokenQR);
            QRService.validarParaPago(qr);
            Establecimiento comercio = qr.getEstablecimiento();
            Long idCuentaDestino = comercio.getCuentaReceptora().getIdCuenta();

            // 3. No se puede pagar a la misma cuenta
            if (idCuentaOrigen.equals(idCuentaDestino)) {
                throw new NegocioException("Las cuentas no pueden ser iguales");
            }

            // 4. Bloquear ambas cuentas en orden ascendente (reduce el riesgo de deadlock)
            Long primero = Math.min(idCuentaOrigen, idCuentaDestino);
            Long segundo = Math.max(idCuentaOrigen, idCuentaDestino);
            Cuenta cuentaPrimera = cuentas.buscarParaActualizar(primero);
            Cuenta cuentaSegunda = cuentas.buscarParaActualizar(segundo);
            Cuenta origen = idCuentaOrigen.equals(primero) ? cuentaPrimera : cuentaSegunda;
            Cuenta destino = idCuentaDestino.equals(primero) ? cuentaPrimera : cuentaSegunda;

            // 5. RN05-RN07: cuentas existentes, propias y activas
            if (origen == null || destino == null) {
                throw new NegocioException("No se encontraron las cuentas");
            }
            if (!cuentas.perteneceAlCliente(idCuentaOrigen, idCliente)) {
                throw new AccesoDenegadoException("La cuenta no pertenece al cliente");
            }
            if (!origen.estaActiva() || !destino.estaActiva()) {
                throw new NegocioException("Alguna de las cuentas no está activa");
            }

            // 6. RN10: misma moneda (el modulo solo admite USD)
            if (!origen.getMoneda().equals(destino.getMoneda())) {
                throw new NegocioException("Las monedas de las cuentas no coinciden");
            }
            if (!"USD".equals(origen.getMoneda())) {
                throw new NegocioException("Moneda no habilitada para este pago");
            }

            // 7. RN09: saldo suficiente
            if (!origen.tieneSaldoPara(importe)) {
                throw new NegocioException("Saldo insuficiente");
            }

            // 8. Debito y credito
            BigDecimal saldoOrigen = origen.getSaldo().subtract(importe);
            BigDecimal saldoDestino = destino.getSaldo().add(importe);
            origen.setSaldo(saldoOrigen);
            destino.setSaldo(saldoDestino);

            // 9-10. Pago con referencia unica
            String referencia = "EB-" + UUID.randomUUID().toString().substring(0, 18).toUpperCase();
            Pago pago = new Pago();
            pago.setReferencia(referencia);
            pago.setCliente(em.getReference(Cliente.class, idCliente));
            pago.setCuentaOrigen(origen);
            pago.setEstablecimiento(comercio);
            pago.setCodigoQR(qr);
            pago.setImporte(importe);
            pago.setMoneda(origen.getMoneda());
            pago.setEstado(Pago.CONFIRMADO);
            pago.setClaveIdempotencia(claveIdempotencia);
            pago.setFechaPago(LocalDateTime.now());
            pagos.guardar(pago);

            // 11-12. Los dos movimientos
            movimientos.guardar(Movimiento.de(origen, Movimiento.PAGO_QR_SALIDA, importe,
                    "Pago QR a " + comercio.getNombre(), saldoOrigen));
            movimientos.guardar(Movimiento.de(destino, Movimiento.PAGO_QR_ENTRADA, importe,
                    "Pago recibido: " + referencia, saldoDestino));

            // 13. RN12: todo se confirma junto
            em.getTransaction().commit();
            return referencia;

        } catch (NegocioException | AccesoDenegadoException e) {
            // Errores de negocio o de autorizacion: se revierte y se informan tal cual
            rollback(em);
            throw e;
        } catch (RuntimeException e) {
            // Errores de infraestructura (base de datos, red): se revierte todo, incluido el debito
            rollback(em);
            throw new IllegalStateException("Error interno al procesar el pago", e);
        } finally {
            em.close();
        }
    }

    /** Si la clave ya genero un pago del mismo cliente, devuelve su referencia (para no duplicar). */
    public String referenciaYaProcesada(String claveIdempotencia, Long idCliente) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            Pago pago = new PagoRepository(em).buscarPorClave(claveIdempotencia);
            return pago != null && pago.getCliente().getIdCliente().equals(idCliente) ? pago.getReferencia() : null;
        } finally {
            em.close();
        }
    }

    /** Comprobante leido de la base, nunca de los datos que envia el navegador. */
    public Pago comprobante(String referencia, Long idCliente) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            Pago pago = new PagoRepository(em).buscarComprobante(referencia, idCliente);
            if (pago == null || !Pago.CONFIRMADO.equals(pago.getEstado())) {
                throw new AccesoDenegadoException("Comprobante no disponible para este cliente");
            }
            return pago;
        } finally {
            em.close();
        }
    }

    public List<Pago> historial(Long idCliente) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return new PagoRepository(em).listarPorCliente(idCliente);
        } finally {
            em.close();
        }
    }

    static void validarImporte(BigDecimal importe) {
        if (importe == null || importe.compareTo(BigDecimal.ZERO) <= 0
                || importe.stripTrailingZeros().scale() > 2) {
            throw new NegocioException("Importe inválido");
        }
    }

    private static void rollback(EntityManager em) {
        if (em.getTransaction().isActive()) {
            em.getTransaction().rollback();
        }
    }
}
