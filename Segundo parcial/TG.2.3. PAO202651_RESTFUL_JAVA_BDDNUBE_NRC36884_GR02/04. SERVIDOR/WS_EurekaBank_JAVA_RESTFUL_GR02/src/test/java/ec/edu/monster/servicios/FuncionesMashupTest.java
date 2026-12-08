package ec.edu.monster.servicios;

import ec.edu.monster.integracion.ClienteFrankfurter;
import ec.edu.monster.modelos.utilidades.ExcepcionNegocio;
import ec.edu.monster.modelos.utilidades.RespuestaConversion;
import ec.edu.monster.modelos.utilidades.RespuestaTasa;
import ec.edu.monster.modelos.utilidades.SolicitudConversion;
import ec.edu.monster.modelos.utilidades.enums.CodigoRespuesta;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FuncionesMashupTest {

    private static final String TOKEN = "a3f15d8e-9a21-4e72-8d51-3c7f6b2a91d0";

    @Test
    void extraeElTokenDelQr() {
        assertEquals(TOKEN, ServicioPagosQR.extraerToken(TOKEN));
        assertEquals(TOKEN, ServicioPagosQR.extraerToken("  EUREKABANK|PAY|" + TOKEN.toUpperCase() + " "));
    }

    @Test
    void qrMalFormadoLanzaQR002() {
        ExcepcionNegocio e = assertThrows(ExcepcionNegocio.class, () -> ServicioPagosQR.extraerToken("hola"));
        assertEquals(CodigoRespuesta.QR_INVALIDO, e.getCodigo());
    }

    @Test
    void monedaNoSoportadaLanzaDATA001() {
        ExcepcionNegocio e = assertThrows(ExcepcionNegocio.class, () -> ClienteFrankfurter.validar("XXX"));
        assertEquals(CodigoRespuesta.DATOS_INCONSISTENTES, e.getCodigo());
    }

    @Test
    void conversionRedondeaADosDecimales() {
        ClienteFrankfurter falso = new ClienteFrankfurter() {
            @Override
            public RespuestaTasa obtenerTasa(String de, String a) {
                RespuestaTasa t = new RespuestaTasa();
                t.de = de;
                t.a = a;
                t.tasa = new BigDecimal("0.5");
                t.fecha = "2026-12-01";
                return t;
            }
        };
        SolicitudConversion s = new SolicitudConversion();
        s.de = "USD";
        s.a = "EUR";
        s.monto = new BigDecimal("10.55");
        RespuestaConversion r = new ServicioConversion(falso).convertir(s);
        assertEquals(new BigDecimal("5.28"), r.resultado);
    }
}
