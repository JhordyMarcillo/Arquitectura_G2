package com.eurekabank.service;

import static org.junit.jupiter.api.Assertions.*;

import com.eurekabank.model.Agencia;
import com.eurekabank.model.CodigoQR;
import com.eurekabank.model.Cuenta;
import com.eurekabank.model.Establecimiento;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Reglas de negocio que no necesitan base de datos. */
class ReglasNegocioTest {

    @Test
    void depositosYRetirosSoloConValoresPositivos() {          // CP05 y CP06
        assertThrows(NegocioException.class, () -> CuentaService.validarValor(new BigDecimal("-100")));
        assertThrows(NegocioException.class, () -> CuentaService.validarValor(BigDecimal.ZERO));
        assertThrows(NegocioException.class, () -> CuentaService.validarValor(null));
        assertThrows(NegocioException.class, () -> CuentaService.validarValor(new BigDecimal("10.555")));
        assertDoesNotThrow(() -> CuentaService.validarValor(new BigDecimal("500.00")));
    }

    @Test
    void elSaldoDebeAlcanzarParaElRetiro() {                     // CP04
        Cuenta cuenta = new Cuenta();
        cuenta.setSaldo(new BigDecimal("2700.00"));
        assertFalse(cuenta.tieneSaldoPara(new BigDecimal("5000")));
        assertTrue(cuenta.tieneSaldoPara(new BigDecimal("2700.00")));
    }

    @Test
    void importeDePagoValido() {                                 // QR05 y QR06
        assertThrows(NegocioException.class, () -> PagoService.validarImporte(new BigDecimal("-45.50")));
        assertThrows(NegocioException.class, () -> PagoService.validarImporte(new BigDecimal("0")));
        assertDoesNotThrow(() -> PagoService.validarImporte(new BigDecimal("45.50")));
    }

    @Test
    void tokenConFormatoUuid() {
        assertTrue(QRService.tokenConFormatoValido("2d4659ba-0c3e-45e0-b9f5-beedaf72d656"));
        assertFalse(QRService.tokenConFormatoValido("EUREKABANK|PAY|xyz"));
        assertFalse(QRService.tokenConFormatoValido("' OR 1=1 --"));
    }

    @Test
    void qrInexistenteInactivoExpiradoOComercioInactivo() {      // QR02, QR03, QR04, QR11
        assertThrows(NegocioException.class, () -> QRService.validarParaPago(null));

        CodigoQR inactivo = qr("INACTIVO", null, "ACTIVO");
        assertThrows(NegocioException.class, () -> QRService.validarParaPago(inactivo));

        CodigoQR expirado = qr("ACTIVO", LocalDateTime.now().minusDays(1), "ACTIVO");
        assertThrows(NegocioException.class, () -> QRService.validarParaPago(expirado));

        CodigoQR comercioInactivo = qr("ACTIVO", null, "INACTIVO");
        assertThrows(NegocioException.class, () -> QRService.validarParaPago(comercioInactivo));

        assertDoesNotThrow(() -> QRService.validarParaPago(qr("ACTIVO", LocalDateTime.now().plusDays(30), "ACTIVO")));
    }

    @Test
    void agenciasConCoordenadasInvalidasSeExcluyen() {            // MAP12
        Agencia valida = agencia("AGE001", "-0.2201640", "-78.5123270");
        Agencia fueraDeRango = agencia("AGE009", "95.0000000", "-78.6200000");
        List<Agencia> resultado = AgenciaService.filtrarValidas(List.of(valida, fueraDeRango));
        assertEquals(List.of(valida), resultado);
    }

    private static CodigoQR qr(String estado, LocalDateTime expiracion, String estadoComercio) {
        Establecimiento comercio = new Establecimiento();
        comercio.setEstado(estadoComercio);
        CodigoQR codigo = new CodigoQR();
        codigo.setEstado(estado);
        codigo.setFechaExpiracion(expiracion);
        codigo.setEstablecimiento(comercio);
        return codigo;
    }

    private static Agencia agencia(String codigo, String latitud, String longitud) {
        Agencia a = new Agencia();
        a.setCodigo(codigo);
        a.setLatitud(new BigDecimal(latitud));
        a.setLongitud(new BigDecimal(longitud));
        return a;
    }
}
