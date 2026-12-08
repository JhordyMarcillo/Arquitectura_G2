package ec.edu.monster.controladores;

import ec.edu.monster.modelos.ExcepcionServicio;
import ec.edu.monster.modelos.RespuestaPago;
import ec.edu.monster.servicios.IServicioEurekaBank;
import ec.edu.monster.utilidades.Formato;
import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

/** Paginas del Mashup: conversion, pago con QR, historial y agencias con rutas. El token no sale del servidor web. */
@WebServlet({"/conversion", "/pago-qr", "/pagos", "/agencias", "/qr-imagen", "/agencias-json", "/rutas-json"})
public class ControladorMashup extends HttpServlet {

    private static final Jsonb JSON = JsonbBuilder.create();

    @Override
    protected void doGet(HttpServletRequest peticion, HttpServletResponse respuesta) throws ServletException, IOException {
        atender(peticion, respuesta, false);
    }

    @Override
    protected void doPost(HttpServletRequest peticion, HttpServletResponse respuesta) throws ServletException, IOException {
        atender(peticion, respuesta, true);
    }

    private void atender(HttpServletRequest peticion, HttpServletResponse respuesta, boolean envio) throws ServletException, IOException {
        IServicioEurekaBank servicio = SesionWeb.servicio(peticion);
        String ruta = peticion.getServletPath();
        try {
            switch (ruta) {
                case "/qr-imagen" -> {
                    respuesta.setContentType("image/png");
                    respuesta.getOutputStream().write(servicio.imagenQr(valor(peticion, "codigo")));
                    return;
                }
                case "/agencias-json" -> {
                    json(respuesta, 200, servicio.listarAgencias().agencias);
                    return;
                }
                case "/rutas-json" -> {
                    try {
                        json(respuesta, 200, servicio.calcularRutas(valor(peticion, "codigo"),
                                Double.parseDouble(valor(peticion, "latitud")), Double.parseDouble(valor(peticion, "longitud"))).rutas);
                    } catch (NumberFormatException e) {
                        json(respuesta, 400, Map.of("mensaje", "Coordenadas no validas"));
                    }
                    return;
                }
                case "/conversion" -> conversion(peticion, servicio, envio);
                case "/pago-qr" -> pagoQr(peticion, servicio, envio);
                case "/pagos" -> {
                    titulo(peticion, "pagos", "Mis pagos", "Pagos realizados con codigo QR.");
                    peticion.setAttribute("cuenta", valor(peticion, "cuenta"));
                    peticion.setAttribute("pagos", servicio.listarPagos(valor(peticion, "cuenta")).pagos.stream().map(p -> Map.of(
                            "referencia", p.referencia, "fecha", p.fecha, "comercio", p.comercio, "cuenta", p.cuentaOrigen,
                            "importe", Formato.dinero(p.moneda, p.importe), "estado", p.estado)).toList());
                }
                default -> titulo(peticion, "agencias", "Agencias y rutas", "Mapa de OpenStreetMap y rutas de OSRM.");
            }
        } catch (ExcepcionServicio e) {
            if (ruta.endsWith("-json") || ruta.equals("/qr-imagen")) {
                json(respuesta, e.requiereLogin() ? 401 : 502, Map.of("mensaje", e.getMessage()));
                return;
            }
            if (e.requiereLogin()) {
                servicio.cerrarSesion();
                SesionWeb.avisar(peticion, e.getMessage() + ". Inicie sesion nuevamente.");
                respuesta.sendRedirect(peticion.getContextPath() + "/login");
                return;
            }
            peticion.setAttribute("error", e.getMessage());
        }
        peticion.getRequestDispatcher("/WEB-INF/vistas" + ruta + ".jsp").forward(peticion, respuesta);
    }

    private void conversion(HttpServletRequest peticion, IServicioEurekaBank servicio, boolean envio) throws ExcepcionServicio {
        titulo(peticion, "conversion", "Conversion de monedas", "Tasas de cambio en linea (API Frankfurter).");
        peticion.setAttribute("monedas", servicio.listarMonedas().monedas);
        peticion.setAttribute("de", valor(peticion, "de").isEmpty() ? "USD" : valor(peticion, "de"));
        peticion.setAttribute("a", valor(peticion, "a").isEmpty() ? "EUR" : valor(peticion, "a"));
        if (!envio) {
            return;
        }
        if (valor(peticion, "modo").equals("saldo")) {
            peticion.setAttribute("r", datos(servicio.convertirSaldo(valor(peticion, "cuenta"), valor(peticion, "a"))));
            return;
        }
        BigDecimal monto = Formato.leerImporte(valor(peticion, "monto"));
        if (monto == null) {
            peticion.setAttribute("error", "Ingrese un monto mayor a cero.");
            return;
        }
        peticion.setAttribute("r", datos(servicio.convertir(valor(peticion, "de"), valor(peticion, "a"), monto)));
    }

    private static Map<String, Object> datos(ec.edu.monster.modelos.RespuestaConversion r) {
        return Map.of("monto", r.monto, "de", r.de, "resultado", r.resultado, "a", r.a, "tasa", r.tasa, "fecha", r.fecha);
    }

    private void pagoQr(HttpServletRequest peticion, IServicioEurekaBank servicio, boolean envio) throws ExcepcionServicio {
        titulo(peticion, "qr", "Pagar con QR", "Escanee el codigo del comercio o escribalo.");
        String codigo = valor(peticion, "codigo");
        peticion.setAttribute("codigo", codigo);
        peticion.setAttribute("cuenta", valor(peticion, "cuenta"));
        peticion.setAttribute("clavePago", UUID.randomUUID().toString());
        peticion.setAttribute("comercios", servicio.listarComercios().comercios.stream().map(c -> Map.of(
                "nombre", c.nombre, "moneda", c.moneda, "token", c.token, "contenido", c.contenido)).toList());
        if (codigo.isEmpty()) {
            return;
        }
        var comercio = servicio.identificarQr(codigo).comercio;
        peticion.setAttribute("comercio", comercio.nombre + " (cobra en " + comercio.moneda + ")");
        if (!envio) {
            return;
        }
        BigDecimal importe = Formato.leerImporte(valor(peticion, "importe"));
        if (importe == null) {
            peticion.setAttribute("error", "Ingrese un importe mayor a cero.");
            return;
        }
        RespuestaPago r = servicio.pagarConQr(codigo, valor(peticion, "cuenta"), valor(peticion, "clave"), importe,
                valor(peticion, "claveIdempotencia"));
        peticion.setAttribute("pago", Map.of("mensaje", r.getMensaje(), "referencia", r.pago.referencia, "comercio", r.pago.comercio,
                "importe", Formato.dinero(r.pago.moneda, r.pago.importe), "saldo", Formato.dinero(r.pago.moneda, r.saldo), "fecha", r.pago.fecha));
    }

    private static void titulo(HttpServletRequest peticion, String menu, String titulo, String subtitulo) {
        peticion.setAttribute("menu", menu);
        peticion.setAttribute("titulo", titulo);
        peticion.setAttribute("subtitulo", subtitulo);
    }

    private static String valor(HttpServletRequest peticion, String nombre) {
        String v = peticion.getParameter(nombre);
        return v == null ? "" : v.trim();
    }

    private static void json(HttpServletResponse respuesta, int estado, Object cuerpo) throws IOException {
        respuesta.setStatus(estado);
        respuesta.setContentType("application/json; charset=UTF-8");
        respuesta.getWriter().write(JSON.toJson(cuerpo));
    }
}
